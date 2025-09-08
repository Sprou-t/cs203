package app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import io.github.cdimascio.dotenv.Dotenv;

@SpringBootApplication
public class Application {

    public static void main(String[] args) {
        // Load .env file
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
        dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));

        // Specifically map CLERK_ISSUER_URI to the Spring property
        String clerkIssuerUri = System.getProperty("CLERK_ISSUER_URI");
        if (clerkIssuerUri != null) {
            System.setProperty("spring.security.oauth2.resourceserver.jwt.issuer-uri", clerkIssuerUri);
        }

        System.out.println("=== Environment Variables Debug ===");
        System.out.println("CLERK_ISSUER_URI: " + System.getProperty("CLERK_ISSUER_URI"));
        System.out.println("Spring OAuth2 issuer-uri: "
                + System.getProperty("spring.security.oauth2.resourceserver.jwt.issuer-uri"));
        System.out.println("=======================================");

        System.out.println(">>> Starting CS203 Application...");
        SpringApplication.run(Application.class, args);
    }
    
    @Component
    static class StartupLogger {
        @EventListener(ApplicationReadyEvent.class)
        public void onApplicationReady() {
            System.out.println("\n>>> CS203 APPLICATION IS RUNNING!");
            System.out.println(">>> Available at: http://localhost:8080");
            System.out.println(">>> Live reload is active - code changes will auto-restart");

            // Check if Spring picked up the OAuth2 configuration
            System.out.println("\n=== Spring OAuth2 Debug ===");
            System.out.println("OAuth2 issuer URI: " + System.getProperty("spring.security.oauth2.resourceserver.jwt.issuer-uri"));
            System.out.println("============================");
    
        }
    }
}
