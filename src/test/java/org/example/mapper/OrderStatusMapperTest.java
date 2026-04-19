package org.example.mapper;

import org.example.dto.OrderStatusDTO;
import org.example.model.OrderStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 【模块5】枚举映射测试
 *
 * 覆盖知识点：
 * - @ValueMapping 枚举值名不同时的显式映射
 * - MappingConstants.ANY_REMAINING 兜底映射
 * - MappingConstants.NULL null 值映射
 */
class OrderStatusMapperTest {

    private final OrderStatusMapper mapper = OrderStatusMapper.INSTANCE;

    @Test
    @DisplayName("枚举映射：CREATED → NEW")
    void shouldMapCreatedToNew() {
        assertEquals(OrderStatusDTO.NEW, mapper.toDTO(OrderStatus.CREATED));
        System.out.println("✅ CREATED → NEW");
    }

    @Test
    @DisplayName("枚举映射：PAID → PROCESSING")
    void shouldMapPaidToProcessing() {
        assertEquals(OrderStatusDTO.PROCESSING, mapper.toDTO(OrderStatus.PAID));
        System.out.println("✅ PAID → PROCESSING");
    }

    @Test
    @DisplayName("枚举映射：SHIPPED → IN_TRANSIT")
    void shouldMapShippedToInTransit() {
        assertEquals(OrderStatusDTO.IN_TRANSIT, mapper.toDTO(OrderStatus.SHIPPED));
        System.out.println("✅ SHIPPED → IN_TRANSIT");
    }

    @Test
    @DisplayName("枚举映射：DELIVERED → COMPLETED")
    void shouldMapDeliveredToCompleted() {
        assertEquals(OrderStatusDTO.COMPLETED, mapper.toDTO(OrderStatus.DELIVERED));
        System.out.println("✅ DELIVERED → COMPLETED");
    }

    @Test
    @DisplayName("枚举映射：CANCELLED → CANCELED")
    void shouldMapCancelledToCanceled() {
        assertEquals(OrderStatusDTO.CANCELED, mapper.toDTO(OrderStatus.CANCELLED));
        System.out.println("✅ CANCELLED → CANCELED");
    }

    @Test
    @DisplayName("全部枚举值映射验证")
    void shouldMapAllValues() {
        System.out.println("✅ 全部枚举映射结果:");
        for (OrderStatus status : OrderStatus.values()) {
            OrderStatusDTO result = mapper.toDTO(status);
            System.out.println("  " + status + " → " + result);
            assertNotNull(result);
        }
    }

    @Test
    @DisplayName("NULL 处理：null → UNKNOWN")
    void shouldMapNullToUnknown() {
        OrderStatusDTO result = mapper.toDTOWithNullHandling(null);
        assertEquals(OrderStatusDTO.UNKNOWN, result, "null 应映射为 UNKNOWN");
        System.out.println("✅ null → UNKNOWN");
    }

    @Test
    @DisplayName("ANY_REMAINING 兜底：SHIPPED → UNKNOWN（在 toDTOWithNullHandling 中未显式映射）")
    void shouldMapRemainingToUnknown() {
        // toDTOWithNullHandling 只显式映射了 CREATED 和 PAID，
        // 其余（SHIPPED, DELIVERED, CANCELLED）通过 ANY_REMAINING → UNKNOWN
        OrderStatusDTO result = mapper.toDTOWithNullHandling(OrderStatus.SHIPPED);
        assertEquals(OrderStatusDTO.UNKNOWN, result, "未显式映射的值应兜底为 UNKNOWN");
        System.out.println("✅ SHIPPED → UNKNOWN (ANY_REMAINING 兜底)");
    }
}
