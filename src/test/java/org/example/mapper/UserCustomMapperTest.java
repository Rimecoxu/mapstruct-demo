package org.example.mapper;

import org.example.dto.UserDTO;
import org.example.model.UserEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 【模块7】@BeforeMapping / @AfterMapping 映射定制测试
 *
 * 验证映射前后的自定义逻辑是否正确执行。
 */
class UserCustomMapperTest {

    private final UserCustomMapper mapper = UserCustomMapper.INSTANCE;

    @Test
    @DisplayName("@BeforeMapping: name 为 null 时自动填充默认值")
    void shouldFillDefaultNameBeforeMapping() {
        UserEntity entity = UserEntity.builder()
                .id(1L)
                .name(null)  // null → @BeforeMapping 中设为 "匿名用户"
                .email("test@example.com")
                .build();

        UserDTO dto = mapper.toDTO(entity);

        assertEquals("匿名用户", dto.getUserName(), "@BeforeMapping 应将 null name 填充为 '匿名用户'");
        System.out.println("✅ @BeforeMapping 默认值填充: userName = " + dto.getUserName());
    }

    @Test
    @DisplayName("@BeforeMapping: email 首尾空格被 trim")
    void shouldTrimEmailBeforeMapping() {
        UserEntity entity = UserEntity.builder()
                .id(1L)
                .name("张三")
                .email("  spaces@example.com  ") // 有首尾空格
                .build();

        UserDTO dto = mapper.toDTO(entity);

        assertEquals("spaces@example.com", dto.getEmailAddress(), "email 应被 trim");
        System.out.println("✅ @BeforeMapping trim: emailAddress = " + dto.getEmailAddress());
    }

    @Test
    @DisplayName("@AfterMapping: fullInfo 被正确组装")
    void shouldAssembleFullInfoAfterMapping() {
        UserEntity entity = UserEntity.builder()
                .id(1L)
                .name("李四")
                .email("lisi@example.com")
                .build();

        UserDTO dto = mapper.toDTO(entity);

        assertEquals("李四 <lisi@example.com>", dto.getFullInfo(),
                "@AfterMapping 应组装 fullInfo = name <email>");
        System.out.println("✅ @AfterMapping 组装: fullInfo = " + dto.getFullInfo());
    }

    @Test
    @DisplayName("@AfterMapping: email 为 null 时 fullInfo 只有名字")
    void shouldHandleNullEmailInAfterMapping() {
        UserEntity entity = UserEntity.builder()
                .id(1L)
                .name("王五")
                .email(null)
                .build();

        UserDTO dto = mapper.toDTO(entity);

        assertEquals("王五", dto.getFullInfo(), "email 为 null 时 fullInfo 应只有名字");
        System.out.println("✅ @AfterMapping null email: fullInfo = " + dto.getFullInfo());
    }

    @Test
    @DisplayName("完整流程：@BeforeMapping → 映射 → @AfterMapping 串联执行")
    void shouldExecuteFullPipeline() {
        UserEntity entity = UserEntity.builder()
                .id(1L)
                .name(null)                         // → @BeforeMapping 填充为 "匿名用户"
                .email("  hello@world.com  ")        // → @BeforeMapping trim
                .age(18)
                .build();

        UserDTO dto = mapper.toDTO(entity);

        assertEquals("匿名用户", dto.getUserName());
        assertEquals("hello@world.com", dto.getEmailAddress());
        assertEquals("匿名用户 <hello@world.com>", dto.getFullInfo());

        System.out.println("✅ 完整流程验证:");
        System.out.println("  userName: " + dto.getUserName());
        System.out.println("  emailAddress: " + dto.getEmailAddress());
        System.out.println("  fullInfo: " + dto.getFullInfo());
    }
}
