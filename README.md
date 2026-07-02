# ShopOrder 電商後端系統

以 Spring Boot 開發的電商後端 RESTful API，實作使用者驗證、商品管理、購物車與訂單流程等核心功能。

---

## 技術棧

| 分類 | 技術 |
|---|---|
| 語言 | Java 17 |
| 框架 | Spring Boot 3 |
| 資料庫存取 | Spring Data JPA / Hibernate |
| 資料庫 | MySQL |
| 身份驗證 | Spring Security + JWT |
| 建構工具 | Maven |

---

## 系統架構

採 Controller / Service / Repository 三層架構，各層職責明確分離：

```
HTTP Request
    ↓
Controller（接收請求、回傳回應）
    ↓
Service（業務邏輯）
    ↓
Repository（資料庫存取）
    ↓
MySQL
```

---

## 核心功能

### 使用者
- 註冊 / 登入（密碼以 BCrypt 雜湊儲存）
- JWT 無狀態身份驗證
- 角色權限控管（CUSTOMER / ADMIN）

### 商品
- 商品 CRUD
- 以 `@Version` 樂觀鎖防止高併發下的庫存超賣

### 購物車
- 新增 / 修改 / 刪除購物車商品

### 訂單
- 下單（同時扣庫存 + 建訂單，以 `@Transactional` 確保原子性）
- 訂單明細儲存下單當下的價格快照，不受後續商品改價影響
- 訂單取消與狀態流轉（PENDING → PAID → SHIPPED → DELIVERED → CANCELLED）

### 其他
- `@ControllerAdvice` 全域例外處理，統一回傳結構化 JSON 錯誤訊息
- AOP 切面紀錄關鍵操作日誌，不污染業務邏輯程式碼

---

## 資料庫設計

```
users
 ├── id, email, password_hash, name, phone, role, created_at

categories
 ├── id, name, description

products
 ├── id, category_id → categories, name, description,
 │   price, stock, version, created_at

cart_items
 ├── id, user_id → users, product_id → products, quantity, created_at

orders
 ├── id, user_id → users, order_no, total_amount, status,
 │   shipping_address, created_at, updated_at

order_items
 ├── id, order_id → orders, product_id → products,
 │   quantity, unit_price（價格快照）

operation_logs
 └── id, user_id → users, action, description, created_at
```

---

## 技術設計亮點

**1. 價格快照**
`order_items` 的 `unit_price` 欄位記錄下單當下的價格，而非直接參照 `products.price`，確保商品日後漲跌不影響歷史訂單金額。

**2. @Transactional 原子性**
下單流程同時執行「扣庫存」與「建立訂單」，以 `@Transactional` 包覆，確保兩個操作要嘛全部成功、要嘛全部 rollback，不會出現庫存扣了但訂單沒建成功的半成品狀態。

**3. 樂觀鎖防超賣**
`Product` 實體使用 `@Version` 欄位實作樂觀鎖，當多個請求同時嘗試修改同一筆庫存時，只有第一個成功，其餘自動拋出例外，防止超賣。

**4. 全域例外處理**
透過 `@ControllerAdvice` 統一攔截所有例外，無論哪個 Controller 出錯，都回傳固定格式的 JSON 錯誤訊息，前端不會收到空白的 500 錯誤。

---

## 本機啟動方式

**1. 確認環境**
- Java 17+
- MySQL 8+
- Maven

**2. 建立資料庫**
```sql
CREATE DATABASE shoporder;
```

**3. 設定 application.properties**
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/shoporder
spring.datasource.username=你的帳號
spring.datasource.password=你的密碼
```

**4. 啟動**
```bash
./mvnw spring-boot:run
```

啟動後 API 運行於 `http://localhost:8080`

---

## API 端點一覽

| 方法 | 路徑 | 說明 | 需要驗證 |
|---|---|---|---|
| POST | /api/auth/register | 註冊 | 否 |
| POST | /api/auth/login | 登入取得 JWT | 否 |
| GET | /api/products | 取得商品列表 | 否 |
| POST | /api/cart | 加入購物車 | 是 |
| POST | /api/orders | 建立訂單 | 是 |
| PATCH | /api/orders/{id}/cancel | 取消訂單 | 是 |
