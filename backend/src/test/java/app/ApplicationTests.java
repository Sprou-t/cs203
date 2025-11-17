package app;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.flyway.enabled=false",
        "seed.coordinates.enabled=false",
        "GOOGLE_MAPS_API_KEY=test-api-key-for-unit-tests",
        "spring.main.allow-bean-definition-overriding=true",
        "resend.api.key=test-resend-api-key-for-unit-tests",
        "app.frontend.url=http://localhost:3000"
})
@ContextConfiguration(initializers = DotenvTestInitializer.class)
class ApplicationTests {
    @Test
    void contextLoads() {
        // Empty test that verifies the application context loads successfully
    }
}
