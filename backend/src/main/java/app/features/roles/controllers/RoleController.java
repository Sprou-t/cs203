package app.features.roles.controllers;

import app.features.roles.dto.RejectRequest;
import app.features.roles.dto.RoleApplicationRequest;
import app.features.roles.services.ClerkRoleService;
import app.features.roles.services.RoleApplicationNotificationService;
import app.utilities.AuthUtils;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * REST Controller for role application management
 */
@RestController
@RequestMapping("/api/roles")
public class RoleController {
    
    private static final Logger log = LoggerFactory.getLogger(RoleController.class);
    
    private final ClerkRoleService clerkRoleService;
    private final RoleApplicationNotificationService notificationService;
    
    @Autowired
    public RoleController(
        ClerkRoleService clerkRoleService,
        RoleApplicationNotificationService notificationService
    ) {
        this.clerkRoleService = clerkRoleService;
        this.notificationService = notificationService;
    }
    
    // ==================== Application Submission ====================
    
    /**
     * Apply for ADMIN role (USER only)
     * POST /api/roles/apply/admin
     */
    @PostMapping("/apply/admin")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> applyForAdmin(
        @AuthenticationPrincipal Jwt jwt,
        @Valid @RequestBody RoleApplicationRequest request
    ) {
        try {
            String clerkUserId = AuthUtils.getClerkUserId(jwt);
            String currentRole = AuthUtils.getCurrentUserRole(jwt);
            
            // Only USER can apply for ADMIN
            if (!"USER".equals(currentRole)) {
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "Only users with USER role can apply for ADMIN"
                ));
            }
            
            // Submit application
            clerkRoleService.submitRoleApplication(clerkUserId, "ADMIN", request.getReason());
            
            // Notify SuperAdmins
            String email = jwt.getClaimAsString("email");
            String name = jwt.getClaimAsString("name");
            notificationService.notifySuperAdminsOfApplication(
                email, name, "ADMIN", currentRole, request.getReason()
            );
            
            log.info("✅ ADMIN application submitted by user: {}", clerkUserId);
            
            return ResponseEntity.ok(Map.of(
                "message", "ADMIN application submitted successfully",
                "status", "PENDING"
            ));
            
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("❌ Failed to submit ADMIN application", e);
            return ResponseEntity.internalServerError().body(Map.of(
                "error", "Failed to submit application"
            ));
        }
    }
    
    /**
     * Apply for SUPERADMIN role (USER or ADMIN)
     * POST /api/roles/apply/superadmin
     */
    @PostMapping("/apply/superadmin")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> applyForSuperAdmin(
        @AuthenticationPrincipal Jwt jwt,
        @Valid @RequestBody RoleApplicationRequest request
    ) {
        try {
            String clerkUserId = AuthUtils.getClerkUserId(jwt);
            String currentRole = AuthUtils.getCurrentUserRole(jwt);
            
            // Only USER or ADMIN can apply for SUPERADMIN
            if ("SUPERADMIN".equals(currentRole)) {
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "You already have SUPERADMIN role"
                ));
            }
            
            // Submit application
            clerkRoleService.submitRoleApplication(clerkUserId, "SUPERADMIN", request.getReason());
            
            // Notify SuperAdmins
            String email = jwt.getClaimAsString("email");
            String name = jwt.getClaimAsString("name");
            notificationService.notifySuperAdminsOfApplication(
                email, name, "SUPERADMIN", currentRole, request.getReason()
            );
            
            log.info("✅ SUPERADMIN application submitted by user: {}", clerkUserId);
            
            return ResponseEntity.ok(Map.of(
                "message", "SUPERADMIN application submitted successfully",
                "status", "PENDING"
            ));
            
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("❌ Failed to submit SUPERADMIN application", e);
            return ResponseEntity.internalServerError().body(Map.of(
                "error", "Failed to submit application"
            ));
        }
    }
    
    // ==================== User's Own Applications ====================
    
    /**
     * Get current user's pending application
     * GET /api/roles/applications/me
     */
    @GetMapping("/applications/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getMyApplication(@AuthenticationPrincipal Jwt jwt) {
        try {
            String clerkUserId = AuthUtils.getClerkUserId(jwt);
            Map<String, Object> application = clerkRoleService.getPendingApplication(clerkUserId);
            
            if (application == null) {
                return ResponseEntity.ok(Map.of("application", (Object) null));
            }
            
            return ResponseEntity.ok(Map.of("application", application));
            
        } catch (Exception e) {
            log.error("❌ Failed to get user application", e);
            return ResponseEntity.internalServerError().body(Map.of(
                "error", "Failed to retrieve application"
            ));
        }
    }
    
    // ==================== SuperAdmin Management ====================
    
    /**
     * Get all pending applications (SuperAdmin only)
     * GET /api/roles/applications/pending
     */
    @GetMapping("/applications/pending")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<?> getAllPendingApplications(@AuthenticationPrincipal Jwt jwt) {
        try {
            List<Map<String, Object>> allApplications = clerkRoleService.getAllPendingApplications();
            
            // Categorize applications by requested role and current role
            Map<String, List<Map<String, Object>>> categorized = new HashMap<>();
            categorized.put("adminApplications", new ArrayList<>());
            categorized.put("superadminApplications", new ArrayList<>());
            
            for (Map<String, Object> app : allApplications) {
                String requestedRole = (String) app.get("requestedRole");
                
                if ("ADMIN".equals(requestedRole)) {
                    categorized.get("adminApplications").add(app);
                } else if ("SUPERADMIN".equals(requestedRole)) {
                    categorized.get("superadminApplications").add(app);
                }
            }
            
            // Sort by submission date (most recent first)
            categorized.forEach((key, list) -> {
                list.sort((a, b) -> {
                    String dateA = (String) a.get("submittedAt");
                    String dateB = (String) b.get("submittedAt");
                    return dateB.compareTo(dateA); // Descending
                });
            });
            
            log.info("✅ Retrieved {} pending applications for SuperAdmin: {}", 
                allApplications.size(), AuthUtils.getClerkUserId(jwt));
            
            return ResponseEntity.ok(Map.of(
                "applications", categorized,
                "total", allApplications.size()
            ));
            
        } catch (Exception e) {
            log.error("❌ Failed to get pending applications", e);
            return ResponseEntity.internalServerError().body(Map.of(
                "error", "Failed to retrieve applications"
            ));
        }
    }
    
    /**
     * Approve application (SuperAdmin only)
     * POST /api/roles/applications/{clerkUserId}/approve
     */
    @PostMapping("/applications/{clerkUserId}/approve")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<?> approveApplication(
        @PathVariable String clerkUserId,
        @AuthenticationPrincipal Jwt jwt
    ) {
        try {
            String approvedBy = AuthUtils.getClerkUserId(jwt);
            
            // Get application before approving
            Map<String, Object> application = clerkRoleService.getPendingApplication(clerkUserId);
            if (application == null) {
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "No pending application found for this user"
                ));
            }
            
            String requestedRole = (String) application.get("requestedRole");
            
            // Approve application
            clerkRoleService.approveApplication(clerkUserId, approvedBy);
            
            // Notify user
            notificationService.notifyUserOfApproval(clerkUserId, requestedRole);
            
            log.info("✅ Application approved: {} → {} by {}", 
                clerkUserId, requestedRole, approvedBy);
            
            return ResponseEntity.ok(Map.of(
                "message", "Application approved successfully",
                "newRole", requestedRole
            ));
            
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("❌ Failed to approve application", e);
            return ResponseEntity.internalServerError().body(Map.of(
                "error", "Failed to approve application"
            ));
        }
    }
    
    /**
     * Reject application (SuperAdmin only)
     * POST /api/roles/applications/{clerkUserId}/reject
     */
    @PostMapping("/applications/{clerkUserId}/reject")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<?> rejectApplication(
        @PathVariable String clerkUserId,
        @Valid @RequestBody RejectRequest request,
        @AuthenticationPrincipal Jwt jwt
    ) {
        try {
            String rejectedBy = AuthUtils.getClerkUserId(jwt);
            
            // Get application before rejecting
            Map<String, Object> application = clerkRoleService.getPendingApplication(clerkUserId);
            if (application == null) {
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "No pending application found for this user"
                ));
            }
            
            String requestedRole = (String) application.get("requestedRole");
            
            // Reject application
            clerkRoleService.rejectApplication(clerkUserId, request.getReason(), rejectedBy);
            
            // Notify user
            notificationService.notifyUserOfRejection(clerkUserId, requestedRole, request.getReason());
            
            log.info("✅ Application rejected: {} for {} by {}", 
                clerkUserId, requestedRole, rejectedBy);
            
            return ResponseEntity.ok(Map.of(
                "message", "Application rejected successfully"
            ));
            
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("❌ Failed to reject application", e);
            return ResponseEntity.internalServerError().body(Map.of(
                "error", "Failed to reject application"
            ));
        }
    }
    
    // ==================== User Info ====================
    
    /**
     * Get current user's role info
     * GET /api/roles/me
     */
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getMyRole(@AuthenticationPrincipal Jwt jwt) {
        try {
            String clerkUserId = AuthUtils.getClerkUserId(jwt);
            String currentRole = AuthUtils.getCurrentUserRole(jwt);
            
            // Check for pending application
            Map<String, Object> pendingApplication = clerkRoleService.getPendingApplication(clerkUserId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("clerkUserId", clerkUserId);
            response.put("role", currentRole);
            response.put("hasPendingApplication", pendingApplication != null);
            
            if (pendingApplication != null) {
                response.put("pendingApplication", pendingApplication);
            }
            
            // Add permissions info
            response.put("permissions", Map.of(
                "canApplyForAdmin", "USER".equals(currentRole),
                "canApplyForSuperAdmin", !"SUPERADMIN".equals(currentRole),
                "canManageTariffs", AuthUtils.isAdmin(jwt),
                "canApproveApplications", AuthUtils.isSuperAdmin(jwt)
            ));
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("❌ Failed to get user role", e);
            return ResponseEntity.internalServerError().body(Map.of(
                "error", "Failed to retrieve role information"
            ));
        }
    }
}
