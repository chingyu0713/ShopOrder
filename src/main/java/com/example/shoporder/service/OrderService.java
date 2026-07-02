package com.example.shoporder.service;

import com.example.shoporder.dto.OrderItemResponse;
import com.example.shoporder.dto.OrderResponse;
import com.example.shoporder.dto.PlaceOrderRequest;
import com.example.shoporder.entity.CartItem;
import com.example.shoporder.entity.Order;
import com.example.shoporder.entity.OrderItem;
import com.example.shoporder.entity.OrderStatus;
import com.example.shoporder.entity.Product;
import com.example.shoporder.entity.User;
import com.example.shoporder.repository.CartItemRepository;
import com.example.shoporder.repository.OrderItemRepository;
import com.example.shoporder.repository.OrderRepository;
import com.example.shoporder.repository.ProductRepository;
import com.example.shoporder.repository.UserRepository;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public OrderService(OrderRepository orderRepository,
                        OrderItemRepository orderItemRepository,
                        CartItemRepository cartItemRepository,
                        ProductRepository productRepository,
                        UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    /**
     * 下單：這個方法示範了 @Transactional 最核心的場景。
     *
     * 下單需要做好幾件事：建訂單、扣每個商品的庫存、建訂單明細、清購物車。
     * 如果中途有任何一件事失敗（例如第二件商品庫存不足），
     * @Transactional 會把前面已經做的事「全部撤銷」，資料庫回到下單前的狀態。
     * 不會出現「訂單建了但庫存沒扣」或「庫存扣了但訂單沒建」這種半成品狀態。
     */
    @Transactional
    public OrderResponse placeOrder(String email, PlaceOrderRequest request) {

        // ── 步驟 1：確認使用者和購物車 ──────────────────────────────────
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("找不到使用者"));

        List<CartItem> cartItems = cartItemRepository.findByUserId(user.getId());
        if (cartItems.isEmpty()) {
            throw new RuntimeException("購物車是空的，無法下單");
        }

        // ── 步驟 2：計算總金額 ───────────────────────────────────────────
        BigDecimal totalAmount = cartItems.stream()
                .map(item -> item.getProduct().getPrice()
                        .multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // ── 步驟 3：建立訂單（狀態預設 PENDING）────────────────────────
        Order order = new Order(user, generateOrderNo(), totalAmount, request.getShippingAddress());
        orderRepository.save(order);

        // ── 步驟 4：逐一處理每個購物車項目 ─────────────────────────────
        for (CartItem cartItem : cartItems) {

            // 重新從資料庫抓商品，確保拿到的是「最新的庫存數字」
            // （不用購物車裡快取的版本，因為可能在我們加入購物車後，庫存已被人買走）
            Product product = productRepository.findById(cartItem.getProduct().getId())
                    .orElseThrow(() -> new RuntimeException("商品不存在：" + cartItem.getProduct().getName()));

            // 檢查庫存
            if (product.getStock() < cartItem.getQuantity()) {
                throw new RuntimeException(
                        product.getName() + " 庫存不足，剩餘庫存：" + product.getStock());
            }

            // 扣庫存
            // 這裡 @Version 的樂觀鎖發揮作用：
            // 若有兩個人同時購買同一件商品，save() 時 JPA 會比對 version 欄位：
            //   先到的人：資料庫 version=1 → 扣庫存 → version 自動變 2 → 成功
            //   後到的人：手上的 version 還是 1，但資料庫已經是 2 → 版本不符 → 拋出例外
            // 被擋下來的那個人，整個 @Transactional 方法會被 rollback，就像什麼都沒發生過
            try {
                product.setStock(product.getStock() - cartItem.getQuantity());
                productRepository.save(product);
            } catch (ObjectOptimisticLockingFailureException e) {
                throw new RuntimeException(
                        product.getName() + " 正在被其他人同時購買，請重新下單");
            }

            // 建立訂單明細，記錄「下單當下」的售價（價格快照）
            OrderItem orderItem = new OrderItem(
                    order,
                    product,
                    cartItem.getQuantity(),
                    product.getPrice()   // 不管商品之後漲價或降價，這筆訂單永遠記錄現在的價格
            );
            orderItemRepository.save(orderItem);
        }

        // ── 步驟 5：清空購物車 ───────────────────────────────────────────
        cartItemRepository.deleteByUserId(user.getId());

        // ── 步驟 6：回傳訂單結果 ─────────────────────────────────────────
        List<OrderItem> savedItems = orderItemRepository.findByOrderId(order.getId());
        return toResponse(order, savedItems);
    }

    // 查詢我的所有訂單
    public List<OrderResponse> getMyOrders(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("找不到使用者"));

        return orderRepository.findByUserId(user.getId()).stream()
                .map(order -> toResponse(order, orderItemRepository.findByOrderId(order.getId())))
                .toList();
    }

    // 依訂單編號查詢（使用者用來查自己的訂單）
    public OrderResponse getOrderByNo(String email, String orderNo) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("找不到使用者"));

        Order order = orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new RuntimeException("找不到訂單：" + orderNo));

        // 確認這筆訂單屬於這個使用者
        if (!order.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("無權限查詢此訂單");
        }

        return toResponse(order, orderItemRepository.findByOrderId(order.getId()));
    }

    /**
     * 取消訂單：只有「自己的」且「PENDING 狀態」的訂單才能取消。
     * 取消時要把每件商品的庫存「還回去」，避免商品永遠少賣。
     */
    @Transactional
    public OrderResponse cancelOrder(String email, String orderNo) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("找不到使用者"));

        Order order = orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new RuntimeException("找不到訂單：" + orderNo));

        // 確認這筆訂單屬於這個使用者
        if (!order.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("無權限取消此訂單");
        }

        // 只有 PENDING（待付款）才可以取消
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new RuntimeException(
                    "只有待付款的訂單可以取消，目前狀態：" + order.getStatus());
        }

        // 把每個商品的庫存還回去
        List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
        for (OrderItem item : items) {
            Product product = productRepository.findById(item.getProduct().getId())
                    .orElseThrow(() -> new RuntimeException("商品不存在"));
            product.setStock(product.getStock() + item.getQuantity());
            productRepository.save(product);
        }

        // Dirty Checking 自動幫我們 UPDATE，不需要再呼叫 orderRepository.save(order)
        order.setStatus(OrderStatus.CANCELLED);

        return toResponse(order, items);
    }

    // ── 以下為後台管理專用 ───────────────────────────────────────────────────

    // 後台：查詢全部訂單
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(order -> toResponse(order, orderItemRepository.findByOrderId(order.getId())))
                .toList();
    }

    /**
     * 後台：更新訂單狀態（PENDING → PAID → SHIPPED → COMPLETED）
     * 後台人員手動推進訂單流程，例如確認付款後標記為 PAID。
     */
    @Transactional
    public OrderResponse updateOrderStatus(String orderNo, String statusStr) {
        OrderStatus newStatus;
        try {
            newStatus = OrderStatus.valueOf(statusStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("無效的訂單狀態：" + statusStr
                    + "，合法值為 PENDING / PAID / SHIPPED / COMPLETED / CANCELLED");
        }

        Order order = orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new RuntimeException("找不到訂單：" + orderNo));

        order.setStatus(newStatus);

        List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
        return toResponse(order, items);
    }

    // 產生唯一訂單編號：ORD-20260701-A3F2B1C9
    private String generateOrderNo() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String random = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "ORD-" + date + "-" + random;
    }

    private OrderResponse toResponse(Order order, List<OrderItem> items) {
        List<OrderItemResponse> itemResponses = items.stream()
                .map(item -> new OrderItemResponse(
                        item.getId(),
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getUnitPrice()
                ))
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getOrderNo(),
                order.getStatus().name(),
                order.getTotalAmount(),
                order.getShippingAddress(),
                order.getCreatedAt(),
                itemResponses
        );
    }
}
