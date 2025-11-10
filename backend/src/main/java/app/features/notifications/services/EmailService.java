package app.features.notifications.services;

import app.features.newsroom.entities.NewsArticle;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Service for sending emails using Resend API.
 * Handles sending news digest emails to users.
 */
@Service
@Slf4j
public class EmailService {

    @Value("${resend.api.key}")
    private String resendApiKey;

    @Value("${resend.from.email:onboarding@resend.dev}")
    private String fromEmail;

    @Value("${app.frontend.url:http://localhost:3000}")
    private String frontendUrl;

    private final OkHttpClient httpClient = new OkHttpClient();
    private final Gson gson = new Gson();
    private static final String RESEND_API_URL = "https://api.resend.com/emails";

    /**
     * Send news digest email to a user with multiple news articles.
     * 
     * @param toEmail Recipient email address
     * @param articles List of news articles to include in digest
     * @return true if email sent successfully
     */
    public boolean sendNewsDigest(String toEmail, List<NewsArticle> articles) {
        try {
            String htmlContent = buildNewsDigestHtml(articles);
            String subject = String.format("TariffEase News Digest - %d New Updates", articles.size());

            return sendEmail(toEmail, subject, htmlContent);
        } catch (Exception e) {
            log.error("Failed to send news digest to {}", toEmail, e);
            return false;
        }
    }

    /**
     * Send individual news alert for urgent news.
     */
    public boolean sendUrgentNewsAlert(String toEmail, NewsArticle article) {
        try {
            String htmlContent = buildUrgentNewsHtml(article);
            String subject = "🚨 Urgent Trade News: " + article.getHeadline();

            return sendEmail(toEmail, subject, htmlContent);
        } catch (Exception e) {
            log.error("Failed to send urgent news alert to {}", toEmail, e);
            return false;
        }
    }

    /**
     * Send a test email (for health checks and debugging).
     * Public method that can be called by HealthCheckService.
     * 
     * @param toEmail Recipient email address
     * @param subject Email subject
     * @param htmlContent Email HTML content
     * @return true if email sent successfully
     */
    public boolean sendTestEmail(String toEmail, String subject, String htmlContent) {
        try {
            return sendEmail(toEmail, subject, htmlContent);
        } catch (Exception e) {
            log.error("Failed to send test email to {}", toEmail, e);
            return false;
        }
    }

    /**
     * Core method to send email via Resend API using OkHttp.
     */
    private boolean sendEmail(String toEmail, String subject, String htmlContent) {
        try {
            JsonObject emailPayload = new JsonObject();
            emailPayload.addProperty("from", "TariffEase <" + fromEmail + ">");
            emailPayload.addProperty("to", toEmail);
            emailPayload.addProperty("subject", subject);
            emailPayload.addProperty("html", htmlContent);
            emailPayload.addProperty("reply_to", "support@tariffease.org");
            
            // Add custom headers to improve deliverability
            JsonObject headers = new JsonObject();
            headers.addProperty("X-Entity-Ref-ID", "tariffease-newsroom");
            headers.addProperty("List-Unsubscribe", "<https://tariffease.org/settings>");
            emailPayload.add("headers", headers);

            RequestBody body = RequestBody.create(
                emailPayload.toString(),
                MediaType.parse("application/json")
            );

            Request request = new Request.Builder()
                .url(RESEND_API_URL)
                .header("Authorization", "Bearer " + resendApiKey)
                .header("Content-Type", "application/json")
                .post(body)
                .build();

            try (Response response = httpClient.newCall(request).execute()) {
                if (response.isSuccessful()) {
                    log.info("✅ Email sent successfully to: {}", toEmail);
                    return true;
                } else {
                    String responseBody = response.body() != null ? response.body().string() : "No response body";
                    log.error("❌ Failed to send email to: {}. Status: {}, Response: {}", 
                              toEmail, response.code(), responseBody);
                    return false;
                }
            }
        } catch (Exception e) {
            log.error("❌ Exception sending email to {}", toEmail, e);
            return false;
        }
    }

    /**
     * Build HTML email for news digest with multiple articles.
     */
    private String buildNewsDigestHtml(List<NewsArticle> articles) {
        StringBuilder html = new StringBuilder();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM d, yyyy");

        html.append("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <style>
                    body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Arial, sans-serif; margin: 0; padding: 0; background-color: #f3f4f6; }
                    .container { max-width: 600px; margin: 0 auto; background-color: #ffffff; }
                    .header { background: linear-gradient(135deg, #0891b2 0%, #06b6d4 100%); padding: 30px 20px; text-align: center; }
                    .header h1 { color: #ffffff; margin: 0; font-size: 28px; }
                    .header p { color: #e0f2fe; margin: 8px 0 0 0; font-size: 14px; }
                    .content { padding: 30px 20px; }
                    .news-card { border: 1px solid #e5e7eb; border-radius: 8px; padding: 20px; margin-bottom: 20px; }
                    .news-card:hover { box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1); }
                    .badge { display: inline-block; padding: 4px 12px; border-radius: 12px; font-size: 11px; font-weight: 600; text-transform: uppercase; margin-right: 8px; }
                    .badge-urgent { background-color: #fee2e2; color: #991b1b; }
                    .badge-high { background-color: #fed7aa; color: #9a3412; }
                    .badge-medium { background-color: #fef3c7; color: #92400e; }
                    .badge-low { background-color: #d1fae5; color: #065f46; }
                    .impact-badge { background-color: #dbeafe; color: #1e40af; }
                    .news-title { font-size: 18px; font-weight: 600; color: #111827; margin: 12px 0; line-height: 1.4; }
                    .news-summary { font-size: 14px; color: #4b5563; line-height: 1.6; margin: 12px 0; }
                    .impact-box { background-color: #f0fdfa; border-left: 4px solid: #14b8a6; padding: 12px; margin: 12px 0; border-radius: 4px; }
                    .impact-title { font-size: 12px; font-weight: 600; color: #0f766e; text-transform: uppercase; margin-bottom: 6px; }
                    .impact-text { font-size: 13px; color: #134e4a; line-height: 1.5; }
                    .footer { background-color: #f9fafb; padding: 20px; text-align: center; font-size: 12px; color: #6b7280; }
                    .footer a { color: #0891b2; text-decoration: none; }
                    .cta-button { display: inline-block; background-color: #0891b2; color: #ffffff; padding: 10px 20px; border-radius: 6px; text-decoration: none; font-weight: 600; margin-top: 12px; }
                    .cta-button:hover { background-color: #0e7490; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>🌍 TariffEase News Digest</h1>
                        <p>Your daily update on tariffs and trade policy</p>
                    </div>
                    <div class="content">
            """);

        for (NewsArticle article : articles) {
            String urgencyClass = switch (article.getUrgencyLevel().toLowerCase()) {
                case "urgent" -> "badge-urgent";
                case "high" -> "badge-high";
                case "medium" -> "badge-medium";
                default -> "badge-low";
            };

            html.append(String.format("""
                <div class="news-card">
                    <div>
                        <span class="badge %s">%s</span>
                """, urgencyClass, article.getUrgencyLevel().toUpperCase()));

            if (article.getAffectedPercentage() != null) {
                String direction = article.getAffectedDirection().name();
                String arrow = direction.equals("NEGATIVE") ? "↑" : "↓";
                html.append(String.format(
                    "<span class=\"badge impact-badge\">Cost %s %d%%</span>",
                    arrow, article.getAffectedPercentage()
                ));
            }

            html.append("</div>");
            html.append(String.format("<div class=\"news-title\">%s</div>", article.getHeadline()));
            html.append(String.format("<div class=\"news-summary\">%s</div>", 
                article.getSummary().substring(0, Math.min(200, article.getSummary().length())) + "..."));

            if (article.getUserImpact() != null) {
                html.append("""
                    <div class="impact-box">
                        <div class="impact-title">👤 Impact for You</div>
                        <div class="impact-text">%s</div>
                    </div>
                    """.formatted(article.getUserImpact()));
            }

            html.append(String.format(
                "<a href=\"%s/newsroom/%d\" class=\"cta-button\">Read Full Article →</a>",
                "http://localhost:3000", // TODO: Replace with actual frontend URL
                article.getNewsId()
            ));

            html.append("</div>");
        }

        html.append("""
                    </div>
                    <div class="footer">
                        <p><strong>TariffEase</strong> - Your Trade Intelligence Platform</p>
                        <p>You're receiving this email because you signed up for trade policy updates at tariffease.org</p>
                        <p>
                            <a href="https://tariffease.org/newsroom">View in Browser</a> | 
                            <a href="https://tariffease.org/settings">Manage Preferences</a> | 
                            <a href="mailto:support@tariffease.org">Contact Us</a>
                        </p>
                        <p style="font-size: 11px; color: #9ca3af; margin-top: 20px;">
                            © 2025 TariffEase. All rights reserved.<br>
                            To unsubscribe from these emails, please update your notification preferences in your account settings.
                        </p>
                    </div>
                </div>
            </body>
            </html>
            """);

        return html.toString();
    }

    /**
     * Build HTML for urgent news alert.
     */
    private String buildUrgentNewsHtml(NewsArticle article) {
        return String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <style>
                    body { font-family: Arial, sans-serif; background-color: #fef2f2; margin: 0; padding: 20px; }
                    .container { max-width: 600px; margin: 0 auto; background-color: #ffffff; border-radius: 8px; overflow: hidden; border: 2px solid #ef4444; }
                    .header { background-color: #dc2626; padding: 30px 20px; text-align: center; color: white; }
                    .content { padding: 30px 20px; }
                    .title { font-size: 22px; font-weight: bold; color: #111827; margin-bottom: 16px; }
                    .summary { font-size: 16px; color: #374151; line-height: 1.6; margin-bottom: 20px; }
                    .cta-button { display: inline-block; background-color: #dc2626; color: #ffffff; padding: 12px 24px; border-radius: 6px; text-decoration: none; font-weight: 600; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>🚨 URGENT TRADE NEWS ALERT</h1>
                    </div>
                    <div class="content">
                        <div class="title">%s</div>
                        <div class="summary">%s</div>
                        <a href="http://localhost:3000/newsroom/%d" class="cta-button">View Details →</a>
                    </div>
                </div>
            </body>
            </html>
            """, article.getHeadline(), article.getSummary(), article.getNewsId());
    }
}
