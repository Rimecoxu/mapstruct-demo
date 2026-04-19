package org.example.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 车辆基类 - 演示子类映射 (@SubclassMapping)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Vehicle {
    private String brand;
    private String color;
}
