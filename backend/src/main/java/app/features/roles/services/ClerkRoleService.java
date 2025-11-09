package app.features.roles.services;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.Instant;
import java.util.*;

/**
 * Service for managing user roles via Clerk API
 * Handles role storage, application workflow, and metadata management
 */
@Service
public class ClerkRoleService {
    
    private static final Logger log = LoggerFactory.getLogger(ClerkRoleService.class);
    
    private final OkHttpClient httpClient;
    private final String clerkApiBaseUrl;
    private final Gson gson;
    
    @Autowired
    public ClerkRoleService(OkHttpClient clerkHttpClient, String clerkApiBaseUrl) {
        this.httpClient = clerkHttpClient;
        this.clerkApiBaseUrl = clerkApiBaseUrl;
        this.gson = new Gson();
    }
    
    // ==========================================
    // ROLE MANAGEMENT
    // ==========================================
    
    /**
     * Set user role in Clerk publicMetadata
     */
    public void setUserRole(String clerkUserId, String newRole, String changedByEmail) {
        try {
            // Get current user data
            JsonObject userData = getUserData(clerkUserId);
            JsonObject publicMetadata = userData.has("public_metadata") 
                ? userData.getAsJsonObject("public_metadata") 
                : new JsonObject();
            JsonObject privateMetadata = userData.has("private_metadata")
                ? userData.getAsJsonObject("private_metadata")
                : new JsonObject();
            
            String previousRole = publicMetadata.has("role") 
                ? publicMetadata.get("role").getAsString() 
                : "USER";
            
            // Update publicMetadata with new role
            publicMetadata.addProperty("role", newRole);
            
            // Add to role history in privateMetadata
            JsonArray roleHistory = privateMetadata.has("roleHistory")
                ? privateMetadata.getAsJsonArray("roleHistory")
                : new JsonArray();
            
            JsonObject historyEntry = new JsonObject();
            historyEntry.addProperty("previousRole", previousRole);
            historyEntry.addProperty("newRole", newRole);
            historyEntry.addProperty("changedAt", Instant.now().toString());
            historyEntry.addProperty("changedBy", changedByEmail);
            roleHistory.add(historyEntry);
            
            privateMetadata.add("roleHistory", roleHistory);
            
            // Update user
            JsonObject updatePayload = new JsonObject();
            updatePayload.add("public_metadata", publicMetadata);
            updatePayload.add("private_metadata", privateMetadata);
            
            updateUser(clerkUserId, updatePayload);
            
            log.info("Updated role for user {} from {} to {} by {}", 
                clerkUserId, previousRole, newRole, changedByEmail);
                
        } catch (Exception e) {
            log.error("Failed to set role for user {}: {}", clerkUserId, e.getMessage());
            throw new RuntimeException("Failed to update user role", e);
        }
    }
    
    /**
     * Get current user role from Clerk
     */
    public String getUserRole(String clerkUserId) {
        try {
            JsonObject userData = getUserData(clerkUserId);
            JsonObject publicMetadata = userData.has("public_metadata")
                ? userData.getAsJsonObject("public_metadata")
                : new JsonObject();
            
            return publicMetadata.has("role") 
                ? publicMetadata.get("role").getAsString() 
                : "USER";
                
        } catch (Exception e) {
            log.error("Failed to get role for user {}: {}", clerkUserId, e.getMessage());
            return "USER"; // Default fallback
        }
    }
    
    // ==========================================
    // APPLICATION MANAGEMENT
    // ==========================================
    
    /**
     * Submit role application (stores in Clerk privateMetadata)
     */
    public void submitRoleApplication(String clerkUserId, String requestedRole, String applicantName, String reason) {
        try {
            JsonObject userData = getUserData(clerkUserId);
            JsonObject publicMetadata = userData.has("public_metadata")
                ? userData.getAsJsonObject("public_metadata")
                : new JsonObject();
            JsonObject privateMetadata = userData.has("private_metadata")
                ? userData.getAsJsonObject("private_metadata")
                : new JsonObject();
            
            String currentRole = publicMetadata.has("role")
                ? publicMetadata.get("role").getAsString()
                : "USER";
            
            // Validation
            if ("SUPERADMIN".equals(currentRole)) {
                throw new IllegalStateException("You already have SUPERADMIN role");
            }
            
            if ("ADMIN".equals(currentRole) && "ADMIN".equals(requestedRole)) {
                throw new IllegalStateException("You already have ADMIN role");
            }
            
            // Check for existing pending application
            if (privateMetadata.has("roleApplication")) {
                JsonObject existingApp = privateMetadata.getAsJsonObject("roleApplication");
                if ("PENDING".equals(existingApp.get("status").getAsString())) {
                    throw new IllegalStateException(
                        "You already have a pending application for " + 
                        existingApp.get("requestedRole").getAsString());
                }
            }
            
            // Create application
            JsonObject application = new JsonObject();
            application.addProperty("requestedRole", requestedRole);
            application.addProperty("currentRole", currentRole);
            application.addProperty("reason", reason);
            application.addProperty("status", "PENDING");
            application.addProperty("submittedAt", Instant.now().toString());
            
            // Get email from user data
            String email = userData.has("email_addresses") && 
                          userData.getAsJsonArray("email_addresses").size() > 0
                ? userData.getAsJsonArray("email_addresses").get(0)
                    .getAsJsonObject().get("email_address").getAsString()
                : "unknown@clerk.dev";
            application.addProperty("applicantEmail", email);
            
            // Use the name provided in the application form
            application.addProperty("applicantName", applicantName);
            
            privateMetadata.add("roleApplication", application);
            
            // Update user
            JsonObject updatePayload = new JsonObject();
            updatePayload.add("private_metadata", privateMetadata);
            updateUser(clerkUserId, updatePayload);
            
            log.info("User {} ({}) submitted {} application", 
                clerkUserId, email, requestedRole);
                
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to submit application for user {}: {}", clerkUserId, e.getMessage());
            throw new RuntimeException("Failed to submit application", e);
        }
    }
    
    /**
     * Get pending application for user
     */
    public Map<String, Object> getPendingApplication(String clerkUserId) {
        try {
            JsonObject userData = getUserData(clerkUserId);
            JsonObject privateMetadata = userData.has("private_metadata")
                ? userData.getAsJsonObject("private_metadata")
                : new JsonObject();
            
            if (privateMetadata.has("roleApplication")) {
                JsonObject application = privateMetadata.getAsJsonObject("roleApplication");
                if ("PENDING".equals(application.get("status").getAsString())) {
                    return gson.fromJson(application, new TypeToken<Map<String, Object>>(){}.getType());
                }
            }
        } catch (Exception e) {
            log.error("Failed to get pending application for user {}: {}", 
                clerkUserId, e.getMessage());
        }
        return null;
    }
    
    /**
     * Get all pending applications (for SuperAdmin dashboard)
     */
    public List<Map<String, Object>> getAllPendingApplications() {
        List<Map<String, Object>> pendingApplications = new ArrayList<>();
        
        try {
            // Get all users with pagination
            int offset = 0;
            int limit = 100;
            boolean hasMore = true;
            
            while (hasMore) {
                JsonArray users = listUsers(limit, offset);
                
                for (JsonElement userElement : users) {
                    JsonObject user = userElement.getAsJsonObject();
                    JsonObject privateMetadata = user.has("private_metadata")
                        ? user.getAsJsonObject("private_metadata")
                        : new JsonObject();
                    
                    if (privateMetadata.has("roleApplication")) {
                        JsonObject application = privateMetadata.getAsJsonObject("roleApplication");
                        
                        if ("PENDING".equals(application.get("status").getAsString())) {
                            Map<String, Object> enrichedApp = gson.fromJson(
                                application, new TypeToken<Map<String, Object>>(){}.getType());
                            
                            // Add user info
                            enrichedApp.put("clerkUserId", user.get("id").getAsString());
                            
                            // Get email
                            if (user.has("email_addresses") && 
                                user.getAsJsonArray("email_addresses").size() > 0) {
                                String email = user.getAsJsonArray("email_addresses").get(0)
                                    .getAsJsonObject().get("email_address").getAsString();
                                enrichedApp.put("applicantEmail", email);
                            }
                            
                            // Use name from application if available, otherwise fallback to Clerk profile
                            if (!enrichedApp.containsKey("applicantName") || enrichedApp.get("applicantName") == null) {
                                String firstName = user.has("first_name") && !user.get("first_name").isJsonNull()
                                    ? user.get("first_name").getAsString() : "";
                                String lastName = user.has("last_name") && !user.get("last_name").isJsonNull()
                                    ? user.get("last_name").getAsString() : "";
                                String fullName = (firstName + " " + lastName).trim();
                                enrichedApp.put("applicantName", 
                                    fullName.isEmpty() ? enrichedApp.get("applicantEmail") : fullName);
                            }
                            
                            // Get profile image
                            if (user.has("image_url") && !user.get("image_url").isJsonNull()) {
                                enrichedApp.put("profileImageUrl", user.get("image_url").getAsString());
                            }
                            
                            pendingApplications.add(enrichedApp);
                        }
                    }
                }
                
                hasMore = users.size() == limit;
                offset += limit;
            }
            
            // Sort by submission date (newest first)
            pendingApplications.sort((a, b) -> {
                String dateA = (String) a.get("submittedAt");
                String dateB = (String) b.get("submittedAt");
                return dateB.compareTo(dateA);
            });
            
        } catch (Exception e) {
            log.error("Failed to get pending applications: {}", e.getMessage());
        }
        
        return pendingApplications;
    }
    
    /**
     * Approve application and update role (simplified - no review comments)
     */
    public void approveApplication(String clerkUserId, String reviewerClerkId) {
        approveApplication(clerkUserId, reviewerClerkId, null);
    }
    
    /**
     * Approve application and update role
     */
    public void approveApplication(String clerkUserId, String reviewerClerkId, String reviewComments) {
        try {
            JsonObject userData = getUserData(clerkUserId);
            JsonObject reviewerData = getUserData(reviewerClerkId);
            
            JsonObject privateMetadata = userData.has("private_metadata")
                ? userData.getAsJsonObject("private_metadata")
                : new JsonObject();
            
            if (!privateMetadata.has("roleApplication")) {
                throw new IllegalStateException("No pending application found");
            }
            
            JsonObject application = privateMetadata.getAsJsonObject("roleApplication");
            
            if (!"PENDING".equals(application.get("status").getAsString())) {
                throw new IllegalStateException("No pending application found");
            }
            
            String requestedRole = application.get("requestedRole").getAsString();
            
            // Get reviewer email
            String reviewerEmail = reviewerData.has("email_addresses") &&
                                  reviewerData.getAsJsonArray("email_addresses").size() > 0
                ? reviewerData.getAsJsonArray("email_addresses").get(0)
                    .getAsJsonObject().get("email_address").getAsString()
                : "superadmin@clerk.dev";
            
            // Archive application before clearing
            archiveApplication(clerkUserId, privateMetadata, application, "APPROVED", 
                reviewerEmail, reviewComments);
            
            // Update role
            setUserRole(clerkUserId, requestedRole, reviewerEmail);
            
            // Clear pending application
            clearPendingApplication(clerkUserId);
            
            log.info("SuperAdmin {} approved {} application for user {}", 
                reviewerClerkId, requestedRole, clerkUserId);
                
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to approve application: {}", e.getMessage());
            throw new RuntimeException("Failed to approve application", e);
        }
    }
    
    /**
     * Reject application
     */
    public void rejectApplication(String clerkUserId, String reviewerClerkId, String reviewComments) {
        try {
            JsonObject userData = getUserData(clerkUserId);
            JsonObject reviewerData = getUserData(reviewerClerkId);
            
            JsonObject privateMetadata = userData.has("private_metadata")
                ? userData.getAsJsonObject("private_metadata")
                : new JsonObject();
            
            if (!privateMetadata.has("roleApplication")) {
                throw new IllegalStateException("No pending application found");
            }
            
            JsonObject application = privateMetadata.getAsJsonObject("roleApplication");
            
            if (!"PENDING".equals(application.get("status").getAsString())) {
                throw new IllegalStateException("No pending application found");
            }
            
            // Get reviewer email
            String reviewerEmail = reviewerData.has("email_addresses") &&
                                  reviewerData.getAsJsonArray("email_addresses").size() > 0
                ? reviewerData.getAsJsonArray("email_addresses").get(0)
                    .getAsJsonObject().get("email_address").getAsString()
                : "superadmin@clerk.dev";
            
            // Archive before clearing
            archiveApplication(clerkUserId, privateMetadata, application, "REJECTED",
                reviewerEmail, reviewComments);
            
            // Clear pending application
            clearPendingApplication(clerkUserId);
            
            log.info("SuperAdmin {} rejected application for user {}", 
                reviewerClerkId, clerkUserId);
                
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to reject application: {}", e.getMessage());
            throw new RuntimeException("Failed to reject application", e);
        }
    }
    
    /**
     * Clear pending application from privateMetadata
     */
    private void clearPendingApplication(String clerkUserId) {
        try {
            JsonObject userData = getUserData(clerkUserId);
            JsonObject privateMetadata = userData.has("private_metadata")
                ? userData.getAsJsonObject("private_metadata")
                : new JsonObject();
            
            privateMetadata.remove("roleApplication");
            
            JsonObject updatePayload = new JsonObject();
            updatePayload.add("private_metadata", privateMetadata);
            updateUser(clerkUserId, updatePayload);
            
        } catch (Exception e) {
            log.error("Failed to clear application for user {}: {}", clerkUserId, e.getMessage());
        }
    }
    
    /**
     * Archive application to history
     */
    private void archiveApplication(
        String clerkUserId,
        JsonObject privateMetadata,
        JsonObject application,
        String finalStatus,
        String reviewerEmail,
        String reviewComments
    ) {
        try {
            // Add to history
            JsonArray history = privateMetadata.has("applicationHistory")
                ? privateMetadata.getAsJsonArray("applicationHistory")
                : new JsonArray();
            
            JsonObject archivedApp = application.deepCopy();
            archivedApp.addProperty("status", finalStatus);
            archivedApp.addProperty("processedAt", Instant.now().toString());
            archivedApp.addProperty("reviewedBy", reviewerEmail);
            archivedApp.addProperty("reviewComments", reviewComments);
            
            history.add(archivedApp);
            privateMetadata.add("applicationHistory", history);
            
            JsonObject updatePayload = new JsonObject();
            updatePayload.add("private_metadata", privateMetadata);
            updateUser(clerkUserId, updatePayload);
            
        } catch (Exception e) {
            log.error("Failed to archive application: {}", e.getMessage());
        }
    }
    
    // ==========================================
    // SUPERADMIN MANAGEMENT
    // ==========================================
    
    /**
     * Get all SuperAdmins (for notifications)
     */
    public List<Map<String, Object>> getAllSuperAdmins() {
        List<Map<String, Object>> superAdmins = new ArrayList<>();
        
        try {
            int offset = 0;
            int limit = 100;
            boolean hasMore = true;
            
            while (hasMore) {
                JsonArray users = listUsers(limit, offset);
                
                for (JsonElement userElement : users) {
                    JsonObject user = userElement.getAsJsonObject();
                    JsonObject publicMetadata = user.has("public_metadata")
                        ? user.getAsJsonObject("public_metadata")
                        : new JsonObject();
                    
                    if (publicMetadata.has("role") && 
                        "SUPERADMIN".equals(publicMetadata.get("role").getAsString())) {
                        
                        Map<String, Object> superAdmin = new HashMap<>();
                        superAdmin.put("id", user.get("id").getAsString());
                        
                        if (user.has("email_addresses") && 
                            user.getAsJsonArray("email_addresses").size() > 0) {
                            String email = user.getAsJsonArray("email_addresses").get(0)
                                .getAsJsonObject().get("email_address").getAsString();
                            superAdmin.put("email", email);
                        }
                        
                        superAdmins.add(superAdmin);
                    }
                }
                
                hasMore = users.size() == limit;
                offset += limit;
            }
        } catch (Exception e) {
            log.error("Failed to get SuperAdmins: {}", e.getMessage());
        }
        
        return superAdmins;
    }
    
    // ==========================================
    // HTTP METHODS
    // ==========================================
    
    /**
     * Get user data from Clerk API
     */
    private JsonObject getUserData(String clerkUserId) throws IOException {
        Request request = new Request.Builder()
                .url(clerkApiBaseUrl + "/users/" + clerkUserId)
                .get()
                .build();
        
        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Failed to get user: " + response.code());
            }
            
            String responseBody = response.body().string();
            return gson.fromJson(responseBody, JsonObject.class);
        }
    }
    
    /**
     * Update user data in Clerk
     */
    private void updateUser(String clerkUserId, JsonObject payload) throws IOException {
        RequestBody body = RequestBody.create(
            gson.toJson(payload),
            MediaType.get("application/json; charset=utf-8")
        );
        
        Request request = new Request.Builder()
                .url(clerkApiBaseUrl + "/users/" + clerkUserId)
                .patch(body)
                .build();
        
        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Failed to update user: " + response.code());
            }
        }
    }
    
    /**
     * List users with pagination
     */
    private JsonArray listUsers(int limit, int offset) throws IOException {
        HttpUrl url = HttpUrl.parse(clerkApiBaseUrl + "/users").newBuilder()
                .addQueryParameter("limit", String.valueOf(limit))
                .addQueryParameter("offset", String.valueOf(offset))
                .build();
        
        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();
        
        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Failed to list users: " + response.code());
            }
            
            String responseBody = response.body().string();
            return gson.fromJson(responseBody, JsonArray.class);
        }
    }
    
    // ==========================================
    // ADMIN MANAGEMENT
    // ==========================================
    
    /**
     * Get all users with ADMIN or SUPERADMIN role
     */
    public List<Map<String, Object>> getAllAdmins() {
        List<Map<String, Object>> admins = new ArrayList<>();
        
        try {
            int offset = 0;
            int limit = 100;
            boolean hasMore = true;
            
            while (hasMore) {
                JsonArray users = listUsers(limit, offset);
                
                for (JsonElement userElement : users) {
                    JsonObject user = userElement.getAsJsonObject();
                    JsonObject publicMetadata = user.has("public_metadata")
                        ? user.getAsJsonObject("public_metadata")
                        : new JsonObject();
                    
                    String role = publicMetadata.has("role") 
                        ? publicMetadata.get("role").getAsString() 
                        : "USER";
                    
                    // Only include ADMIN or SUPERADMIN
                    if ("ADMIN".equals(role) || "SUPERADMIN".equals(role)) {
                        Map<String, Object> adminInfo = new HashMap<>();
                        
                        adminInfo.put("clerkUserId", user.get("id").getAsString());
                        adminInfo.put("role", role);
                        
                        // Get email
                        if (user.has("email_addresses") && 
                            user.getAsJsonArray("email_addresses").size() > 0) {
                            String email = user.getAsJsonArray("email_addresses").get(0)
                                .getAsJsonObject().get("email_address").getAsString();
                            adminInfo.put("email", email);
                        }
                        
                        // Get name
                        String firstName = user.has("first_name") && !user.get("first_name").isJsonNull()
                            ? user.get("first_name").getAsString() : "";
                        String lastName = user.has("last_name") && !user.get("last_name").isJsonNull()
                            ? user.get("last_name").getAsString() : "";
                        String fullName = (firstName + " " + lastName).trim();
                        adminInfo.put("name", fullName.isEmpty() ? adminInfo.get("email") : fullName);
                        
                        // Get profile image
                        if (user.has("image_url") && !user.get("image_url").isJsonNull()) {
                            adminInfo.put("profileImageUrl", user.get("image_url").getAsString());
                        }
                        
                        // Get role granted date from private metadata
                        if (user.has("private_metadata")) {
                            JsonObject privateMetadata = user.getAsJsonObject("private_metadata");
                            if (privateMetadata.has("roleHistory") && 
                                privateMetadata.getAsJsonArray("roleHistory").size() > 0) {
                                // Get the most recent role change
                                JsonArray roleHistory = privateMetadata.getAsJsonArray("roleHistory");
                                JsonObject latestChange = roleHistory.get(roleHistory.size() - 1).getAsJsonObject();
                                if (latestChange.has("timestamp")) {
                                    adminInfo.put("grantedAt", latestChange.get("timestamp").getAsString());
                                }
                            }
                        }
                        
                        adminInfo.put("createdAt", user.get("created_at").getAsString());
                        adminInfo.put("updatedAt", user.get("updated_at").getAsString());
                        
                        admins.add(adminInfo);
                    }
                }
                
                hasMore = users.size() == limit;
                offset += limit;
            }
            
            // Sort by name
            admins.sort((a, b) -> {
                String nameA = (String) a.get("name");
                String nameB = (String) b.get("name");
                return nameA.compareToIgnoreCase(nameB);
            });
            
        } catch (Exception e) {
            log.error("Failed to get all admins: {}", e.getMessage());
        }
        
        return admins;
    }
    
    /**
     * Revoke admin status (demote to USER)
     * Only SUPERADMIN can revoke admin status
     */
    public void revokeAdminStatus(String targetUserId, String revokedByUserId, String reason) {
        try {
            // Get target user data
            JsonObject userData = getUserData(targetUserId);
            JsonObject publicMetadata = userData.has("public_metadata")
                ? userData.getAsJsonObject("public_metadata")
                : new JsonObject();
            
            String currentRole = publicMetadata.has("role") 
                ? publicMetadata.get("role").getAsString() 
                : "USER";
            
            // Don't allow revoking SUPERADMIN
            if ("SUPERADMIN".equals(currentRole)) {
                throw new IllegalStateException("Cannot revoke SUPERADMIN status");
            }
            
            // Don't allow revoking USER (already a user)
            if ("USER".equals(currentRole)) {
                throw new IllegalStateException("User is already a regular user");
            }
            
            // Update public metadata - set role back to USER
            publicMetadata.addProperty("role", "USER");
            
            // Update private metadata - add revocation to history
            JsonObject privateMetadata = userData.has("private_metadata")
                ? userData.getAsJsonObject("private_metadata")
                : new JsonObject();
            
            JsonArray roleHistory = privateMetadata.has("roleHistory")
                ? privateMetadata.getAsJsonArray("roleHistory")
                : new JsonArray();
            
            JsonObject revocationRecord = new JsonObject();
            revocationRecord.addProperty("fromRole", currentRole);
            revocationRecord.addProperty("toRole", "USER");
            revocationRecord.addProperty("revokedBy", revokedByUserId);
            revocationRecord.addProperty("reason", reason);
            revocationRecord.addProperty("timestamp", Instant.now().toString());
            roleHistory.add(revocationRecord);
            
            privateMetadata.add("roleHistory", roleHistory);
            
            // Clear pending application if exists
            if (privateMetadata.has("roleApplication")) {
                privateMetadata.remove("roleApplication");
            }
            
            // Update user
            JsonObject updatePayload = new JsonObject();
            updatePayload.add("public_metadata", publicMetadata);
            updatePayload.add("private_metadata", privateMetadata);
            
            updateUser(targetUserId, updatePayload);
            
            log.info("Admin status revoked for user {} by {}", targetUserId, revokedByUserId);
            
        } catch (Exception e) {
            log.error("Failed to revoke admin status for user {}: {}", targetUserId, e.getMessage());
            throw new RuntimeException("Failed to revoke admin status: " + e.getMessage());
        }
    }
}
