package org.example.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 车辆 DTO 基类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VehicleDTO {
    private String brand;
    private String color;
}
