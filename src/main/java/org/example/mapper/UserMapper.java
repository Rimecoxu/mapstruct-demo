package org.example.mapper;

import org.example.dto.UserDTO;
import org.example.model.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Condition;
import org.mapstruct.factory.Mappers;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

/**
 * 【知识点集合】用户映射器 - 涵盖多个核心知识点
 *
 * 本 Mapper 演示：
 * 1. @Mapping - 字段名不同时的显式映射
 * 2. 嵌套属性平铺 - address.city → city
 * 3. 忽略字段 - password 不映射
 * 4. 集合映射 - List/Set/Stream
 * 5. @MappingTarget - 更新已有对象
 * 6. @InheritInverseConfiguration - 反向映射继承
 * 7. @Condition - 条件映射
 */
@Mapper(uses = AddressMapper.class)  // 组合使用 AddressMapper，用于嵌套对象 Address → AddressDTO
public interface UserMapper {

    UserMapper INSTANCE = Mappers.getMapper(UserMapper.class);

    // ==================== 基础映射 + 字段重命名 ====================

    /**
     * 【知识点3/4: @Mapping 字段重命名 + 嵌套属性平铺】
     *
     * - source="name" → target="userName"：字段名不同
     * - source="email" → target="emailAddress"：字段名不同
     * - source="address.city" → target="city"：嵌套对象属性直接平铺到目标对象
     * - target="password" ignore=true：敏感字段不映射
     * - target="fullInfo" ignore=true：该字段由外部逻辑填充
     * - address 属性自动委托给 AddressMapper（通过 uses 声明）
     */
    @Mapping(source = "name", target = "userName")
    @Mapping(source = "email", target = "emailAddress")
    @Mapping(source = "address.city", target = "city")
    @Mapping(target = "fullInfo", ignore = true)
    UserDTO toDTO(UserEntity entity);

    /**
     * 【知识点15: @InheritInverseConfiguration 反向映射】
     *
     * 自动继承 toDTO 方法的映射配置，并反转 source/target。
     * 即：userName → name，emailAddress → email
     *
     * 注意：嵌套属性平铺（address.city → city）的反向映射无法自动继承，
     * 如果反向也需要此映射，需要手动声明。
     */
    @InheritInverseConfiguration(name = "toDTO")
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "address", ignore = true)
    UserEntity toEntity(UserDTO dto);

    // ==================== 集合映射 ====================

    /**
     * 【知识点8: 集合映射 - List】
     *
     * MapStruct 自动遍历 List，对每个元素调用 toDTO(UserEntity)。
     * 你不需要手写 for 循环！
     */
    List<UserDTO> toDTOList(List<UserEntity> entities);

    /**
     * 【知识点8: 集合映射 - Set】
     */
    Set<UserDTO> toDTOSet(Set<UserEntity> entities);

    /**
     * 【知识点9: Stream 映射】
     *
     * MapStruct 同样支持 Stream 映射，生成的代码使用 Stream.map()。
     */
    Stream<UserDTO> toDTOStream(Stream<UserEntity> entities);

    /**
     * 【知识点9: Stream → List】
     *
     * 还支持 Stream 到 List 的跨容器映射。
     */
    List<UserDTO> streamToList(Stream<UserEntity> entities);

    // ==================== 更新已有对象 ====================

    /**
     * 【知识点12: @MappingTarget 更新已有对象】
     *
     * 不创建新的 DTO，而是把 entity 的属性"覆盖"到已有的 dto 上。
     * 使用场景：数据库更新操作，先查出实体，再用请求参数部分更新。
     *
     * @param entity 源数据
     * @param dto    要被更新的目标对象
     */
    @Mapping(source = "name", target = "userName")
    @Mapping(source = "email", target = "emailAddress")
    @Mapping(source = "address.city", target = "city")
    @Mapping(target = "fullInfo", ignore = true)
    void updateDTO(UserEntity entity, @MappingTarget UserDTO dto);

    // ==================== 条件映射 ====================

    /**
     * 【知识点17: @Condition 条件映射】
     *
     * 该方法作为条件判断函数：只有返回 true 时，MapStruct 才会对该类型的属性进行映射。
     * 效果：当源 String 值为 null 或空白字符串时，跳过映射（保留目标原值）。
     */
    @Condition
    default boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
