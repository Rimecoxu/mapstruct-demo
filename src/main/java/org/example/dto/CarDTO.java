package org.example.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 轿车 DTO
 */
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class CarDTO extends VehicleDTO {
    private Integer seatCount;

    public CarDTO(String brand, String color, Integer seatCount) {
        super(brand, color);
        this.seatCount = seatCount;
    }
}
