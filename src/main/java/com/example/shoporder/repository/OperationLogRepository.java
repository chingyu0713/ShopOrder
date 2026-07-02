package com.example.shoporder.repository;

import com.example.shoporder.entity.OperationLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OperationLogRepository extends JpaRepository<OperationLog, Long> {

    // 查某個使用者的所有操作記錄
    List<OperationLog> findByUserId(Long userId);

    // 查某種資料（例如所有針對「Product」的操作記錄）
    List<OperationLog> findByEntityName(String entityName);
}
