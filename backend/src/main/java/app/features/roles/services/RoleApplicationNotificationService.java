package app.features.roles.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Service for sending role application notifications
 * Currently logs notifications (email integration pending)
 */
@Service
public class RoleApplicationNotificationService {
    
    private static final Logger log = LoggerFactory.getLogger(RoleApplicationNotificationService.class);
    
    @Value("${app.email.enabled:false}")
    private boolean emailEnabled;
    
    @Value("${app.frontend.url}")
    private String frontendUrl;
    
    private final ClerkRoleService clerkRoleService;
    
    @Autowired
    public RoleApplicationNotificationService(ClerkRoleService clerkRoleService) {
        this.clerkRoleService = clerkRoleService;
    }
    
    /**
     * Notify SuperAdmins of new application
     * Falls back to logging if email not configured
     */
    public void notifySuperAdminsOfApplication(
        String applicantEmail,
        String applicantName,
        String requestedRole,
        String currentRole,
        String reason
    ) {
        String message = String.format(
            "New %s application from %s (%s → %s)",
            requestedRole, applicantEmail, currentRole, requestedRole
        );
        
        if (emailEnabled) {
            try {
                // TODO: Implement email sending when email service is configured
                List<Map<String, Object>> superAdmins = clerkRoleService.getAllSuperAdmins();
                
                for (Map<String, Object> superAdmin : superAdmins) {
                    String email = (String) superAdmin.get("email");
                    // emailService.sendEmail(email, subject, body);
                    log.info("📧 Would send email to SuperAdmin: {}", email);
                }
                
                log.info("✅ Email notifications would be sent to {} SuperAdmins", superAdmins.size());
            } catch (Exception e) {
                log.error("❌ Failed to send email notifications: {}", e.getMessage());
                logFallback(message);
            }
        } else {
            // Email not configured - just log
            logFallback(message);
            log.info("📋 SuperAdmins should check: {}/superadmin/applications", frontendUrl);
        }
    }
    
    /**
     * Notify user of approval
     */
    public void notifyUserOfApproval(String clerkUserId, String newRole) {
        if (emailEnabled) {
            try {
                // TODO: Implement email sending
                log.info("✅ Would send approval email to user {}", clerkUserId);
            } catch (Exception e) {
                log.error("❌ Failed to send approval email: {}", e.getMessage());
            }
        } else {
            // No email - user will see role change immediately on next page load
            log.info("✅ Role approved for user {} - they'll see it on next login", clerkUserId);
        }
    }
    
    /**
     * Notify user of rejection
     */
    public void notifyUserOfRejection(String clerkUserId, String requestedRole, String reason) {
        if (emailEnabled) {
            try {
                // TODO: Implement email sending
                log.info("✅ Would send rejection email to user {}", clerkUserId);
            } catch (Exception e) {
                log.error("❌ Failed to send rejection email: {}", e.getMessage());
            }
        } else {
            // No email - user can check status page
            log.info("📋 Application rejected for user {} - they can check /profile/applications", 
                clerkUserId);
        }
    }
    
    private void logFallback(String message) {
        log.warn("📧 Email not configured - Application logged only: {}", message);
    }
}
