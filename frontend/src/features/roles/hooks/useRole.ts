"use client";

import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { useAuth } from "@clerk/nextjs";
import { RoleResponse, RoleApplicationRequest, CategorizedApplications, AdminsListResponse } from "../types";

const API_BASE_URL = process.env.NEXT_PUBLIC_API_BASE_URL || "http://localhost:8080";

/**
 * Hook to fetch and manage user role information
 */
export function useRole() {
    const { getToken, isSignedIn } = useAuth();
    const queryClient = useQueryClient();

    // Fetch current user's role
    const {
        data: roleData,
        isLoading,
        error,
        refetch,
    } = useQuery<RoleResponse>({
        queryKey: ["user-role"],
        queryFn: async () => {
            if (!isSignedIn) {
                throw new Error("User not signed in");
            }

            const token = await getToken();
            const response = await fetch(`${API_BASE_URL}/api/roles/me`, {
                headers: {
                    Authorization: `Bearer ${token}`,
                    "Content-Type": "application/json",
                },
                cache: "no-store", // Disable browser caching
            });

            if (!response.ok) {
                throw new Error(`Failed to fetch role: ${response.statusText}`);
            }

            return response.json();
        },
        enabled: isSignedIn,
        staleTime: 0, // Always consider data stale
        refetchOnWindowFocus: true, // Refetch when user returns to tab
        refetchOnMount: true, // Refetch when component mounts
        refetchInterval: 10 * 1000, // Refetch every 10 seconds automatically
        retry: 2,
    });

    // Apply for ADMIN role
    const applyForAdminMutation = useMutation({
        mutationFn: async (data: RoleApplicationRequest) => {
            const token = await getToken();
            console.log("Applying for ADMIN with data:", data);
            const response = await fetch(`${API_BASE_URL}/api/roles/apply/admin`, {
                method: "POST",
                headers: {
                    Authorization: `Bearer ${token}`,
                    "Content-Type": "application/json",
                },
                body: JSON.stringify(data),
            });

            if (!response.ok) {
                const error = await response.json().catch(() => ({ message: response.statusText }));
                console.error("ADMIN application error:", error);
                throw new Error(error.message || error.error || "Failed to apply for ADMIN role");
            }

            return response.json();
        },
        onSuccess: () => {
            // Refetch role data and pending applications after successful application
            queryClient.invalidateQueries({ queryKey: ["user-role"] });
            queryClient.invalidateQueries({ queryKey: ["pending-applications"] });
        },
    });

    // Apply for SUPERADMIN role
    const applyForSuperAdminMutation = useMutation({
        mutationFn: async (data: RoleApplicationRequest) => {
            const token = await getToken();
            console.log("Applying for SUPERADMIN with data:", data);
            const response = await fetch(`${API_BASE_URL}/api/roles/apply/superadmin`, {
                method: "POST",
                headers: {
                    Authorization: `Bearer ${token}`,
                    "Content-Type": "application/json",
                },
                body: JSON.stringify(data),
            });

            if (!response.ok) {
                const error = await response.json().catch(() => ({ message: response.statusText }));
                console.error("SUPERADMIN application error:", error);
                throw new Error(error.message || error.error || "Failed to apply for SUPERADMIN role");
            }

            return response.json();
        },
        onSuccess: () => {
            // Refetch role data and pending applications after successful application
            queryClient.invalidateQueries({ queryKey: ["user-role"] });
            queryClient.invalidateQueries({ queryKey: ["pending-applications"] });
        },
    });

    // Fetch pending applications (SUPERADMIN only)
    const {
        data: pendingApplications,
        isLoading: isPendingApplicationsLoading,
        error: pendingApplicationsError,
    } = useQuery<CategorizedApplications>({
        queryKey: ["pending-applications"],
        queryFn: async () => {
            if (!isSignedIn) {
                throw new Error("User not signed in");
            }

            const token = await getToken();
            const response = await fetch(`${API_BASE_URL}/api/roles/applications/pending`, {
                headers: {
                    Authorization: `Bearer ${token}`,
                },
            });

            if (!response.ok) {
                throw new Error("Failed to fetch pending applications");
            }

            return response.json();
        },
        enabled: !!isSignedIn && !isLoading && !!roleData && roleData.role === "SUPERADMIN",
        retry: false,
        staleTime: 5 * 60 * 1000,
    });

    // Approve application mutation
    const approveApplicationMutation = useMutation({
        mutationFn: async (applicationId: string) => {
            const token = await getToken();
            const response = await fetch(`${API_BASE_URL}/api/roles/applications/${applicationId}/approve`, {
                method: "POST",
                headers: {
                    Authorization: `Bearer ${token}`,
                },
            });

            if (!response.ok) {
                const error = await response.json().catch(() => ({ message: response.statusText }));
                throw new Error(error.message || "Failed to approve application");
            }

            return response.json();
        },
        onSuccess: () => {
            // Refetch pending applications and admins list after approval
            queryClient.invalidateQueries({ queryKey: ["pending-applications"] });
            queryClient.invalidateQueries({ queryKey: ["admins"] });
        },
    });

    // Reject application mutation
    const rejectApplicationMutation = useMutation({
        mutationFn: async (applicationId: string) => {
            const token = await getToken();
            const response = await fetch(`${API_BASE_URL}/api/roles/applications/${applicationId}/reject`, {
                method: "POST",
                headers: {
                    Authorization: `Bearer ${token}`,
                },
            });

            if (!response.ok) {
                const error = await response.json().catch(() => ({ message: response.statusText }));
                throw new Error(error.message || "Failed to reject application");
            }

            return response.json();
        },
        onSuccess: () => {
            // Refetch pending applications after rejection
            queryClient.invalidateQueries({ queryKey: ["pending-applications"] });
        },
    });

    // Fetch all admins (SUPERADMIN only)
    const {
        data: adminsData,
        isLoading: isAdminsLoading,
        error: adminsError,
    } = useQuery<AdminsListResponse>({
        queryKey: ["admins"],
        queryFn: async () => {
            if (!isSignedIn) {
                throw new Error("User not signed in");
            }

            const token = await getToken();
            const response = await fetch(`${API_BASE_URL}/api/roles/admins`, {
                headers: {
                    Authorization: `Bearer ${token}`,
                },
            });

            if (!response.ok) {
                throw new Error("Failed to fetch admins");
            }

            return response.json();
        },
        enabled: !!isSignedIn && !isLoading && !!roleData && roleData.role === "SUPERADMIN",
        retry: false,
        staleTime: 5 * 60 * 1000,
    });

    // Revoke admin role mutation (SUPERADMIN only)
    const revokeAdminMutation = useMutation({
        mutationFn: async ({ clerkUserId, reason }: { clerkUserId: string; reason: string }) => {
            const token = await getToken();
            const response = await fetch(`${API_BASE_URL}/api/roles/admins/${clerkUserId}/revoke`, {
                method: "POST",
                headers: {
                    Authorization: `Bearer ${token}`,
                    "Content-Type": "application/json",
                },
                body: JSON.stringify({ reason }),
            });

            if (!response.ok) {
                const error = await response.json().catch(() => ({ message: response.statusText }));
                throw new Error(error.message || error.error || "Failed to revoke admin role");
            }

            return response.json();
        },
        onSuccess: () => {
            // Refetch admins list after revocation
            queryClient.invalidateQueries({ queryKey: ["admins"] });
        },
    });

    return {
        // Data
        role: roleData?.role,
        permissions: roleData?.permissions,
        hasPendingApplication: roleData?.hasPendingApplication,
        clerkUserId: roleData?.clerkUserId,

        // Loading states
        isLoading,
        error,

        // Helper functions
        isUser: roleData?.role === "USER",
        isAdmin: roleData?.role === "ADMIN" || roleData?.role === "SUPERADMIN",
        isSuperAdmin: roleData?.role === "SUPERADMIN",

        // Mutations
        applyForAdmin: applyForAdminMutation.mutate,
        applyForSuperAdmin: applyForSuperAdminMutation.mutate,
        isApplyingForAdmin: applyForAdminMutation.isPending,
        isApplyingForSuperAdmin: applyForSuperAdminMutation.isPending,
        applyAdminError: applyForAdminMutation.error,
        applySuperAdminError: applyForSuperAdminMutation.error,

        // Pending applications (SUPERADMIN only)
        pendingApplications,
        isPendingApplicationsLoading,
        pendingApplicationsError,

        // Approve/Reject mutations
        approveApplication: approveApplicationMutation.mutate,
        rejectApplication: rejectApplicationMutation.mutate,
        isApprovingApplication: approveApplicationMutation.isPending,
        isRejectingApplication: rejectApplicationMutation.isPending,

        // Admin management (SUPERADMIN only)
        admins: adminsData?.admins,
        totalAdmins: adminsData?.total,
        isAdminsLoading,
        adminsError,
        revokeAdmin: revokeAdminMutation.mutate,
        isRevokingAdmin: revokeAdminMutation.isPending,

        // Refetch
        refetch,
    };
}
