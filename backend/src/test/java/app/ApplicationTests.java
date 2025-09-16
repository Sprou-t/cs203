package app;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest
@TestPropertySource(properties = "spring.flyway.enabled=false")
@ContextConfiguration(initializers = DotenvTestInitializer.class)
class ApplicationTests {
// Empty for now
    @Test
    void contextLoads() {
    }
}
