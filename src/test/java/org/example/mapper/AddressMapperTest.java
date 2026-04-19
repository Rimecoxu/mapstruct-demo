package org.example.mapper;

import org.example.dto.AddressDTO;
import org.example.model.Address;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 【模块1】基础映射测试
 *
 * 验证同名属性自动映射的效果
 */
class AddressMapperTest {

    private final AddressMapper mapper = AddressMapper.INSTANCE;

    @Test
    @DisplayName("同名属性自动映射：Address → AddressDTO")
    void shouldMapAddressToDTO() {
        // Given: 准备一个 Address 对象
        Address address = Address.builder()
                .street("中关村大街1号")
                .city("北京")
                .zipCode("100080")
                .build();

        // When: 执行映射
        AddressDTO dto = mapper.toDTO(address);

        // Then: 验证所有属性都正确映射
        assertNotNull(dto);
        assertEquals("中关村大街1号", dto.getStreet());
        assertEquals("北京", dto.getCity());
        assertEquals("100080", dto.getZipCode());

        System.out.println("✅ 映射结果: " + dto);
    }

    @Test
    @DisplayName("反向映射：AddressDTO → Address")
    void shouldMapDTOToAddress() {
        // Given
        AddressDTO dto = AddressDTO.builder()
                .street("南京路100号")
                .city("上海")
                .zipCode("200001")
                .build();

        // When
        Address address = mapper.toEntity(dto);

        // Then
        assertNotNull(address);
        assertEquals("南京路100号", address.getStreet());
        assertEquals("上海", address.getCity());
        assertEquals("200001", address.getZipCode());

        System.out.println("✅ 反向映射结果: " + address);
    }

    @Test
    @DisplayName("null 源对象 → 返回 null")
    void shouldReturnNullWhenSourceIsNull() {
        AddressDTO dto = mapper.toDTO(null);
        assertNull(dto, "源对象为 null 时，应返回 null");
        System.out.println("✅ null 源 → null 结果");
    }
}
