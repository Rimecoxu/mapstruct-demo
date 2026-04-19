package org.example.mapper;

import org.example.dto.UserDTO;
import org.example.model.UserEntity;
import org.mapstruct.AfterMapping;
import org.mapstruct.BeforeMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;

/**
 * 【知识点13: @BeforeMapping / @AfterMapping 映射定制】
 *
 * 演示在映射前后插入自定义逻辑。
 * 注意：使用 @BeforeMapping/@AfterMapping 时，通常使用 abstract class 而非 interface，
 * 这样可以直接写方法体，不需要 default 关键字。
 *
 * 使用场景：
 * - @BeforeMapping: 数据校验、预处理（如 trim、默认值填充）
 * - @AfterMapping: 数据增强、计算衍生字段、日志记录
 */
@Mapper
public abstract class UserCustomMapper {

    public static final UserCustomMapper INSTANCE = Mappers.getMapper(UserCustomMapper.class);

    /**
     * 抽象映射方法 - MapStruct 生成实现
     */
    @Mapping(source = "name", target = "userName")
    @Mapping(source = "email", target = "emailAddress")
    @Mapping(target = "city", ignore = true)
    @Mapping(target = "address", ignore = true)
    @Mapping(target = "fullInfo", ignore = true)
    public abstract UserDTO toDTO(UserEntity entity);

    /**
     * 【@BeforeMapping】在映射执行前调用
     *
     * 这里做数据预处理：如果 name 为 null，填充默认值。
     * MapStruct 生成的代码会在调用各种 setter 之前先调用此方法。
     */
    @BeforeMapping
    protected void preProcess(UserEntity entity) {
        if (entity.getName() == null) {
            entity.setName("匿名用户");
        }
        // 去除 email 首尾空格
        if (entity.getEmail() != null) {
            entity.setEmail(entity.getEmail().trim());
        }
    }

    /**
     * 【@AfterMapping】在映射执行后调用
     *
     * 这里做数据增强：组装 fullInfo 字段。
     * MapStruct 生成的代码会在所有 setter 调用完成后调用此方法。
     */
    @AfterMapping
    protected void postProcess(UserEntity entity, @MappingTarget UserDTO dto) {
        // 组装完整信息
        String fullInfo = dto.getUserName();
        if (dto.getEmailAddress() != null) {
            fullInfo += " <" + dto.getEmailAddress() + ">";
        }
        dto.setFullInfo(fullInfo);
    }
}
