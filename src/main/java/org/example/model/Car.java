package org.example.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 轿车 - Vehicle 子类
 */
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Car extends Vehicle {
    private Integer seatCount;

    public Car(String brand, String color, Integer seatCount) {
        super(brand, color);
        this.seatCount = seatCount;
    }
}
