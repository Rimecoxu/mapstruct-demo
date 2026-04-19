package org.example.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 自行车 - Vehicle 子类
 */
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Bike extends Vehicle {
    private Boolean hasBasket;

    public Bike(String brand, String color, Boolean hasBasket) {
        super(brand, color);
        this.hasBasket = hasBasket;
    }
}
