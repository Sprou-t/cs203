package app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.github.cdimascio.dotenv.Dotenv;

@SpringBootApplication
@EnableScheduling
public class Application {

    private static final Logger logger = LoggerFactory.getLogger(Application.class);

    public static void main(String[] args) {
        // Load .env file before Spring context initialization
        loadEnvironmentVariables();

        logger.info("Starting CS203 Application...");

        SpringApplication app = new SpringApplication(Application.class);
        app.run(args);
        
        logger.info("=========CS203 APPLICATION STARTED SUCCESSFULLY!=========");
        logger.info("=========Backend is now running on: http://localhost:8080=========");
    }

    /**
     * Load environment variables from .env file
     * This should be called before Spring context initialization
     * 
     * AWS SDK requires both environment variables AND system properties:
     * - Environment variables: AWS_ACCESS_KEY_ID, AWS_SECRET_ACCESS_KEY, AWS_REGION
     * - System properties: aws.accessKeyId, aws.secretAccessKey, aws.region
     */
    private static void loadEnvironmentVariables() {
        try {
            Dotenv dotenv = Dotenv.configure()
                    .directory("./") // Look for .env in project root
                    .ignoreIfMissing()
                    .load();

            dotenv.entries().forEach(entry -> {
                String key = entry.getKey();
                String value = entry.getValue();

                // Set as system property (for Spring Boot)
                System.setProperty(key, value);

                // Also set AWS-specific system properties (AWS SDK fallback)
                if ("AWS_ACCESS_KEY_ID".equals(key)) {
                    System.setProperty("aws.accessKeyId", value);
                    logger.info("✓ AWS Access Key loaded from .env");
                } else if ("AWS_SECRET_ACCESS_KEY".equals(key)) {
                    System.setProperty("aws.secretAccessKey", value);
                    logger.info("✓ AWS Secret Key loaded from .env");
                } else if ("AWS_REGION".equals(key)) {
                    System.setProperty("aws.region", value);
                    logger.info("✓ AWS Region set to: {}", value);
                }
            });

            disableDevtoolsRestartWhenGeneratingEmbeddings(dotenv);

            logger.debug("Environment variables loaded successfully from .env");
        } catch (Exception e) {
            logger.warn("Could not load .env file: {}. Using system environment variables.", e.getMessage());
            disableDevtoolsRestartWhenGeneratingEmbeddings(null);
        }
    }

    private static void disableDevtoolsRestartWhenGeneratingEmbeddings(Dotenv dotenv) {
        String flagFromDotenv = dotenv != null ? dotenv.get("GENERATE_EMBEDDINGS") : null;
        String generateEmbeddingsFlag = firstNonBlank(
                System.getProperty("GENERATE_EMBEDDINGS"),
                System.getenv("GENERATE_EMBEDDINGS"),
                flagFromDotenv);

        if ("true".equalsIgnoreCase(generateEmbeddingsFlag)) {
            System.setProperty("spring.devtools.restart.enabled", "false");
            logger.info("Spring DevTools restart disabled while embeddings.generate=true");
        }
    }

    private static String firstNonBlank(String... values) {
        if (values == null) {
            return null;
        }
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }
}
