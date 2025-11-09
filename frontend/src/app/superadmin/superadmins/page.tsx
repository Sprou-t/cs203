'use client'

import { useEffect, useMemo } from 'react'
import { useRouter } from 'next/navigation'
import { useTheme } from 'next-themes'
import { SuperAdminManagementList } from '@/features/roles/components/SuperAdminManagementList'
import { useRole } from '@/features/roles/hooks/useRole'
import { Skeleton } from '@/components/ui/skeleton'

export default function SuperAdminManagementPage() {
    const router = useRouter()
    const { role, isLoading } = useRole()
    const { resolvedTheme } = useTheme()
    const isDark = useMemo(() => resolvedTheme === 'dark', [resolvedTheme])

    useEffect(() => {
        if (!isLoading && role !== 'SUPERADMIN') {
            router.push('/')
        }
    }, [role, isLoading, router])

    if (isLoading) {
        return (
            <div className={`min-h-screen transition-all duration-300 ${isDark ? 'bg-gray-900' : 'bg-white'}`}>
                <div className="container mx-auto px-4 py-8 max-w-5xl space-y-6">
                    <Skeleton className="h-12 w-64" />
                    <Skeleton className="h-96 w-full" />
                </div>
            </div>
        )
    }

    if (role !== 'SUPERADMIN') {
        return null
    }

    return (
        <div className={`min-h-screen transition-all duration-300 ${isDark ? 'bg-gray-900' : 'bg-white'}`}>
            <div className="container mx-auto px-4 py-8 max-w-5xl space-y-6">
                <div className="mb-6">
                    <h1 className="text-3xl font-bold text-gray-900 dark:text-white">
                        SuperAdmin Management
                    </h1>
                    <p className="text-gray-500 dark:text-gray-400 mt-2">
                        View all super administrators
                    </p>
                </div>

                <SuperAdminManagementList />
            </div>
        </div>
    )
}
