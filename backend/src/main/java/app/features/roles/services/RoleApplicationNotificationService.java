package app.features.roles.services;

import app.features.notifications.services.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Service for sending role application notifications via email
 */
@Service
public class RoleApplicationNotificationService {

    private static final Logger log = LoggerFactory.getLogger(RoleApplicationNotificationService.class);

    @Value("${app.email.enabled:true}")
    private boolean emailEnabled;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    private final ClerkRoleService clerkRoleService;
    private final EmailService emailService;

    @Autowired
    public RoleApplicationNotificationService(ClerkRoleService clerkRoleService, EmailService emailService) {
        this.clerkRoleService = clerkRoleService;
        this.emailService = emailService;
    }
    
    /**
     * Notify SuperAdmins and Admins of new application
     */
    public void notifySuperAdminsOfApplication(
        String applicantEmail,
        String applicantName,
        String requestedRole,
        String currentRole,
        String reason
    ) {
        if (!emailEnabled) {
            log.info("📋 Email disabled - SuperAdmins should check: {}/superadmin/applications", frontendUrl);
            return;
        }

        try {
            List<Map<String, Object>> superAdmins = clerkRoleService.getAllSuperAdmins();
            List<Map<String, Object>> allAdmins = clerkRoleService.getAllAdmins();

            String subject = String.format("🔔 New %s Role Application - Action Required", requestedRole);
            String htmlContent = buildApplicationNotificationHtml(
                applicantName, applicantEmail, requestedRole, currentRole, reason
            );

            int sentCount = 0;

            // Send to all SuperAdmins
            for (Map<String, Object> superAdmin : superAdmins) {
                String email = (String) superAdmin.get("email");
                if (email != null) {
                    boolean sent = emailService.sendTestEmail(email, subject, htmlContent);
                    if (sent) sentCount++;
                }
            }

            // Send to all Admins
            for (Map<String, Object> admin : allAdmins) {
                String email = (String) admin.get("email");
                String role = (String) admin.get("role");
                // Only send to admins, not superadmins (already sent)
                if (email != null && "ADMIN".equals(role)) {
                    boolean sent = emailService.sendTestEmail(email, subject, htmlContent);
                    if (sent) sentCount++;
                }
            }

            log.info("✅ Sent application notification emails to {} admins/superadmins", sentCount);
        } catch (Exception e) {
            log.error("❌ Failed to send application notification emails: {}", e.getMessage());
        }
    }
    
    /**
     * Notify user of approval
     */
    public void notifyUserOfApproval(String clerkUserId, String newRole, String userEmail, String userName) {
        if (!emailEnabled) {
            log.info("✅ Role approved for user {} - they'll see it on next login", clerkUserId);
            return;
        }

        try {
            String subject = String.format("✅ Your %s Role Application Has Been Approved!", newRole);
            String htmlContent = buildApprovalEmailHtml(userName, newRole);

            boolean sent = emailService.sendTestEmail(userEmail, subject, htmlContent);
            if (sent) {
                log.info("✅ Sent approval email to user {} at {}", clerkUserId, userEmail);
            }
        } catch (Exception e) {
            log.error("❌ Failed to send approval email to user {}: {}", clerkUserId, e.getMessage());
        }
    }
    
    /**
     * Notify user of rejection
     */
    public void notifyUserOfRejection(String clerkUserId, String requestedRole, String userEmail, String userName, String reason) {
        if (!emailEnabled) {
            log.info("📋 Application rejected for user {} - they can check /profile/applications", clerkUserId);
            return;
        }

        try {
            String subject = String.format("❌ Your %s Role Application Has Been Reviewed", requestedRole);
            String htmlContent = buildRejectionEmailHtml(userName, requestedRole, reason);

            boolean sent = emailService.sendTestEmail(userEmail, subject, htmlContent);
            if (sent) {
                log.info("✅ Sent rejection email to user {} at {}", clerkUserId, userEmail);
            }
        } catch (Exception e) {
            log.error("❌ Failed to send rejection email to user {}: {}", clerkUserId, e.getMessage());
        }
    }

    /**
     * Notify user of admin role revocation
     */
    public void notifyUserOfRevocation(String clerkUserId, String userEmail, String userName, String revokedRole, String reason) {
        if (!emailEnabled) {
            log.info("📋 Admin revoked for user {} - they'll see it on next login", clerkUserId);
            return;
        }

        try {
            String subject = String.format("⚠️ Your %s Access Has Been Revoked", revokedRole);
            String htmlContent = buildRevocationEmailHtml(userName, revokedRole, reason);

            boolean sent = emailService.sendTestEmail(userEmail, subject, htmlContent);
            if (sent) {
                log.info("✅ Sent revocation email to user {} at {}", clerkUserId, userEmail);
            }
        } catch (Exception e) {
            log.error("❌ Failed to send revocation email to user {}: {}", clerkUserId, e.getMessage());
        }
    }

    // ==========================================
    // EMAIL TEMPLATE BUILDERS
    // ==========================================

    private String buildApplicationNotificationHtml(
        String applicantName,
        String applicantEmail,
        String requestedRole,
        String currentRole,
        String reason
    ) {
        return String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <style>
                    body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Arial, sans-serif; margin: 0; padding: 0; background-color: #f3f4f6; }
                    .container { max-width: 600px; margin: 0 auto; background-color: #ffffff; }
                    .header { background: linear-gradient(135deg, #0891b2 0%%, #06b6d4 100%%); padding: 30px 20px; text-align: center; }
                    .header h1 { color: #ffffff; margin: 0; font-size: 24px; }
                    .content { padding: 30px 20px; }
                    .info-box { background-color: #f0fdfa; border-left: 4px solid #14b8a6; padding: 16px; margin: 20px 0; border-radius: 4px; }
                    .info-label { font-size: 12px; font-weight: 600; color: #0f766e; text-transform: uppercase; margin-bottom: 4px; }
                    .info-value { font-size: 14px; color: #134e4a; margin-bottom: 12px; }
                    .reason-box { background-color: #fef3c7; border-left: 4px solid #f59e0b; padding: 16px; margin: 20px 0; border-radius: 4px; }
                    .cta-button { display: inline-block; background-color: #0891b2; color: #ffffff; padding: 12px 24px; border-radius: 6px; text-decoration: none; font-weight: 600; margin-top: 20px; }
                    .footer { background-color: #f9fafb; padding: 20px; text-align: center; font-size: 12px; color: #6b7280; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>🔔 New Role Application</h1>
                    </div>
                    <div class="content">
                        <p>A user has submitted a new role application that requires your review.</p>

                        <div class="info-box">
                            <div class="info-label">Applicant</div>
                            <div class="info-value">%s (%s)</div>

                            <div class="info-label">Current Role</div>
                            <div class="info-value">%s</div>

                            <div class="info-label">Requested Role</div>
                            <div class="info-value">%s</div>
                        </div>

                        <div class="reason-box">
                            <div class="info-label">Application Reason</div>
                            <div class="info-value">%s</div>
                        </div>

                        <a href="https://tariffease.org/superadmin/applications" class="cta-button">Review Application →</a>
                    </div>
                    <div class="footer">
                        <p><strong>TariffEase</strong> - Admin Management System</p>
                        <p>This is an automated notification. Please do not reply to this email.</p>
                    </div>
                </div>
            </body>
            </html>
            """,
            applicantName, applicantEmail, currentRole, requestedRole, reason
        );
    }

    private String buildApprovalEmailHtml(String userName, String newRole) {
        return String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <style>
                    body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Arial, sans-serif; margin: 0; padding: 0; background-color: #f3f4f6; }
                    .container { max-width: 600px; margin: 0 auto; background-color: #ffffff; }
                    .header { background: linear-gradient(135deg, #10b981 0%%, #059669 100%%); padding: 30px 20px; text-align: center; }
                    .header h1 { color: #ffffff; margin: 0; font-size: 24px; }
                    .content { padding: 30px 20px; }
                    .success-icon { text-align: center; font-size: 48px; margin: 20px 0; }
                    .info-box { background-color: #d1fae5; border-left: 4px solid #10b981; padding: 16px; margin: 20px 0; border-radius: 4px; }
                    .cta-button { display: inline-block; background-color: #10b981; color: #ffffff; padding: 12px 24px; border-radius: 6px; text-decoration: none; font-weight: 600; margin-top: 20px; }
                    .footer { background-color: #f9fafb; padding: 20px; text-align: center; font-size: 12px; color: #6b7280; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>✅ Application Approved!</h1>
                    </div>
                    <div class="content">
                        <div class="success-icon">🎉</div>
                        <p>Hello %s,</p>
                        <p>Great news! Your application for <strong>%s</strong> role has been approved.</p>

                        <div class="info-box">
                            <p style="margin: 0;">Your new role is now active. You can access the additional features and permissions associated with this role immediately.</p>
                        </div>

                        <a href="https://tariffease.org" class="cta-button">Go to Dashboard →</a>
                    </div>
                    <div class="footer">
                        <p><strong>TariffEase</strong> - Admin Management System</p>
                        <p>This is an automated notification. Please do not reply to this email.</p>
                    </div>
                </div>
            </body>
            </html>
            """,
            userName, newRole
        );
    }

    private String buildRejectionEmailHtml(String userName, String requestedRole, String reason) {
        return String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <style>
                    body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Arial, sans-serif; margin: 0; padding: 0; background-color: #f3f4f6; }
                    .container { max-width: 600px; margin: 0 auto; background-color: #ffffff; }
                    .header { background: linear-gradient(135deg, #ef4444 0%%, #dc2626 100%%); padding: 30px 20px; text-align: center; }
                    .header h1 { color: #ffffff; margin: 0; font-size: 24px; }
                    .content { padding: 30px 20px; }
                    .info-box { background-color: #fee2e2; border-left: 4px solid #ef4444; padding: 16px; margin: 20px 0; border-radius: 4px; }
                    .reason-box { background-color: #fef3c7; border-left: 4px solid #f59e0b; padding: 16px; margin: 20px 0; border-radius: 4px; }
                    .info-label { font-size: 12px; font-weight: 600; color: #991b1b; text-transform: uppercase; margin-bottom: 4px; }
                    .cta-button { display: inline-block; background-color: #0891b2; color: #ffffff; padding: 12px 24px; border-radius: 6px; text-decoration: none; font-weight: 600; margin-top: 20px; }
                    .footer { background-color: #f9fafb; padding: 20px; text-align: center; font-size: 12px; color: #6b7280; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>❌ Application Status Update</h1>
                    </div>
                    <div class="content">
                        <p>Hello %s,</p>
                        <p>We have reviewed your application for the <strong>%s</strong> role.</p>

                        <div class="info-box">
                            <div class="info-label">Decision</div>
                            <p style="margin: 8px 0 0 0; font-weight: 600; color: #991b1b;">Your application has not been approved at this time.</p>
                        </div>

                        <div class="reason-box">
                            <div class="info-label">Review Comments</div>
                            <p style="margin: 8px 0 0 0; color: #92400e;">%s</p>
                        </div>

                        <p>If you have questions about this decision, please contact your administrator.</p>

                        <a href="https://tariffease.org" class="cta-button">Back to Dashboard →</a>
                    </div>
                    <div class="footer">
                        <p><strong>TariffEase</strong> - Admin Management System</p>
                        <p>This is an automated notification. Please do not reply to this email.</p>
                    </div>
                </div>
            </body>
            </html>
            """,
            userName, requestedRole, reason != null ? reason : "No specific reason provided."
        );
    }

    private String buildRevocationEmailHtml(String userName, String revokedRole, String reason) {
        return String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <style>
                    body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Arial, sans-serif; margin: 0; padding: 0; background-color: #f3f4f6; }
                    .container { max-width: 600px; margin: 0 auto; background-color: #ffffff; }
                    .header { background: linear-gradient(135deg, #f59e0b 0%%, #d97706 100%%); padding: 30px 20px; text-align: center; }
                    .header h1 { color: #ffffff; margin: 0; font-size: 24px; }
                    .content { padding: 30px 20px; }
                    .warning-icon { text-align: center; font-size: 48px; margin: 20px 0; }
                    .info-box { background-color: #fef3c7; border-left: 4px solid #f59e0b; padding: 16px; margin: 20px 0; border-radius: 4px; }
                    .reason-box { background-color: #fee2e2; border-left: 4px solid #ef4444; padding: 16px; margin: 20px 0; border-radius: 4px; }
                    .info-label { font-size: 12px; font-weight: 600; color: #92400e; text-transform: uppercase; margin-bottom: 4px; }
                    .cta-button { display: inline-block; background-color: #0891b2; color: #ffffff; padding: 12px 24px; border-radius: 6px; text-decoration: none; font-weight: 600; margin-top: 20px; }
                    .footer { background-color: #f9fafb; padding: 20px; text-align: center; font-size: 12px; color: #6b7280; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>⚠️ Role Access Changed</h1>
                    </div>
                    <div class="content">
                        <div class="warning-icon">🔐</div>
                        <p>Hello %s,</p>
                        <p>This email is to inform you that your <strong>%s</strong> access has been revoked.</p>

                        <div class="info-box">
                            <div class="info-label">Access Change</div>
                            <p style="margin: 8px 0 0 0; font-weight: 600; color: #92400e;">Your account has been changed to USER role.</p>
                        </div>

                        <div class="reason-box">
                            <div class="info-label">Reason</div>
                            <p style="margin: 8px 0 0 0; color: #991b1b;">%s</p>
                        </div>

                        <p>You will still have access to your regular user account. If you have questions about this change, please contact a system administrator.</p>

                        <a href="https://tariffease.org" class="cta-button">Go to Dashboard →</a>
                    </div>
                    <div class="footer">
                        <p><strong>TariffEase</strong> - Admin Management System</p>
                        <p>This is an automated notification. Please do not reply to this email.</p>
                    </div>
                </div>
            </body>
            </html>
            """,
            userName, revokedRole, reason
        );
    }
}
