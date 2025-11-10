package app.features.notifications.services;

import app.features.newsroom.entities.NewsArticle;
import app.features.notifications.entities.Notification;
import app.features.notifications.repositories.NotificationRepository;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Service for managing user notifications.
 * Creates notifications for new articles and handles read/unread states.
 */
@Service
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final EmailService emailService;
    private final OkHttpClient httpClient;
    private final String clerkApiBaseUrl;
    private final Gson gson;

    @Autowired
    public NotificationService(
            NotificationRepository notificationRepository,
            EmailService emailService,
            OkHttpClient clerkHttpClient,
            String clerkApiBaseUrl) {
        this.notificationRepository = notificationRepository;
        this.emailService = emailService;
        this.httpClient = clerkHttpClient;
        this.clerkApiBaseUrl = clerkApiBaseUrl;
        this.gson = new Gson();
    }

    /**
     * Create notifications for all users about new articles and send email digest.
     * 
     * @param articles List of new articles to notify users about
     */
    @Transactional
    public void createNotificationsForNewArticles(List<NewsArticle> articles) {
        if (articles.isEmpty()) {
            log.info("No new articles to create notifications for");
            return;
        }

        try {
            // Fetch all users from Clerk
            List<String> userEmails = getAllUserEmails();
            log.info("Creating notifications for {} users about {} new articles", 
                userEmails.size(), articles.size());

            int notificationsCreated = 0;
            int emailsSent = 0;

            for (String email : userEmails) {
                // Get Clerk user ID for this email
                String clerkUserId = getClerkUserIdByEmail(email);
                if (clerkUserId == null) {
                    log.warn("Could not find Clerk user ID for email: {}", email);
                    continue;
                }

                // Create individual notifications for each article
                for (NewsArticle article : articles) {
                    // Check if notification already exists
                    if (!notificationRepository.existsByClerkUserIdAndNewsArticle_NewsId(clerkUserId, article.getNewsId())) {
                        Notification notification = Notification.builder()
                            .clerkUserId(clerkUserId)
                            .newsArticle(article)
                            .title(article.getHeadline())
                            .message(truncateMessage(article.getSummary(), 150))
                            .notificationType(article.getUrgencyLevel().equalsIgnoreCase("urgent") ? "URGENT_NEWS" : "NEW_ARTICLE")
                            .build();

                        notificationRepository.save(notification);
                        notificationsCreated++;
                    }
                }

                // Send email digest to user
                try {
                    boolean emailSent = emailService.sendNewsDigest(email, articles);
                    if (emailSent) {
                        emailsSent++;
                    }
                } catch (Exception e) {
                    log.error("Failed to send email digest to {}", email, e);
                }
            }

            log.info("✅ Created {} notifications and sent {} emails", notificationsCreated, emailsSent);

        } catch (Exception e) {
            log.error("❌ Failed to create notifications for new articles", e);
        }
    }

    /**
     * Get all unread notifications for a user.
     */
    public List<Notification> getUnreadNotifications(String clerkUserId) {
        return notificationRepository.findByClerkUserIdAndIsReadFalseOrderByCreatedAtDesc(clerkUserId);
    }

    /**
     * Get all notifications for a user (read and unread).
     */
    public List<Notification> getAllNotifications(String clerkUserId) {
        return notificationRepository.findByClerkUserIdOrderByCreatedAtDesc(clerkUserId);
    }

    /**
     * Get count of unread notifications for a user.
     */
    public long getUnreadCount(String clerkUserId) {
        return notificationRepository.countByClerkUserIdAndIsReadFalse(clerkUserId);
    }

    /**
     * Mark a specific notification as read.
     */
    @Transactional
    public void markAsRead(Long notificationId) {
        notificationRepository.findById(notificationId).ifPresent(notification -> {
            notification.markAsRead();
            notificationRepository.save(notification);
        });
    }

    /**
     * Mark all notifications as read for a user.
     */
    @Transactional
    public int markAllAsRead(String clerkUserId) {
        return notificationRepository.markAllAsReadForUser(clerkUserId);
    }

    /**
     * Fetch all user emails from Clerk.
     */
    private List<String> getAllUserEmails() {
        try {
            List<String> emails = new ArrayList<>();
            
            Request request = new Request.Builder()
                .url(clerkApiBaseUrl + "/users")
                .get()
                .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    String responseBody = response.body().string();
                    JsonArray users = gson.fromJson(responseBody, JsonArray.class);
                    
                    for (int i = 0; i < users.size(); i++) {
                        JsonObject user = users.get(i).getAsJsonObject();
                        JsonArray emailAddresses = user.has("email_addresses") 
                            ? user.getAsJsonArray("email_addresses") 
                            : null;
                        
                        if (emailAddresses != null && emailAddresses.size() > 0) {
                            JsonObject primaryEmail = emailAddresses.get(0).getAsJsonObject();
                            String email = primaryEmail.has("email_address") 
                                ? primaryEmail.get("email_address").getAsString() 
                                : null;
                            
                            if (email != null && !email.isEmpty()) {
                                emails.add(email);
                            }
                        }
                    }
                }
            }
            
            return emails;
        } catch (Exception e) {
            log.error("Failed to fetch users from Clerk", e);
            return List.of();
        }
    }

    /**
     * Get Clerk user ID by email address.
     */
    private String getClerkUserIdByEmail(String email) {
        try {
            Request request = new Request.Builder()
                .url(clerkApiBaseUrl + "/users")
                .get()
                .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    String responseBody = response.body().string();
                    JsonArray users = gson.fromJson(responseBody, JsonArray.class);
                    
                    for (int i = 0; i < users.size(); i++) {
                        JsonObject user = users.get(i).getAsJsonObject();
                        JsonArray emailAddresses = user.has("email_addresses") 
                            ? user.getAsJsonArray("email_addresses") 
                            : null;
                        
                        if (emailAddresses != null) {
                            for (int j = 0; j < emailAddresses.size(); j++) {
                                JsonObject emailObj = emailAddresses.get(j).getAsJsonObject();
                                String userEmail = emailObj.has("email_address") 
                                    ? emailObj.get("email_address").getAsString() 
                                    : null;
                                
                                if (email.equals(userEmail)) {
                                    return user.has("id") ? user.get("id").getAsString() : null;
                                }
                            }
                        }
                    }
                }
            }
            
            return null;
        } catch (Exception e) {
            log.error("Failed to get Clerk user ID for email: {}", email, e);
            return null;
        }
    }

    /**
     * Truncate message to specified length.
     */
    private String truncateMessage(String message, int maxLength) {
        if (message == null) return "";
        if (message.length() <= maxLength) return message;
        return message.substring(0, maxLength) + "...";
    }
}
