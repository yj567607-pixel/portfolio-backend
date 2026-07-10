package com.indra.portfolio;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.data.mongodb.uri=mongodb://localhost:27017/test_db",
        "app.admin-api-key=test-key"
})
class PortfolioBackendApplicationTests {

    @Test
    void contextLoads() {
        // Verifies the Spring context wires up correctly (controllers, services, repos, config).
    }
}
