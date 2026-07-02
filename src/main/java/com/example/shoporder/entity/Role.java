package com.example.shoporder.entity;

/**
 * 使用者角色：只能是 CUSTOMER（顧客）或 ADMIN（管理員）兩種之一。
 * 用 enum（列舉）來表示，比用字串（"customer"）安全，
 * 因為打錯字（例如打成 "Custmer"）在編譯階段就會被抓出來，而不是等到執行時才出錯。
 */
public enum Role {
    CUSTOMER,
    ADMIN
}
