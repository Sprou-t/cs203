'use client'

import { useRole } from '@/features/roles/hooks/useRole'
import { PendingApplicationsList } from '@/features/roles/components/PendingApplicationsList'
import { Alert, AlertDescription } from '@/components/ui/alert'
import { Skeleton } from '@/components/ui/skeleton'
import { Crown, AlertCircle } from 'lucide-react'
import { useRouter } from 'next/navigation'
import { useEffect, useMemo } from 'react'
import { useTheme } from 'next-themes'

export default function SuperAdminApplicationsPage() {
    const { isSuperAdmin, isLoading } = useRole()
    const router = useRouter()
    const { resolvedTheme } = useTheme()
    const isDark = useMemo(() => resolvedTheme === 'dark', [resolvedTheme])

    useEffect(() => {
        if (!isLoading && !isSuperAdmin) {
            router.push('/dashboard')
        }
    }, [isSuperAdmin, isLoading, router])

    if (isLoading) {
        return (
            <div className={`min-h-screen transition-all duration-300 ${isDark ? 'bg-gray-900' : 'bg-white'}`}>
                <div className="container mx-auto px-4 py-8 max-w-5xl space-y-6">
                    <Skeleton className="h-20 w-full" />
                    <Skeleton className="h-96 w-full" />
                </div>
            </div>
        )
    }

    if (!isSuperAdmin) {
        return (
            <div className={`min-h-screen transition-all duration-300 ${isDark ? 'bg-gray-900' : 'bg-white'}`}>
                <div className="container mx-auto px-4 py-8 max-w-5xl">
                    <Alert variant="destructive">
                        <AlertCircle className="h-4 w-4" />
                        <AlertDescription>
                            You don't have permission to access this page.
                        </AlertDescription>
                    </Alert>
                </div>
            </div>
        )
    }

    return (
        <div className={`min-h-screen transition-all duration-300 ${isDark ? 'bg-gray-900' : 'bg-white'}`}>
            <div className="container mx-auto px-4 py-8 max-w-5xl space-y-6">
                <div className="flex items-center justify-between">
                    <div>
                        <h1 className="text-4xl font-bold flex items-center gap-3 mb-2 text-cyan-500">
                            <Crown className="h-10 w-10" />
                            Role Applications
                        </h1>
                        <p className={`${isDark ? 'text-gray-400' : 'text-gray-500'}`}>
                            Review and manage pending role applications
                        </p>
                    </div>
                </div>

                <PendingApplicationsList />
            </div>
        </div>
    )
}
