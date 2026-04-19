package org.example.mapper;

import org.example.dto.AddressDTO;
import org.example.model.Address;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * 【知识点】地址映射器 - 同名属性自动映射
 *
 * 当源对象和目标对象的属性名完全一致时，MapStruct 自动生成映射代码，无需任何 @Mapping 注解。
 * 这是 MapStruct 最基础的用法，也是 "Convention over Configuration" 的体现。
 */
@Mapper
public interface AddressMapper {

    AddressMapper INSTANCE = Mappers.getMapper(AddressMapper.class);

    /**
     * Address → AddressDTO
     * street, city, zipCode 三个属性名完全一致，自动映射
     */
    AddressDTO toDTO(Address address);

    /**
     * AddressDTO → Address（反向映射，属性名一致也是自动的）
     */
    Address toEntity(AddressDTO dto);
}
