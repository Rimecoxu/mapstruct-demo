package org.example.mapper;

import org.example.dto.BikeDTO;
import org.example.dto.CarDTO;
import org.example.dto.VehicleDTO;
import org.example.model.Bike;
import org.example.model.Car;
import org.example.model.Vehicle;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 【模块10】子类映射测试 @SubclassMapping
 *
 * 验证多态映射：根据实际传入的子类实例，自动选择对应映射。
 */
class VehicleMapperTest {

    private final VehicleMapper mapper = VehicleMapper.INSTANCE;

    @Test
    @DisplayName("多态映射：传入 Car → 返回 CarDTO")
    void shouldMapCarToCarDTO() {
        Vehicle car = new Car("特斯拉", "白色", 5);

        VehicleDTO dto = mapper.toDTO(car);

        assertInstanceOf(CarDTO.class, dto, "Car 实例应映射为 CarDTO");
        CarDTO carDTO = (CarDTO) dto;
        assertEquals("特斯拉", carDTO.getBrand());
        assertEquals("白色", carDTO.getColor());
        assertEquals(5, carDTO.getSeatCount());

        System.out.println("✅ Car → CarDTO: " + carDTO);
    }

    @Test
    @DisplayName("多态映射：传入 Bike → 返回 BikeDTO")
    void shouldMapBikeToBikeDTO() {
        Vehicle bike = new Bike("捷安特", "黑色", true);

        VehicleDTO dto = mapper.toDTO(bike);

        assertInstanceOf(BikeDTO.class, dto, "Bike 实例应映射为 BikeDTO");
        BikeDTO bikeDTO = (BikeDTO) dto;
        assertEquals("捷安特", bikeDTO.getBrand());
        assertEquals("黑色", bikeDTO.getColor());
        assertTrue(bikeDTO.getHasBasket());

        System.out.println("✅ Bike → BikeDTO: " + bikeDTO);
    }

    @Test
    @DisplayName("基类映射：传入 Vehicle → 返回 VehicleDTO")
    void shouldMapVehicleToVehicleDTO() {
        Vehicle vehicle = new Vehicle("通用", "灰色");

        VehicleDTO dto = mapper.toDTO(vehicle);

        // 既不是 Car 也不是 Bike，应映射为基类 VehicleDTO
        assertEquals("通用", dto.getBrand());
        assertEquals("灰色", dto.getColor());

        System.out.println("✅ Vehicle → VehicleDTO: " + dto);
    }

    @Test
    @DisplayName("独立子类映射方法")
    void shouldMapDirectly() {
        Car car = new Car("比亚迪", "红色", 4);
        CarDTO carDTO = mapper.toCarDTO(car);

        assertEquals("比亚迪", carDTO.getBrand());
        assertEquals(4, carDTO.getSeatCount());

        Bike bike = new Bike("凤凰", "绿色", false);
        BikeDTO bikeDTO = mapper.toBikeDTO(bike);

        assertEquals("凤凰", bikeDTO.getBrand());
        assertFalse(bikeDTO.getHasBasket());

        System.out.println("✅ 直接子类映射: CarDTO=" + carDTO + ", BikeDTO=" + bikeDTO);
    }
}
