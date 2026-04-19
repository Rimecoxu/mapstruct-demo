package org.example.mapper;

import org.example.dto.OrderStatusDTO;
import org.example.model.OrderStatus;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ValueMapping;
import org.mapstruct.factory.Mappers;

/**
 * 【知识点10: 枚举映射】
 *
 * 演示：
 * 1. @ValueMapping - 枚举值名不同时的显式映射
 * 2. MappingConstants.ANY_REMAINING - 未显式映射的值兜底处理
 * 3. MappingConstants.NULL - null 值处理
 *
 * 源枚举 OrderStatus: CREATED, PAID, SHIPPED, DELIVERED, CANCELLED
 * 目标枚举 OrderStatusDTO: NEW, PROCESSING, IN_TRANSIT, COMPLETED, CANCELED, UNKNOWN
 */
@Mapper
public interface OrderStatusMapper {

    OrderStatusMapper INSTANCE = Mappers.getMapper(OrderStatusMapper.class);

    /**
     * 枚举值名不同 → 需要 @ValueMapping 显式映射
     * ANY_REMAINING → 未列出的枚举值自动映射为 UNKNOWN（兜底）
     */
    @ValueMapping(source = "CREATED", target = "NEW")
    @ValueMapping(source = "PAID", target = "PROCESSING")
    @ValueMapping(source = "SHIPPED", target = "IN_TRANSIT")
    @ValueMapping(source = "DELIVERED", target = "COMPLETED")
    @ValueMapping(source = "CANCELLED", target = "CANCELED")
    OrderStatusDTO toDTO(OrderStatus status);

    /**
     * null 值 → 映射为默认的 UNKNOWN
     * 同样使用 ANY_REMAINING 兜底
     */
    @ValueMapping(source = MappingConstants.NULL, target = "UNKNOWN")
    @ValueMapping(source = "CREATED", target = "NEW")
    @ValueMapping(source = "PAID", target = "PROCESSING")
    @ValueMapping(source = MappingConstants.ANY_REMAINING, target = "UNKNOWN")
    OrderStatusDTO toDTOWithNullHandling(OrderStatus status);

    /**
     * 枚举 → String：MapStruct 自动调用 name() 方法
     * 不需要额外配置
     */
    default String toStatusString(OrderStatus status) {
        return status != null ? status.name() : null;
    }
}
