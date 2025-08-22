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
        dotenv.entries().forEach(entry -> 
            System.setProperty(entry.getKey(), entry.getValue())
        );
        
        System.out.println(">>> Starting CS203 Application...");
        SpringApplication.run(Application.class, args);
    }
    
    @Component
    static class StartupLogger {
        @EventListener(ApplicationReadyEvent.class)
        public void onApplicationReady() {
            System.out.println("\n>>> CS203 APPLICATION IS RUNNING!");
            System.out.println(">>> Available at: http://localhost:8080");
            System.out.println(">>> Live reload is active - code changes lead to auto-restart!\n");
        }
    }
}
