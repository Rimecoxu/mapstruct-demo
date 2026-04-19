package org.example.mapper;

import org.example.dto.UserDTO;
import org.example.model.Address;
import org.example.model.UserEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 【模块2/3/4/5/8】用户映射器综合测试
 *
 * 覆盖知识点：
 * - 字段重命名（@Mapping）
 * - 嵌套属性平铺
 * - 忽略字段
 * - 集合映射（List / Set）
 * - Stream 映射
 * - @MappingTarget 更新已有对象
 * - @InheritInverseConfiguration 反向映射
 * - @Condition 条件映射
 */
class UserMapperTest {

    private final UserMapper mapper = UserMapper.INSTANCE;

    /**
     * 构建测试用的 UserEntity
     */
    private UserEntity buildTestUser() {
        return UserEntity.builder()
                .id(1L)
                .name("张三")
                .email("zhangsan@example.com")
                .age(28)
                .password("secret123")
                .address(Address.builder()
                        .street("中关村大街1号")
                        .city("北京")
                        .zipCode("100080")
                        .build())
                .build();
    }

    // ========================================
    // 模块2: 字段重命名 + 嵌套属性平铺 + 忽略字段
    // ========================================
    @Nested
    @DisplayName("模块2: @Mapping 字段重命名 + 嵌套属性")
    class FieldMappingTests {

        @Test
        @DisplayName("字段重命名：name → userName, email → emailAddress")
        void shouldMapDifferentFieldNames() {
            UserEntity entity = buildTestUser();

            UserDTO dto = mapper.toDTO(entity);

            assertNotNull(dto);
            assertEquals(1L, dto.getId());
            assertEquals("张三", dto.getUserName());        // name → userName ✅
            assertEquals("zhangsan@example.com", dto.getEmailAddress()); // email → emailAddress ✅
            assertEquals(28, dto.getAge());

            System.out.println("✅ 字段重命名映射: " + dto);
        }

        @Test
        @DisplayName("嵌套属性平铺：address.city → city")
        void shouldFlattenNestedProperty() {
            UserEntity entity = buildTestUser();

            UserDTO dto = mapper.toDTO(entity);

            assertEquals("北京", dto.getCity(), "嵌套属性 address.city 应平铺到 dto.city");
            System.out.println("✅ 嵌套平铺: city = " + dto.getCity());
        }

        @Test
        @DisplayName("嵌套对象映射：address → AddressDTO（委托 AddressMapper）")
        void shouldMapNestedObject() {
            UserEntity entity = buildTestUser();

            UserDTO dto = mapper.toDTO(entity);

            assertNotNull(dto.getAddress(), "嵌套 Address 对象应通过 AddressMapper 映射为 AddressDTO");
            assertEquals("中关村大街1号", dto.getAddress().getStreet());
            assertEquals("北京", dto.getAddress().getCity());

            System.out.println("✅ 嵌套对象映射: " + dto.getAddress());
        }

        @Test
        @DisplayName("忽略字段：password 不应被映射")
        void shouldIgnorePassword() {
            // UserDTO 没有 password 字段
            // 但 fullInfo 被 ignore=true
            UserEntity entity = buildTestUser();

            UserDTO dto = mapper.toDTO(entity);

            assertNull(dto.getFullInfo(), "fullInfo 设置了 ignore=true，应为 null");
            System.out.println("✅ 忽略字段: fullInfo = " + dto.getFullInfo());
        }
    }

    // ========================================
    // 模块4: 集合映射
    // ========================================
    @Nested
    @DisplayName("模块4: 集合映射 (List / Set / Stream)")
    class CollectionMappingTests {

        @Test
        @DisplayName("List 映射：List<UserEntity> → List<UserDTO>")
        void shouldMapList() {
            List<UserEntity> entities = Arrays.asList(
                    UserEntity.builder().id(1L).name("张三").email("a@test.com").age(20).build(),
                    UserEntity.builder().id(2L).name("李四").email("b@test.com").age(25).build(),
                    UserEntity.builder().id(3L).name("王五").email("c@test.com").age(30).build()
            );

            List<UserDTO> dtos = mapper.toDTOList(entities);

            assertEquals(3, dtos.size());
            assertEquals("张三", dtos.get(0).getUserName());
            assertEquals("李四", dtos.get(1).getUserName());
            assertEquals("王五", dtos.get(2).getUserName());

            System.out.println("✅ List 映射结果:");
            dtos.forEach(dto -> System.out.println("  - " + dto.getUserName() + " / " + dto.getEmailAddress()));
        }

        @Test
        @DisplayName("Set 映射：Set<UserEntity> → Set<UserDTO>")
        void shouldMapSet() {
            Set<UserEntity> entities = new HashSet<>(Arrays.asList(
                    UserEntity.builder().id(1L).name("张三").email("a@test.com").age(20).build(),
                    UserEntity.builder().id(2L).name("李四").email("b@test.com").age(25).build()
            ));

            Set<UserDTO> dtos = mapper.toDTOSet(entities);

            assertEquals(2, dtos.size());
            System.out.println("✅ Set 映射结果: size = " + dtos.size());
        }

        @Test
        @DisplayName("Stream 映射：Stream<UserEntity> → Stream<UserDTO>")
        void shouldMapStream() {
            Stream<UserEntity> stream = Stream.of(
                    UserEntity.builder().id(1L).name("张三").email("a@test.com").age(20).build(),
                    UserEntity.builder().id(2L).name("李四").email("b@test.com").age(25).build()
            );

            Stream<UserDTO> dtoStream = mapper.toDTOStream(stream);

            List<UserDTO> result = dtoStream.collect(Collectors.toList());
            assertEquals(2, result.size());
            assertEquals("张三", result.get(0).getUserName());

            System.out.println("✅ Stream 映射结果: " + result.size() + " 条记录");
        }

        @Test
        @DisplayName("Stream → List：Stream<UserEntity> → List<UserDTO>")
        void shouldMapStreamToList() {
            Stream<UserEntity> stream = Stream.of(
                    UserEntity.builder().id(1L).name("Alice").email("a@test.com").age(20).build()
            );

            List<UserDTO> dtos = mapper.streamToList(stream);

            assertEquals(1, dtos.size());
            assertEquals("Alice", dtos.get(0).getUserName());

            System.out.println("✅ Stream → List: " + dtos);
        }
    }

    // ========================================
    // 模块8: @MappingTarget 更新已有对象
    // ========================================
    @Nested
    @DisplayName("模块8: @MappingTarget 更新已有对象")
    class UpdateMappingTests {

        @Test
        @DisplayName("更新已有 DTO：保留原有值，覆盖新值")
        void shouldUpdateExistingDTO() {
            // Given: 一个已有的 DTO（模拟从数据库查出来的数据）
            UserDTO existingDTO = UserDTO.builder()
                    .id(99L)
                    .userName("旧名字")
                    .emailAddress("old@test.com")
                    .age(50)
                    .fullInfo("旧的完整信息")
                    .build();

            // 新的源数据
            UserEntity newData = UserEntity.builder()
                    .id(1L)
                    .name("新名字")
                    .email("new@test.com")
                    .age(25)
                    .address(Address.builder().city("深圳").build())
                    .build();

            // When: 用新数据更新已有 DTO
            mapper.updateDTO(newData, existingDTO);

            // Then: 验证属性被覆盖
            assertEquals(1L, existingDTO.getId());
            assertEquals("新名字", existingDTO.getUserName());
            assertEquals("new@test.com", existingDTO.getEmailAddress());
            assertEquals(25, existingDTO.getAge());
            assertEquals("深圳", existingDTO.getCity());

            System.out.println("✅ 更新后 DTO: " + existingDTO);
        }
    }

    // ========================================
    // 模块15: @InheritInverseConfiguration 反向映射
    // ========================================
    @Nested
    @DisplayName("模块15: @InheritInverseConfiguration 反向映射")
    class InverseMappingTests {

        @Test
        @DisplayName("反向映射：UserDTO → UserEntity")
        void shouldMapDTOToEntity() {
            UserDTO dto = UserDTO.builder()
                    .id(1L)
                    .userName("张三")
                    .emailAddress("zhangsan@test.com")
                    .age(28)
                    .build();

            UserEntity entity = mapper.toEntity(dto);

            // 反向：userName → name, emailAddress → email
            assertEquals(1L, entity.getId());
            assertEquals("张三", entity.getName());      // userName → name ✅
            assertEquals("zhangsan@test.com", entity.getEmail()); // emailAddress → email ✅
            assertEquals(28, entity.getAge());
            assertNull(entity.getPassword(), "password 设置了 ignore");

            System.out.println("✅ 反向映射: " + entity);
        }
    }

    // ========================================
    // 模块17: @Condition 条件映射
    // ========================================
    @Nested
    @DisplayName("模块17: @Condition 条件映射")
    class ConditionMappingTests {

        /**
         * 【重要学习点】@Condition 在 @MappingTarget (update) 中的行为：
         *
         * 查看生成代码 UserMapperImpl.updateDTO() 可以发现：
         *   if ( isNotBlank( entity.getName() ) ) {
         *       dto.setUserName( entity.getName() );    // 条件满足 → 用源值
         *   } else {
         *       dto.setUserName( null );                 // 条件不满足 → 设为 null！
         *   }
         *
         * 结论：@Condition 在 update 映射中并非"跳过"，而是"条件不满足则设为 null"。
         * 如果你想实现"跳过保留原值"的语义，需要配合 @Mapping(nullValuePropertyMappingStrategy)
         * 或在 @Condition 方法中使用 @TargetPropertyName 做更精细的控制。
         */

        @Test
        @DisplayName("@Condition: 校验非空字符串才映射，否则设为 null")
        void shouldSetNullWhenConditionFails() {
            UserDTO existingDTO = UserDTO.builder()
                    .id(1L)
                    .userName("原始名字")
                    .emailAddress("original@test.com")
                    .build();

            // 源数据中 name 为空字符串，email 为 null
            UserEntity source = UserEntity.builder()
                    .id(2L)
                    .name("")           // 空字符串 → @Condition 返回 false → else 分支设 null
                    .email(null)        // null → @Condition 返回 false → else 分支设 null
                    .age(30)
                    .build();

            mapper.updateDTO(source, existingDTO);

            // id 和 age 是非 String 类型，不受 @Condition 影响，正常更新
            assertEquals(2L, existingDTO.getId());
            assertEquals(30, existingDTO.getAge());
            // @Condition 返回 false → else 分支执行 setXxx(null)，原值被覆盖为 null
            assertNull(existingDTO.getUserName(), "@Condition false → else 分支设为 null");
            assertNull(existingDTO.getEmailAddress(), "@Condition false → else 分支设为 null");

            System.out.println("✅ @Condition + @MappingTarget: 条件不满足 → 设为 null");
            System.out.println("  userName = " + existingDTO.getUserName());
            System.out.println("  emailAddress = " + existingDTO.getEmailAddress());
        }

        @Test
        @DisplayName("@Condition: 有效值正常映射")
        void shouldMapWhenConditionPasses() {
            UserDTO existingDTO = UserDTO.builder()
                    .id(1L)
                    .userName("旧名字")
                    .emailAddress("old@test.com")
                    .build();

            UserEntity source = UserEntity.builder()
                    .id(2L)
                    .name("有效名字")         // 非空 → @Condition 返回 true → 正常映射
                    .email("valid@test.com")  // 非空 → @Condition 返回 true → 正常映射
                    .age(25)
                    .build();

            mapper.updateDTO(source, existingDTO);

            assertEquals("有效名字", existingDTO.getUserName(), "条件满足应正常映射");
            assertEquals("valid@test.com", existingDTO.getEmailAddress(), "条件满足应正常映射");

            System.out.println("✅ @Condition 通过: userName = " + existingDTO.getUserName());
        }

        @Test
        @DisplayName("@Condition 在 toDTO (非 update) 中的效果：条件不满足则跳过（保持默认值）")
        void shouldSkipInNonUpdateMapping() {
            // 在非 @MappingTarget 映射中，@Condition 返回 false 时直接跳过（不设 null）
            UserEntity source = UserEntity.builder()
                    .id(1L)
                    .name("")     // 空 → @Condition false → 跳过
                    .email(null)  // null → @Condition false → 跳过
                    .age(20)
                    .build();

            UserDTO dto = mapper.toDTO(source);

            // Builder 构造，String 默认值就是 null → 跳过后仍是 null
            assertNull(dto.getUserName(), "toDTO 中 @Condition false → 跳过，结果为 null（Builder 默认值）");
            assertNull(dto.getEmailAddress());

            System.out.println("✅ @Condition 在 toDTO 中: 条件不满足 → 跳过设置");
        }
    }
}
