package org.example.dto;

/**
 * 订单状态 DTO 枚举 - 目标枚举（与源枚举值名不同）
 */
public enum OrderStatusDTO {
    NEW,           // 对应 CREATED
    PROCESSING,    // 对应 PAID
    IN_TRANSIT,    // 对应 SHIPPED
    COMPLETED,     // 对应 DELIVERED
    CANCELED,      // 对应 CANCELLED
    UNKNOWN        // 用于兜底（ANY_REMAINING）
}
