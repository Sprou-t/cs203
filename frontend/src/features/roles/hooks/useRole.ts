'use client'

import { useQuery } from '@tanstack/react-query'
import { useAuth } from '@clerk/nextjs'

interface RoleData {
    role: 'USER' | 'ADMIN' | 'SUPERADMIN'
    hasPendingApplication: boolean
    pendingApplication?: {
        requestedRole: string
        status: string
        submittedAt: string
        reason: string
    }
    permissions: {
        canApplyForAdmin: boolean
        canApplyForSuperAdmin: boolean
        canManageTariffs: boolean
        canApproveApplications: boolean
    }
}

export function useRole() {
    const { getToken, isSignedIn } = useAuth()

    const { data, isLoading, error, refetch } = useQuery<RoleData>({
        queryKey: ['user-role'],
        queryFn: async () => {
            const token = await getToken()
            const response = await fetch('http://localhost:8080/api/roles/me', {
                headers: {
                    'Authorization': `Bearer ${token}`,
                    'Content-Type': 'application/json',
                },
            })

            if (!response.ok) {
                throw new Error('Failed to fetch role')
            }

            return response.json()
        },
        enabled: isSignedIn,
        staleTime: 5 * 60 * 1000, // 5 minutes
        retry: 2,
    })

    return {
        role: data?.role || 'USER',
        isLoading,
        error,
        refetch,
        hasPendingApplication: data?.hasPendingApplication || false,
        pendingApplication: data?.pendingApplication,
        permissions: data?.permissions || {
            canApplyForAdmin: false,
            canApplyForSuperAdmin: false,
            canManageTariffs: false,
            canApproveApplications: false,
        },
        isUser: data?.role === 'USER',
        isAdmin: data?.role === 'ADMIN' || data?.role === 'SUPERADMIN',
        isSuperAdmin: data?.role === 'SUPERADMIN',
    }
}
