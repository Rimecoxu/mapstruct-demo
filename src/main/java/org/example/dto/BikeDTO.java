package org.example.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 自行车 DTO
 */
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class BikeDTO extends VehicleDTO {
    private Boolean hasBasket;

    public BikeDTO(String brand, String color, Boolean hasBasket) {
        super(brand, color);
        this.hasBasket = hasBasket;
    }
}
