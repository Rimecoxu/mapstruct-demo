package org.example.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 订单 DTO - 演示类型转换
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDTO {
    private Long id;
    private String orderNo;
    private String totalAmount;     // BigDecimal → String（带格式化）
    private Integer quantity;
    private String createTime;      // LocalDateTime → String（日期格式化）
    private String status;          // OrderStatus 枚举 → String
}
