package org.example.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 订单摘要 DTO - 演示多源参数映射
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderSummaryDTO {
    private String customerName;   // 来自 UserEntity.name
    private String customerEmail;  // 来自 UserEntity.email
    private Long orderId;          // 来自 OrderEntity.id
    private String orderNo;        // 来自 OrderEntity.orderNo
    private String amount;         // 来自 OrderEntity.totalAmount
}
