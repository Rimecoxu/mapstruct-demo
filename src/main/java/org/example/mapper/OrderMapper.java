package org.example.mapper;

import org.example.dto.OrderDTO;
import org.example.dto.OrderSummaryDTO;
import org.example.model.OrderEntity;
import org.example.model.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

/**
 * 【知识点集合】订单映射器 - 演示类型转换 + 多源映射 + 表达式 + 默认值
 *
 * 本 Mapper 演示：
 * 1. 隐式类型转换 - BigDecimal → String, LocalDateTime → String, Enum → String
 * 2. numberFormat / dateFormat - 格式化输出
 * 3. 多源参数映射 - 从 UserEntity + OrderEntity 合并到一个 DTO
 * 4. expression - 使用 Java 表达式
 * 5. defaultValue / constant - 默认值和常量
 */
@Mapper
public interface OrderMapper {

    OrderMapper INSTANCE = Mappers.getMapper(OrderMapper.class);

    // ==================== 类型转换 + 格式化 ====================

    /**
     * 【知识点5: 数据类型转换 + 格式化】
     *
     * - totalAmount: BigDecimal → String，使用 numberFormat 格式化为 "¥xxx.xx"
     * - createTime: LocalDateTime → String，使用 dateFormat 格式化
     * - status: Enum → String，MapStruct 自动调用 name() 方法
     */
    @Mapping(source = "totalAmount", target = "totalAmount", numberFormat = "¥#,##0.00")
    @Mapping(source = "createTime", target = "createTime", dateFormat = "yyyy-MM-dd HH:mm:ss")
    OrderDTO toDTO(OrderEntity entity);

    // ==================== 多源参数映射 ====================

    /**
     * 【知识点7: 多源参数映射】
     *
     * 从两个不同的源对象中取值，合并到一个目标 DTO。
     * source 使用 "参数名.属性名" 格式来指定。
     *
     * @param user  用户信息（提供 customerName, customerEmail）
     * @param order 订单信息（提供 orderId, orderNo, amount）
     */
    @Mapping(source = "user.name", target = "customerName")
    @Mapping(source = "user.email", target = "customerEmail")
    @Mapping(source = "order.id", target = "orderId")
    @Mapping(source = "order.orderNo", target = "orderNo")
    @Mapping(source = "order.totalAmount", target = "amount", numberFormat = "¥#,##0.00")
    OrderSummaryDTO toSummary(UserEntity user, OrderEntity order);

    // ==================== 表达式 + 默认值 + 常量 ====================

    /**
     * 【知识点11: expression / defaultValue / constant】
     *
     * - expression: 用 Java 表达式动态生成值（这里生成当前时间）
     * - defaultValue: 当源值为 null 时使用的默认值
     * - constant: 忽略源属性，直接使用固定值
     */
    @Mapping(target = "createTime", expression = "java(java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern(\"yyyy-MM-dd HH:mm:ss\")))")
    @Mapping(source = "orderNo", target = "orderNo", defaultValue = "N/A")
    @Mapping(target = "status", constant = "NEW_ORDER")
    @Mapping(source = "totalAmount", target = "totalAmount", numberFormat = "¥#,##0.00")
    OrderDTO toDTOWithExpressions(OrderEntity entity);
}
