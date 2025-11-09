/**
 * Role types for the application
 */
export type UserRole = "USER" | "ADMIN" | "SUPERADMIN";

/**
 * Permissions that a user can have based on their role
 */
export interface RolePermissions {
    canApplyForAdmin: boolean;
    canManageTariffs: boolean;
    canApproveApplications: boolean;
    canApplyForSuperAdmin: boolean;
}

/**
 * Response from the /api/roles/me endpoint
 */
export interface RoleResponse {
    role: UserRole;
    clerkUserId: string;
    permissions: RolePermissions;
    hasPendingApplication: boolean;
}

/**
 * Request to apply for a role
 */
export interface RoleApplicationRequest {
    name: string;
    reason: string;
}

/**
 * Pending role application
 */
export interface PendingApplication {
    id: string;
    applicantId: string;
    applicantName: string;
    requestedRole: UserRole;
    reason: string;
    status: "PENDING" | "APPROVED" | "REJECTED";
    submittedAt: string;
}

/**
 * Categorized pending applications response
 */
export interface CategorizedApplications {
    adminApplications: PendingApplication[];
    superadminApplications: PendingApplication[];
}

/**
 * Admin user information
 */
export interface AdminUser {
    id: string;
    clerkUserId: string;
    name: string;
    email: string;
    role: UserRole;
    profileImageUrl?: string;
    createdAt?: string | number;
    promotedAt?: string;
    promotedBy?: string;
}

/**
 * Response from /api/roles/admins endpoint
 */
export interface AdminsListResponse {
    admins: AdminUser[];
    total: number;
}
