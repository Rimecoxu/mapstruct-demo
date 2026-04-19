package org.example.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户 DTO - 对外暴露的数据对象
 * 注意：字段名与 UserEntity 有部分不同（演示 @Mapping）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
    private Long id;
    private String userName;        // 对应 UserEntity.name
    private String emailAddress;    // 对应 UserEntity.email
    private Integer age;
    private String city;            // 对应 UserEntity.address.city（嵌套属性平铺）
    private AddressDTO address;
    private String fullInfo;        // 由 @AfterMapping 填充
}
