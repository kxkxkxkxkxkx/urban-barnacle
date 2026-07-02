package com.health.auth;

import com.health.common.utils.JwtUtil;
import org.junit.jupiter.api.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 认证服务单元测试 - 测试核心工具类（无需 Spring 容器和 Mock）
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AuthServiceTest {

    private JwtUtil jwtUtil;
    private BCryptPasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() throws Exception {
        passwordEncoder = new BCryptPasswordEncoder();

        jwtUtil = new JwtUtil();
        Field secretField = JwtUtil.class.getDeclaredField("secret");
        secretField.setAccessible(true);
        secretField.set(jwtUtil, "test-secret-key-for-junit-testing-purpose-256bit-long-key");
        Field expField = JwtUtil.class.getDeclaredField("expiration");
        expField.setAccessible(true);
        expField.set(jwtUtil, 3600000L); // 1 hour
    }

    // ==================== JWT 工具测试 ====================

    @Test
    @Order(1)
    @DisplayName("1. JWT Token 生成")
    void testJwtGenerate() {
        String token = jwtUtil.generateToken(100L, "admin");
        assertNotNull(token);
        assertFalse(token.isEmpty());
        System.out.println("✅ JWT Token 生成成功: " + token.substring(0, 30) + "...");
    }

    @Test
    @Order(2)
    @DisplayName("2. JWT Token 验证（有效Token）")
    void testJwtValidate() {
        String token = jwtUtil.generateToken(200L, "doctor01");
        assertTrue(jwtUtil.validateToken(token));
        System.out.println("✅ 有效Token验证通过");
    }

    @Test
    @Order(3)
    @DisplayName("3. JWT Token 验证（无效Token）")
    void testJwtValidateInvalid() {
        assertFalse(jwtUtil.validateToken("invalid-token"));
        assertFalse(jwtUtil.validateToken(""));
        assertFalse(jwtUtil.validateToken(null));
        System.out.println("✅ 无效Token拒绝通过");
    }

    @Test
    @Order(4)
    @DisplayName("4. JWT 解析用户名")
    void testJwtGetUsername() {
        String token = jwtUtil.generateToken(300L, "zhangsan");
        assertEquals("zhangsan", jwtUtil.getUsernameFromToken(token));
        System.out.println("✅ 用户名解析成功: zhangsan");
    }

    @Test
    @Order(5)
    @DisplayName("5. JWT 解析用户ID")
    void testJwtGetUserId() {
        String token = jwtUtil.generateToken(999L, "test");
        assertEquals(999L, jwtUtil.getUserIdFromToken(token));
        System.out.println("✅ 用户ID解析成功: 999");
    }

    // ==================== 密码加密测试 ====================

    @Test
    @Order(6)
    @DisplayName("6. BCrypt 密码加密")
    void testPasswordEncode() {
        String raw = "admin123";
        String encoded = passwordEncoder.encode(raw);
        assertNotNull(encoded);
        assertNotEquals(raw, encoded);
        assertTrue(encoded.startsWith("$2a$"));
        System.out.println("✅ 密码BCrypt加密成功: " + encoded.substring(0, 30) + "...");
    }

    @Test
    @Order(7)
    @DisplayName("7. BCrypt 密码匹配")
    void testPasswordMatch() {
        String raw = "doctor123";
        String encoded = passwordEncoder.encode(raw);
        assertTrue(passwordEncoder.matches(raw, encoded));
        System.out.println("✅ 密码匹配验证通过");
    }

    @Test
    @Order(8)
    @DisplayName("8. BCrypt 密码不匹配")
    void testPasswordMismatch() {
        String encoded = passwordEncoder.encode("correct_password");
        assertFalse(passwordEncoder.matches("wrong_password", encoded));
        System.out.println("✅ 错误密码拒绝通过");
    }

    // ==================== 工具类测试 ====================

    @Test
    @Order(9)
    @DisplayName("9. 测试不同的Token生成是唯一的")
    void testTokenUniqueness() {
        Set<String> tokens = new HashSet<>();
        for (int i = 0; i < 10; i++) {
            tokens.add(jwtUtil.generateToken((long) i, "user" + i));
        }
        assertEquals(10, tokens.size());
        System.out.println("✅ 10个Token全部唯一");
    }

    @Test
    @Order(10)
    @DisplayName("10. 测试BCrypt盐值随机性")
    void testBcryptSaltRandomness() {
        String raw = "same_password";
        String hash1 = passwordEncoder.encode(raw);
        String hash2 = passwordEncoder.encode(raw);
        assertNotEquals(hash1, hash2); // 相同密码产生不同hash
        assertTrue(passwordEncoder.matches(raw, hash1));
        assertTrue(passwordEncoder.matches(raw, hash2));
        System.out.println("✅ BCrypt随机盐值验证通过");
    }
}
