package org.example.mapper;

import org.example.dto.BikeDTO;
import org.example.dto.CarDTO;
import org.example.dto.VehicleDTO;
import org.example.model.Bike;
import org.example.model.Car;
import org.example.model.Vehicle;
import org.mapstruct.Mapper;
import org.mapstruct.SubclassMapping;
import org.mapstruct.factory.Mappers;

/**
 * 【知识点16: 子类映射 @SubclassMapping】(MapStruct 1.5+)
 *
 * 处理继承层次的多态映射。
 * 当方法参数是父类型时，MapStruct 根据实际传入的子类实例，
 * 自动选择对应的子类映射逻辑。
 *
 * 继承关系：
 * Vehicle → Car（轿车）
 *         → Bike（自行车）
 *
 * VehicleDTO → CarDTO
 *            → BikeDTO
 */
@Mapper
public interface VehicleMapper {

    VehicleMapper INSTANCE = Mappers.getMapper(VehicleMapper.class);

    /**
     * 多态映射：
     * - 传入 Car 实例 → 返回 CarDTO
     * - 传入 Bike 实例 → 返回 BikeDTO
     * - 传入 Vehicle 实例 → 返回 VehicleDTO
     */
    @SubclassMapping(source = Car.class, target = CarDTO.class)
    @SubclassMapping(source = Bike.class, target = BikeDTO.class)
    VehicleDTO toDTO(Vehicle vehicle);

    /**
     * 子类型的独立映射方法（MapStruct 在多态映射时会自动调用这些方法）
     */
    CarDTO toCarDTO(Car car);

    BikeDTO toBikeDTO(Bike bike);
}
