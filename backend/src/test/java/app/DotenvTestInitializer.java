package app;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;

public class DotenvTestInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {
    
    @Override
    public void initialize(ConfigurableApplicationContext applicationContext) {
        // Load .env file before Spring context starts
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
        dotenv.entries().forEach(entry -> {
            var key = entry.getKey();
            var value = entry.getValue();
            System.setProperty(key, value);

            // Bridge env-style uppercase variable to Spring placeholder naming
            if ("PERPLEXITY_API_KEY".equalsIgnoreCase(key)) {
                System.setProperty("perplexity.api.key", value);
            }
        });
    }
}