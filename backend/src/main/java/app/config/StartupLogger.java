package app.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Component responsible for logging application startup information
 */
@Component
public class StartupLogger {

    private static final Logger logger = LoggerFactory.getLogger(StartupLogger.class);

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        logger.info("=======================================");
        logger.info("CS203 APPLICATION IS RUNNING!");
        logger.info("Available at: http://localhost:8080");
        logger.info("Live reload is active - code changes will auto-restart");
        logger.info("=======================================");
    }
}
