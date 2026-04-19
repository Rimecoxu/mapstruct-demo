package org.example.mapper;

import org.example.dto.OrderDTO;
import org.example.dto.OrderSummaryDTO;
import org.example.model.OrderEntity;
import org.example.model.OrderStatus;
import org.example.model.UserEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 【模块2/7/11】订单映射器测试
 *
 * 覆盖知识点：
 * - 数据类型转换（BigDecimal → String, LocalDateTime → String, Enum → String）
 * - numberFormat / dateFormat 格式化
 * - 多源参数映射
 * - expression / defaultValue / constant
 */
class OrderMapperTest {

    private final OrderMapper mapper = OrderMapper.INSTANCE;

    // ========================================
    // 模块2: 数据类型转换 + 格式化
    // ========================================
    @Nested
    @DisplayName("模块2: 数据类型转换与格式化")
    class TypeConversionTests {

        @Test
        @DisplayName("BigDecimal → String (numberFormat = '¥#,##0.00')")
        void shouldFormatBigDecimal() {
            OrderEntity entity = OrderEntity.builder()
                    .id(1L)
                    .orderNo("ORD-001")
                    .totalAmount(new BigDecimal("12345.60"))
                    .quantity(3)
                    .createTime(LocalDateTime.of(2026, 4, 18, 14, 30, 0))
                    .status(OrderStatus.PAID)
                    .build();

            OrderDTO dto = mapper.toDTO(entity);

            assertNotNull(dto);
            assertEquals("¥12,345.60", dto.getTotalAmount(), "BigDecimal 应格式化为 ¥xxx.xx");
            System.out.println("✅ BigDecimal 格式化: " + dto.getTotalAmount());
        }

        @Test
        @DisplayName("LocalDateTime → String (dateFormat = 'yyyy-MM-dd HH:mm:ss')")
        void shouldFormatLocalDateTime() {
            OrderEntity entity = OrderEntity.builder()
                    .id(1L)
                    .orderNo("ORD-001")
                    .totalAmount(new BigDecimal("99.99"))
                    .createTime(LocalDateTime.of(2026, 4, 18, 14, 30, 0))
                    .status(OrderStatus.CREATED)
                    .build();

            OrderDTO dto = mapper.toDTO(entity);

            assertEquals("2026-04-18 14:30:00", dto.getCreateTime());
            System.out.println("✅ 日期格式化: " + dto.getCreateTime());
        }

        @Test
        @DisplayName("Enum → String (自动调用 name())")
        void shouldMapEnumToString() {
            OrderEntity entity = OrderEntity.builder()
                    .id(1L)
                    .orderNo("ORD-001")
                    .totalAmount(new BigDecimal("99.99"))
                    .createTime(LocalDateTime.now())
                    .status(OrderStatus.SHIPPED)
                    .build();

            OrderDTO dto = mapper.toDTO(entity);

            assertEquals("SHIPPED", dto.getStatus(), "Enum 自动转为 name() 字符串");
            System.out.println("✅ Enum → String: " + dto.getStatus());
        }

        @Test
        @DisplayName("完整类型转换：全字段验证")
        void shouldConvertAllFields() {
            OrderEntity entity = OrderEntity.builder()
                    .id(100L)
                    .orderNo("ORD-999")
                    .totalAmount(new BigDecimal("88888.88"))
                    .quantity(10)
                    .createTime(LocalDateTime.of(2026, 1, 1, 0, 0, 0))
                    .status(OrderStatus.DELIVERED)
                    .build();

            OrderDTO dto = mapper.toDTO(entity);

            assertEquals(100L, dto.getId());
            assertEquals("ORD-999", dto.getOrderNo());
            assertEquals("¥88,888.88", dto.getTotalAmount());
            assertEquals(10, dto.getQuantity());
            assertEquals("2026-01-01 00:00:00", dto.getCreateTime());
            assertEquals("DELIVERED", dto.getStatus());

            System.out.println("✅ 完整转换结果: " + dto);
        }
    }

    // ========================================
    // 模块7: 多源参数映射
    // ========================================
    @Nested
    @DisplayName("模块7: 多源参数映射")
    class MultiSourceMappingTests {

        @Test
        @DisplayName("两个源对象合并为一个DTO：User + Order → OrderSummary")
        void shouldMergeMultipleSources() {
            UserEntity user = UserEntity.builder()
                    .id(1L)
                    .name("张三")
                    .email("zhangsan@test.com")
                    .build();

            OrderEntity order = OrderEntity.builder()
                    .id(100L)
                    .orderNo("ORD-001")
                    .totalAmount(new BigDecimal("1299.00"))
                    .build();

            // 两个源对象合并
            OrderSummaryDTO summary = mapper.toSummary(user, order);

            assertNotNull(summary);
            assertEquals("张三", summary.getCustomerName());          // 来自 user.name
            assertEquals("zhangsan@test.com", summary.getCustomerEmail()); // 来自 user.email
            assertEquals(100L, summary.getOrderId());                  // 来自 order.id
            assertEquals("ORD-001", summary.getOrderNo());            // 来自 order.orderNo
            assertEquals("¥1,299.00", summary.getAmount());           // 来自 order.totalAmount

            System.out.println("✅ 多源合并结果: " + summary);
        }
    }

    // ========================================
    // 模块11: expression / defaultValue / constant
    // ========================================
    @Nested
    @DisplayName("模块11: 表达式、默认值与常量")
    class ExpressionTests {

        @Test
        @DisplayName("expression: 使用 Java 表达式生成当前时间")
        void shouldUseExpression() {
            OrderEntity entity = OrderEntity.builder()
                    .id(1L)
                    .totalAmount(new BigDecimal("100"))
                    .build();

            OrderDTO dto = mapper.toDTOWithExpressions(entity);

            assertNotNull(dto.getCreateTime(), "expression 应生成当前时间字符串");
            // 验证格式：yyyy-MM-dd HH:mm:ss
            assertTrue(dto.getCreateTime().matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}"),
                    "时间格式应为 yyyy-MM-dd HH:mm:ss");

            System.out.println("✅ expression 结果: createTime = " + dto.getCreateTime());
        }

        @Test
        @DisplayName("defaultValue: orderNo 为 null 时使用默认值 'N/A'")
        void shouldUseDefaultValue() {
            OrderEntity entity = OrderEntity.builder()
                    .id(1L)
                    .orderNo(null) // 故意设为 null
                    .totalAmount(new BigDecimal("50"))
                    .build();

            OrderDTO dto = mapper.toDTOWithExpressions(entity);

            assertEquals("N/A", dto.getOrderNo(), "orderNo 为 null 时应使用默认值 N/A");
            System.out.println("✅ defaultValue 结果: orderNo = " + dto.getOrderNo());
        }

        @Test
        @DisplayName("defaultValue: orderNo 有值时使用原值")
        void shouldUseOriginalValueWhenNotNull() {
            OrderEntity entity = OrderEntity.builder()
                    .id(1L)
                    .orderNo("ORD-888")
                    .totalAmount(new BigDecimal("50"))
                    .build();

            OrderDTO dto = mapper.toDTOWithExpressions(entity);

            assertEquals("ORD-888", dto.getOrderNo(), "orderNo 有值时应使用原值");
            System.out.println("✅ orderNo 非空时保留原值: " + dto.getOrderNo());
        }

        @Test
        @DisplayName("constant: status 固定为 'NEW_ORDER' 不管源值")
        void shouldUseConstant() {
            OrderEntity entity = OrderEntity.builder()
                    .id(1L)
                    .totalAmount(new BigDecimal("100"))
                    .status(OrderStatus.PAID) // 不管源值是什么
                    .build();

            OrderDTO dto = mapper.toDTOWithExpressions(entity);

            assertEquals("NEW_ORDER", dto.getStatus(), "constant 应忽略源值，直接使用固定值");
            System.out.println("✅ constant 结果: status = " + dto.getStatus());
        }
    }
}
