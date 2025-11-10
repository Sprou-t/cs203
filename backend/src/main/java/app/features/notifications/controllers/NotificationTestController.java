package app.features.notifications.controllers;

import app.features.newsroom.entities.NewsArticle;
import app.features.newsroom.repositories.NewsArticleRepository;
import app.features.notifications.services.NotificationService;
import app.features.notifications.services.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ⚠️ TESTING CONTROLLER - Remove before production deployment
 * This controller allows manual testing of the email notification system
 */
@RestController
@RequestMapping("/api/notifications/test")
public class NotificationTestController {

    private static final Logger log = LoggerFactory.getLogger(NotificationTestController.class);

    private final NotificationService notificationService;
    private final NewsArticleRepository newsArticleRepository;
    private final EmailService emailService;

    @Autowired
    public NotificationTestController(
            NotificationService notificationService,
            NewsArticleRepository newsArticleRepository,
            EmailService emailService) {
        this.notificationService = notificationService;
        this.newsArticleRepository = newsArticleRepository;
        this.emailService = emailService;
    }

    /**
     * Manually trigger email sending for existing articles
     * GET /api/notifications/test/send-emails?limit=3
     */
    @GetMapping("/send-emails")
    @PreAuthorize("hasRole('SuperAdmin')")
    public ResponseEntity<Map<String, Object>> testSendEmails(
            @RequestParam(defaultValue = "3") int limit) {
        
        try {
            log.info("📧 TEST: Manual email trigger requested (limit={})", limit);
            
            // Get most recent articles from database using Pageable
            PageRequest pageRequest = PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "createdAt"));
            List<NewsArticle> recentArticles = newsArticleRepository.findAll(pageRequest).getContent();

            if (recentArticles.isEmpty()) {
                log.warn("⚠️ No articles found in database");
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "No articles found in database");
                response.put("articleCount", 0);
                return ResponseEntity.ok(response);
            }

            log.info("📰 Found {} articles to send", recentArticles.size());
            
            // Trigger notification service
            notificationService.createNotificationsForNewArticles(recentArticles);
            
            log.info("✅ TEST: Email sending completed successfully");
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Emails sent successfully");
            response.put("articleCount", recentArticles.size());
            response.put("articles", recentArticles.stream()
                .map(a -> Map.of(
                    "newsId", a.getNewsId(),
                    "headline", a.getHeadline(),
                    "urgencyLevel", a.getUrgencyLevel()
                ))
                .toList());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("❌ TEST: Error sending emails", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            response.put("error", e.getClass().getSimpleName());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * Check email configuration status
     * GET /api/notifications/test/config
     */
    @GetMapping("/config")
    @PreAuthorize("hasRole('SuperAdmin')")
    public ResponseEntity<Map<String, Object>> checkConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("message", "Email configuration loaded");
        config.put("note", "API keys are hidden for security");
        return ResponseEntity.ok(config);
    }

    /**
     * Test email to a single user (saves on API quota)
     * POST /api/notifications/test/send-single?email=test@example.com
     */
    @PostMapping("/send-single")
    @PreAuthorize("hasRole('SuperAdmin')")
    public ResponseEntity<Map<String, Object>> testSendSingleEmail(
            @RequestParam String email) {
        
        try {
            log.info("📧 TEST: Single email test requested for: {}", email);
            
            // Get most recent 3 articles
            PageRequest pageRequest = PageRequest.of(0, 3, Sort.by(Sort.Direction.DESC, "createdAt"));
            List<NewsArticle> recentArticles = newsArticleRepository.findAll(pageRequest).getContent();

            if (recentArticles.isEmpty()) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "No articles found in database");
                return ResponseEntity.ok(response);
            }

            // Send email to single user only
            boolean emailSent = emailService.sendNewsDigest(email, recentArticles);
            
            if (!emailSent) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Failed to send email to " + email);
                return ResponseEntity.ok(response);
            }
            
            log.info("✅ TEST: Single email sent successfully to: {}", email);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Email sent to " + email);
            response.put("articleCount", recentArticles.size());
            response.put("recipient", email);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("❌ TEST: Error sending single email", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}
