package org.example;

import org.example.dto.OrderDTO;
import org.example.dto.OrderSummaryDTO;
import org.example.dto.UserDTO;
import org.example.mapper.OrderMapper;
import org.example.mapper.UserMapper;
import org.example.model.Address;
import org.example.model.OrderEntity;
import org.example.model.OrderStatus;
import org.example.model.UserEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * MapStruct 学习演示入口
 *
 * 运行此类可以快速看到各种映射效果。
 * 更多详细用例请查看 test 目录下的各测试类。
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("========== MapStruct 学习演示 ==========\n");

        // 1. 基础映射 + 字段重命名
        System.out.println("--- 1. 基础映射 + 字段重命名 ---");
        UserEntity user = UserEntity.builder()
                .id(1L)
                .name("张三")
                .email("zhangsan@example.com")
                .age(28)
                .password("secret")
                .address(Address.builder()
                        .street("中关村大街1号")
                        .city("北京")
                        .zipCode("100080")
                        .build())
                .build();

        UserDTO userDTO = UserMapper.INSTANCE.toDTO(user);
        System.out.println("UserEntity → UserDTO: " + userDTO);
        System.out.println();

        // 2. 类型转换 + 格式化
        System.out.println("--- 2. 类型转换 + 格式化 ---");
        OrderEntity order = OrderEntity.builder()
                .id(100L)
                .orderNo("ORD-001")
                .totalAmount(new BigDecimal("12345.60"))
                .quantity(3)
                .createTime(LocalDateTime.of(2026, 4, 18, 14, 30, 0))
                .status(OrderStatus.PAID)
                .build();

        OrderDTO orderDTO = OrderMapper.INSTANCE.toDTO(order);
        System.out.println("OrderEntity → OrderDTO: " + orderDTO);
        System.out.println();

        // 3. 多源参数映射
        System.out.println("--- 3. 多源参数映射 ---");
        OrderSummaryDTO summary = OrderMapper.INSTANCE.toSummary(user, order);
        System.out.println("User + Order → OrderSummary: " + summary);
        System.out.println();

        // 4. 反向映射
        System.out.println("--- 4. 反向映射 (@InheritInverseConfiguration) ---");
        UserEntity reversedEntity = UserMapper.INSTANCE.toEntity(userDTO);
        System.out.println("UserDTO → UserEntity: " + reversedEntity);
        System.out.println();

        System.out.println("========== 演示结束 ==========");
        System.out.println("💡 请运行 test 目录下的测试类查看更多知识点用例！");
    }
}