'use client'

import { ThemeAwareAuth } from '@/components/custom/theme-aware-clerk'
// TEMPORARY: Clerk disabled for debugging
// import { useUser } from '@clerk/nextjs'
import { useRouter } from 'next/navigation'
import { useTheme } from 'next-themes'
import { useEffect } from 'react'

export default function SignInPage() {
    // TEMPORARY: Clerk disabled for debugging
    // const { isSignedIn, isLoaded } = useUser()
    const isSignedIn = false; // Stub for testing
    const isLoaded = true; // Stub for testing
    const router = useRouter()
    const { resolvedTheme } = useTheme()

    useEffect(() => {
        if (!isLoaded || !isSignedIn) return

        router.replace('/dashboard')

        const timer = window.setTimeout(() => {
            window.location.href = '/dashboard'
        }, 1000)

        return () => window.clearTimeout(timer)
    }, [isLoaded, isSignedIn, router])

    const isDark = resolvedTheme === 'dark'

    // Show redirecting message if user is signed in
    if (isLoaded && isSignedIn) {
        return (
            <div
                className={`min-h-screen flex items-center justify-center p-8 transition-all duration-300 ${isDark ? 'bg-gray-900' : 'bg-white'
                    }`}
            >
                <div className="text-center">
                    <div className={`text-lg mb-4 ${isDark ? 'text-white' : 'text-gray-900'}`}>
                        Redirecting to dashboard...
                    </div>
                    <div className="w-8 h-8 border-4 border-gray-600 border-t-cyan-500 rounded-full animate-spin mx-auto" />
                </div>
            </div>
        )
    }

    // Show sign-in form if not signed in
    return (
        <div
            className={`min-h-screen flex items-center justify-center p-8 transition-all duration-300 ${isDark ? 'bg-gray-900' : 'bg-white'
                }`}
        >
            <ThemeAwareAuth type="signin" />
        </div>
    )
}
