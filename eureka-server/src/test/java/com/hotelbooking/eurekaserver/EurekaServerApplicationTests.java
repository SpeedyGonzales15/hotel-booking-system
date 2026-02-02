package com.hotelbooking.eurekaserver;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@ActiveProfiles("test")
class EurekaServerApplicationTests {

    @Test
    void contextLoads() {
        // Проверяем, что контекст приложения загружается
        assertNotNull(EurekaServerApplication.class);
    }
    
    @Test
    void testEurekaServerInitialization() {
        // Тест проверяет, что Eureka Server может быть инициализирован
        // без ошибок конфигурации
        EurekaServerApplication.main(new String[]{});
    }
}