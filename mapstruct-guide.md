# MapStruct 完全学习指南

> **版本**: MapStruct 1.6.3 | **Java**: 8+（本项目使用 JDK 8 编译）  
> **官方文档**: https://mapstruct.org/documentation/stable/reference/html/

---

## 目录

1. [MapStruct 是什么？](#1-mapstruct-是什么)
2. [核心原理：编译期代码生成](#2-核心原理编译期代码生成)
3. [基础映射](#3-基础映射)
4. [字段名不一致：@Mapping](#4-字段名不一致mapping)
5. [数据类型转换](#5-数据类型转换)
6. [嵌套对象映射](#6-嵌套对象映射)
7. [多源参数映射](#7-多源参数映射)
8. [集合映射（List / Set / Map）](#8-集合映射list--set--map)
9. [Stream 映射](#9-stream-映射)
10. [枚举映射](#10-枚举映射)
11. [表达式、默认值与常量](#11-表达式默认值与常量)
12. [更新已有对象：@MappingTarget](#12-更新已有对象mappingtarget)
13. [映射定制：@BeforeMapping / @AfterMapping](#13-映射定制beforemapping--aftermapping)
14. [Mapper 的获取方式](#14-mapper-的获取方式)
15. [反向映射：@InheritInverseConfiguration](#15-反向映射inheritinverseconfiguration)
16. [子类映射：@SubclassMapping](#16-子类映射subclassmapping)
17. [条件映射：@Condition](#17-条件映射condition)
18. [忽略字段](#18-忽略字段)
19. [Mapper 组合：uses 属性](#19-mapper-组合uses-属性)
20. [与 Lombok 集成](#20-与-lombok-集成)
21. [编译器配置选项](#21-编译器配置选项)
22. [Spring Boot 集成实战](#22-spring-boot-集成实战)
23. [常见问题与最佳实践](#23-常见问题与最佳实践)

---

## 1. MapStruct 是什么？

MapStruct 是一个 **Java 注解处理器（Annotation Processor）**，用于自动生成类型安全的 Bean 映射代码。

**核心定位**: 解决 Java 项目中 Entity ↔ DTO ↔ VO 之间频繁的属性拷贝问题。

### 与其他方案对比

| 方案 | 原理 | 性能 | 类型安全 | 调试友好 |
|------|------|------|----------|----------|
| **MapStruct** | 编译期代码生成 | ⭐⭐⭐⭐⭐ 极快 | ✅ 编译期报错 | ✅ 可查看生成代码 |
| BeanUtils (Spring) | 运行时反射 | ⭐⭐ 较慢 | ❌ 运行时才发现 | ❌ 反射黑盒 |
| BeanCopier (cglib) | 运行时字节码 | ⭐⭐⭐⭐ 快 | ❌ 运行时才发现 | ❌ 动态字节码 |
| ModelMapper | 运行时反射+约定 | ⭐⭐ 较慢 | ❌ 运行时才发现 | ❌ 复杂配置 |
| 手写 setter | 无额外开销 | ⭐⭐⭐⭐⭐ 极快 | ✅ | ✅ | 
| Dozer | XML+反射 | ⭐ 慢 | ❌ | ❌ |

**结论**: MapStruct = 手写 setter 的性能 + 自动化的便利 + 编译期的安全。

---

## 2. 核心原理：编译期代码生成

```
┌────────────────┐     javac 编译      ┌──────────────────────┐
│  Mapper 接口   │ ──────────────────→  │  MapStruct 注解处理器 │
│  (你写的代码)   │                     │  (mapstruct-processor)│
└────────────────┘                     └──────────┬───────────┘
                                                  │ 生成
                                                  ▼
                                       ┌──────────────────────┐
                                       │  MapperImpl.java     │
                                       │  (纯 getter/setter)  │
                                       └──────────────────────┘
```

**关键理解**：
1. 你只需要定义一个 `interface`（或 `abstract class`），声明映射方法签名
2. MapStruct 在**编译期**自动生成该接口的实现类（`XxxMapperImpl`）
3. 生成的代码是**纯粹的 getter/setter 调用**，没有反射，性能等同于手写
4. 生成的代码可以在 `target/generated-sources` 目录中查看和调试

---

## 3. 基础映射

当源对象和目标对象的**属性名完全相同**时，MapStruct 自动映射，无需任何额外配置。

```java
// 源对象
public class UserEntity {
    private Long id;
    private String name;
    private String email;
    // getter/setter ...
}

// 目标对象
public class UserDTO {
    private Long id;
    private String name;
    private String email;
    // getter/setter ...
}

// Mapper 接口 - 就是这么简单！
@Mapper
public interface UserMapper {
    UserMapper INSTANCE = Mappers.getMapper(UserMapper.class);
    
    UserDTO toDTO(UserEntity entity);
}
```

**生成的代码大致是**：
```java
public class UserMapperImpl implements UserMapper {
    @Override
    public UserDTO toDTO(UserEntity entity) {
        if (entity == null) return null;
        UserDTO dto = new UserDTO();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setEmail(entity.getEmail());
        return dto;
    }
}
```

---

## 4. 字段名不一致：@Mapping

当源和目标的属性名不同时，使用 `@Mapping` 注解指定映射关系。

```java
@Mapper
public interface UserMapper {
    
    @Mapping(source = "name", target = "userName")       // name → userName
    @Mapping(source = "email", target = "emailAddress")  // email → emailAddress
    UserDTO toDTO(UserEntity entity);
}
```

**嵌套属性访问**（用 `.` 导航）：
```java
@Mapping(source = "address.city", target = "city")  // 从嵌套对象中取值
UserDTO toDTO(UserEntity entity);
```

---

## 5. 数据类型转换

### 5.1 隐式类型转换

MapStruct 自动处理以下类型转换，无需额外配置：
- 基本类型 ↔ 包装类型（`int` ↔ `Integer`）
- 数字类型之间（`int` ↔ `long`、`int` ↔ `double`）
- `String` ↔ 基本类型/包装类型
- `BigDecimal` ↔ `String`
- `Date` ↔ `String`（需配合 `dateFormat`）
- `enum` ↔ `String`

### 5.2 数字格式化

```java
@Mapping(source = "price", target = "priceStr", numberFormat = "$#.00")
OrderDTO toDTO(OrderEntity entity);
// 12345.6 → "$12345.60"
```

### 5.3 日期格式化

```java
@Mapping(source = "createTime", target = "createTimeStr", dateFormat = "yyyy-MM-dd HH:mm:ss")
OrderDTO toDTO(OrderEntity entity);
```

---

## 6. 嵌套对象映射

当属性是另一个对象时，MapStruct 会**自动查找**匹配的映射方法。

```java
@Mapper
public interface OrderMapper {
    OrderMapper INSTANCE = Mappers.getMapper(OrderMapper.class);
    
    OrderDTO toDTO(OrderEntity entity);
    
    // MapStruct 发现 OrderEntity 中有 Address 类型的属性，
    // 会自动调用这个方法来映射嵌套对象
    AddressDTO toDTO(Address address);
}
```

---

## 7. 多源参数映射

可以从**多个源对象**合并到一个目标对象。

```java
@Mapper
public interface OrderMapper {
    
    @Mapping(source = "user.name", target = "customerName")
    @Mapping(source = "order.id", target = "orderId")
    @Mapping(source = "order.totalAmount", target = "amount")
    OrderSummaryDTO toSummary(UserEntity user, OrderEntity order);
}
```

---

## 8. 集合映射（List / Set / Map）

只要定义了**元素之间**的映射方法，MapStruct 会自动处理集合映射。

```java
@Mapper
public interface UserMapper {
    
    UserDTO toDTO(UserEntity entity);
    
    // MapStruct 自动对每个元素调用 toDTO(UserEntity)
    List<UserDTO> toDTOList(List<UserEntity> entities);
    
    Set<UserDTO> toDTOSet(Set<UserEntity> entities);
}
```

### Map 映射

```java
@Mapper
public interface MapMapper {
    Map<String, TargetValue> toTargetMap(Map<String, SourceValue> source);
}
```

---

## 9. Stream 映射

MapStruct 也支持 `Stream` 的映射：

```java
@Mapper
public interface UserMapper {
    UserDTO toDTO(UserEntity entity);
    
    // Stream<Entity> → Stream<DTO>
    Stream<UserDTO> toDTOStream(Stream<UserEntity> entities);
    
    // Stream<Entity> → List<DTO>（也支持）
    List<UserDTO> streamToList(Stream<UserEntity> entities);
}
```

---

## 10. 枚举映射

### 10.1 同名枚举值 - 自动映射

```java
// 如果两个枚举的值名相同，自动映射
public enum OrderStatus { CREATED, PAID, SHIPPED }
public enum OrderStatusDTO { CREATED, PAID, SHIPPED }
```

### 10.2 不同名枚举值 - @ValueMapping

```java
@Mapper
public interface OrderStatusMapper {
    
    @ValueMapping(source = "CREATED", target = "NEW")
    @ValueMapping(source = "PAID", target = "PROCESSING")
    OrderStatusDTO toDTO(OrderStatus status);
}
```

### 10.3 特殊常量

- `MappingConstants.ANY_REMAINING` - 将所有未显式映射的源值映射到某个目标值
- `MappingConstants.ANY_UNMAPPED` - 将所有未映射的源值映射到某个目标值
- `MappingConstants.NULL` - 处理 null 值的映射

```java
@ValueMapping(source = MappingConstants.ANY_REMAINING, target = "UNKNOWN")
OrderStatusDTO toDTO(OrderStatus status);
```

---

## 11. 表达式、默认值与常量

### 11.1 默认值（defaultValue）

当源属性为 `null` 时，使用默认值：

```java
@Mapping(source = "name", target = "name", defaultValue = "未知用户")
UserDTO toDTO(UserEntity entity);
```

### 11.2 常量（constant）

忽略源属性，直接使用固定值：

```java
@Mapping(target = "type", constant = "USER")
UserDTO toDTO(UserEntity entity);
```

### 11.3 表达式（expression）

使用 Java 表达式生成值：

```java
@Mapping(target = "createTime", expression = "java(java.time.LocalDateTime.now())")
UserDTO toDTO(UserEntity entity);
```

### 11.4 默认表达式（defaultExpression）

当源值为 null 时执行表达式：

```java
@Mapping(source = "id", target = "id", 
         defaultExpression = "java(java.util.UUID.randomUUID().toString())")
UserDTO toDTO(UserEntity entity);
```

---

## 12. 更新已有对象：@MappingTarget

不创建新对象，而是**更新已有对象**的属性：

```java
@Mapper
public interface UserMapper {
    
    // 将 entity 的属性更新到已有的 dto 中，返回更新后的 dto
    void updateDTO(UserEntity entity, @MappingTarget UserDTO dto);
}
```

**使用场景**: 数据库更新操作中，先查出实体，再用请求参数"覆盖"修改的字段。

---

## 13. 映射定制：@BeforeMapping / @AfterMapping

在映射的**前后执行**自定义逻辑。

```java
@Mapper
public abstract class UserMapper {
    
    @BeforeMapping
    protected void validate(UserEntity entity) {
        // 映射前的校验逻辑
        if (entity.getName() == null) {
            entity.setName("默认名");
        }
    }
    
    @AfterMapping
    protected void enrichDTO(UserEntity entity, @MappingTarget UserDTO dto) {
        // 映射后的增强逻辑
        dto.setFullInfo(dto.getName() + " (" + dto.getEmail() + ")");
    }
    
    public abstract UserDTO toDTO(UserEntity entity);
}
```

> **注意**: 使用 `@BeforeMapping`/`@AfterMapping` 时，Mapper 通常定义为 `abstract class` 而非 `interface`。

---

## 14. Mapper 的获取方式

### 14.1 Mappers 工厂（无依赖注入）

```java
@Mapper
public interface UserMapper {
    UserMapper INSTANCE = Mappers.getMapper(UserMapper.class);
}

// 使用
UserDTO dto = UserMapper.INSTANCE.toDTO(entity);
```

### 14.2 Spring 依赖注入

```java
@Mapper(componentModel = "spring")
public interface UserMapper {
    UserDTO toDTO(UserEntity entity);
}

// 使用
@Service
public class UserService {
    @Autowired
    private UserMapper userMapper;
}
```

### 14.3 CDI 依赖注入

```java
@Mapper(componentModel = "cdi")
public interface UserMapper { ... }
```

---

## 15. 反向映射：@InheritInverseConfiguration

避免写两遍映射配置：

```java
@Mapper
public interface UserMapper {
    
    @Mapping(source = "name", target = "userName")
    @Mapping(source = "email", target = "emailAddress")
    UserDTO toDTO(UserEntity entity);
    
    // 自动继承上面的配置，反转 source 和 target
    @InheritInverseConfiguration
    UserEntity toEntity(UserDTO dto);
}
```

---

## 16. 子类映射：@SubclassMapping

处理继承层次结构的映射（MapStruct 1.5+）：

```java
@Mapper
public interface VehicleMapper {
    
    @SubclassMapping(source = Car.class, target = CarDTO.class)
    @SubclassMapping(source = Bike.class, target = BikeDTO.class)
    VehicleDTO toDTO(Vehicle vehicle);
}
```

**效果**: 传入 `Car` 实例 → 自动映射为 `CarDTO`；传入 `Bike` → 映射为 `BikeDTO`。

---

## 17. 条件映射：@Condition

MapStruct 1.5+ 引入的条件映射，仅在满足条件时才进行映射：

```java
@Mapper
public interface UserMapper {
    
    UserDTO toDTO(UserEntity entity);
    
    // 只有当字符串非空时才映射
    @Condition
    default boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
```

---

## 18. 忽略字段

### 单个忽略

```java
@Mapping(target = "password", ignore = true)
UserDTO toDTO(UserEntity entity);
```

### 多个忽略

```java
@Mapping(target = "password", ignore = true)
@Mapping(target = "salt", ignore = true)
@Mapping(target = "internalId", ignore = true)
UserDTO toDTO(UserEntity entity);
```

### 全局策略：unmappedTargetPolicy

```java
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)  // 忽略所有未映射目标属性
public interface UserMapper { ... }
```

可选值：`IGNORE`（忽略）、`WARN`（编译警告）、`ERROR`（编译报错）

---

## 19. Mapper 组合：uses 属性

大型项目中，将 Mapper 按职责拆分后**组合使用**：

```java
@Mapper
public interface AddressMapper {
    AddressDTO toDTO(Address address);
}

@Mapper(uses = AddressMapper.class)  // 引入 AddressMapper
public interface UserMapper {
    UserDTO toDTO(UserEntity entity);
    // UserEntity 中的 Address 属性会自动委托给 AddressMapper 处理
}
```

---

## 20. 与 Lombok 集成

MapStruct 与 Lombok 可以完美配合，但需注意 **annotationProcessor 的顺序**：

```xml
<annotationProcessorPaths>
    <!-- Lombok 必须在前 -->
    <path>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <version>${lombok.version}</version>
    </path>
    <!-- Lombok 与 MapStruct 的绑定 -->
    <path>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok-mapstruct-binding</artifactId>
        <version>0.2.0</version>
    </path>
    <!-- MapStruct 在后 -->
    <path>
        <groupId>org.mapstruct</groupId>
        <artifactId>mapstruct-processor</artifactId>
        <version>${org.mapstruct.version}</version>
    </path>
</annotationProcessorPaths>
```

> **原因**: Lombok 先生成 getter/setter → MapStruct 再基于这些方法生成映射代码。

---

## 21. 编译器配置选项

| 选项 | 描述 | 默认值 |
|------|------|--------|
| `mapstruct.defaultComponentModel` | 默认组件模型，可选 `default`/`spring`/`cdi`/`jsr330` | `default` |
| `mapstruct.defaultInjectionStrategy` | 注入策略，`field` 或 `constructor` | `field` |
| `mapstruct.unmappedTargetPolicy` | 未映射目标属性策略 | `WARN` |
| `mapstruct.unmappedSourcePolicy` | 未映射源属性策略 | `IGNORE` |
| `mapstruct.verbose` | 是否输出详细日志 | `false` |
| `mapstruct.suppressGeneratorTimestamp` | 是否抑制生成时间戳 | `false` |

---

## 22. Spring Boot 集成实战

在 Spring Boot 项目中使用 MapStruct，核心变化只有一处：**`componentModel = "spring"`**。

### 22.1 核心区别：工厂模式 vs Spring 注入

```java
// ❌ 工厂模式（无 Spring）
@Mapper
public interface UserMapper {
    UserMapper INSTANCE = Mappers.getMapper(UserMapper.class);
    UserDTO toDTO(UserEntity entity);
}

// ✅ Spring 模式
@Mapper(componentModel = "spring")
public interface UserMapper {
    // 不再需要 INSTANCE 常量
    UserDTO toDTO(UserEntity entity);
}
```

### 22.2 生成代码的差异

MapStruct 会在生成的实现类上自动加 `@Component`：

```java
// 生成的 UserMapperImpl.java
@Component  // ← 自动添加，变成 Spring Bean
public class UserMapperImpl implements UserMapper {
    @Override
    public UserDTO toDTO(UserEntity entity) {
        // ... 纯 getter/setter 调用，和之前完全一样
    }
}
```

### 22.3 使用方式：直接注入

```java
@Service
public class UserService {

    @Autowired  // 或使用构造器注入
    private UserMapper userMapper;

    public UserDTO getUserById(Long id) {
        UserEntity entity = userRepository.findById(id).orElseThrow();
        return userMapper.toDTO(entity);
    }
}
```

### 22.4 uses 组合在 Spring 下的表现

非 Spring 模式下，组合 Mapper 通过 `INSTANCE` 获取。Spring 模式下自动改为**依赖注入**：

```java
@Mapper(componentModel = "spring", uses = AddressMapper.class)
public interface UserMapper {
    UserDTO toDTO(UserEntity entity);
}

@Mapper(componentModel = "spring")
public interface AddressMapper {
    AddressDTO toDTO(Address address);
}
```

生成的代码：

```java
@Component
public class UserMapperImpl implements UserMapper {

    @Autowired  // ← 自动注入，而不是 AddressMapper.INSTANCE
    private AddressMapper addressMapper;

    @Override
    public UserDTO toDTO(UserEntity entity) {
        // ...
        dto.setAddress(addressMapper.toDTO(entity.getAddress()));
    }
}
```

### 22.5 全局配置：避免每个 Mapper 重复写

**方式1：编译器参数（推荐，一处配置全局生效）**

```xml
<!-- pom.xml maven-compiler-plugin 中 -->
<compilerArgs>
    <arg>-Amapstruct.defaultComponentModel=spring</arg>
</compilerArgs>
```

这样所有 `@Mapper` 接口自动使用 Spring 模式，无需每个都写 `componentModel = "spring"`。

**方式2：`@MapperConfig` 共享配置**

```java
// 定义一次共享配置
@MapperConfig(componentModel = "spring")
public interface MapStructConfig {
}

// 各 Mapper 引用共享配置
@Mapper(config = MapStructConfig.class)
public interface UserMapper { ... }

@Mapper(config = MapStructConfig.class)
public interface OrderMapper { ... }
```

### 22.6 注入策略：字段注入 vs 构造器注入

```java
// 默认：字段注入（@Autowired 标注在字段上）
@Mapper(componentModel = "spring")

// 推荐：构造器注入（更符合 Spring 最佳实践，便于单元测试）
@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR)
```

构造器注入生成的代码：

```java
@Component
public class UserMapperImpl implements UserMapper {

    private final AddressMapper addressMapper;

    @Autowired  // 构造器注入
    public UserMapperImpl(AddressMapper addressMapper) {
        this.addressMapper = addressMapper;
    }
}
```

> 也可通过全局编译参数设置：`-Amapstruct.defaultInjectionStrategy=constructor`

### 22.7 Spring Boot 完整 pom.xml 示例

```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.x.x</version>
</parent>

<properties>
    <org.mapstruct.version>1.6.3</org.mapstruct.version>
    <lombok.version>1.18.36</lombok.version>
</properties>

<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>org.mapstruct</groupId>
        <artifactId>mapstruct</artifactId>
        <version>${org.mapstruct.version}</version>
    </dependency>
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <scope>provided</scope>
    </dependency>
</dependencies>

<build>
    <plugins>
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-compiler-plugin</artifactId>
            <configuration>
                <annotationProcessorPaths>
                    <path>
                        <groupId>org.projectlombok</groupId>
                        <artifactId>lombok</artifactId>
                        <version>${lombok.version}</version>
                    </path>
                    <path>
                        <groupId>org.projectlombok</groupId>
                        <artifactId>lombok-mapstruct-binding</artifactId>
                        <version>0.2.0</version>
                    </path>
                    <path>
                        <groupId>org.mapstruct</groupId>
                        <artifactId>mapstruct-processor</artifactId>
                        <version>${org.mapstruct.version}</version>
                    </path>
                </annotationProcessorPaths>
                <compilerArgs>
                    <arg>-Amapstruct.defaultComponentModel=spring</arg>
                    <arg>-Amapstruct.defaultInjectionStrategy=constructor</arg>
                </compilerArgs>
            </configuration>
        </plugin>
    </plugins>
</build>
```

### 22.8 一句话总结

> **其他所有用法（`@Mapping`、`@ValueMapping`、`@MappingTarget`、`@BeforeMapping` 等）在 Spring Boot 中完全不变**，唯一的变化就是获取 Mapper 实例的方式从 `Mappers.getMapper()` 变为 `@Autowired` 注入。

---

## 23. 常见问题与最佳实践

### ❌ 常见错误

1. **编译报错：找不到 XxxMapperImpl**
   - 原因: `mapstruct-processor` 未正确配置到 `annotationProcessorPaths`
   - 解决: 检查 pom.xml，确保 processor 在编译插件配置中

2. **Lombok + MapStruct 报错**
   - 原因: annotationProcessor 顺序不对
   - 解决: Lombok 在前，MapStruct 在后，加 `lombok-mapstruct-binding`

3. **IDEA 不识别生成的代码**
   - 解决: 安装 MapStruct Support 插件；或手动标记 `target/generated-sources` 为 Sources Root

### ✅ 最佳实践

1. **保持 Mapper 职责单一** - 按领域拆分 Mapper，不要一个 Mapper 干所有事
2. **显式配置 @Mapping** - 即使属性名相同，关键映射也建议显式声明，增加可读性
3. **使用 `unmappedTargetPolicy = ERROR`** - 上线项目建议设为 ERROR，避免遗漏字段
4. **不要在 expression 中写业务逻辑** - Mapper 应只做数据转换，业务逻辑放 Service 层
5. **审查生成的代码** - 出问题时去 `target/generated-sources` 查看 `XxxMapperImpl.java`
6. **使用 `@InheritInverseConfiguration`** - 避免写两遍映射配置
7. **配合 Lombok 使用** - 省去手写 getter/setter 的痛苦

---

## 项目用例代码结构

```
src/main/java/org/example/
├── model/             # 实体类（模拟数据库实体）
├── dto/               # DTO 类（模拟对外暴露的数据）
├── enums/             # 枚举类
├── mapper/            # MapStruct Mapper 接口
└── Main.java          # 入口演示

src/test/java/org/example/mapper/
└── *MapperTest.java   # 各模块的单元测试
```

每个测试类对应上述一个知识点模块，可以独立运行学习。
