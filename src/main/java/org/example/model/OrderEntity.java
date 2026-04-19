package org.example.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体 - 演示类型转换和多源映射
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderEntity {
    private Long id;
    private String orderNo;
    private BigDecimal totalAmount;
    private Integer quantity;
    private LocalDateTime createTime;
    private OrderStatus status;
}
