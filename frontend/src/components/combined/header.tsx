'use client'

import Link from 'next/link'
import { useUser } from '@clerk/nextjs'
import { ThemeToggle } from '@/components/custom/theme-toggle'
import { ThemeAwareUserButton } from '@/components/custom/theme-aware-clerk'
import { NotificationBell } from '@/features/notifications/components/NotificationBell'
import { useTheme } from 'next-themes'
import { usePathname } from 'next/navigation'
import { LineShadowText } from "@/components/ui/line-shadow-text"
import { useEffect, useState } from 'react'
import { useRole } from '@/features/roles/hooks/useRole'
import { RoleBadge } from '@/features/roles/components/RoleBadge'

export function Header() {
    const { isSignedIn, isLoaded } = useUser()
    const { resolvedTheme } = useTheme()
    const pathname = usePathname()
    const [mounted, setMounted] = useState(false)
    const { role, isLoading: isLoadingRole, isSuperAdmin, isAdmin } = useRole()

    useEffect(() => {
        setMounted(true)
    }, [])

    // Debug logging
    useEffect(() => {
        console.log('Header - isSignedIn:', isSignedIn)
        console.log('Header - isLoaded:', isLoaded)
    }, [isSignedIn, isLoaded])

    // Prevent hydration mismatch
    if (!mounted) {
        return (
            <header className="sticky top-0 z-50 border-b bg-white dark:bg-gray-900 dark:border-gray-600 border-gray-200">
                <div className="container mx-auto flex h-16 items-center justify-between px-4 max-w-6xl">
                    <Link href="/" className="text-xl font-bold text-cyan-500">
                        TariffEase
                    </Link>
                    <div className="flex items-center space-x-4">
                        <div className="w-10 h-10" /> {/* Theme toggle placeholder */}
                        <div className="w-17 h-10" /> {/* User button placeholder */}
                    </div>
                </div>
            </header>
        )
    }

    const isDark = resolvedTheme === 'dark'
    const isActiveLink = (path: string) => pathname === path

    return (
        <header
            suppressHydrationWarning
            className="sticky top-0 z-50 border-b transition-all duration-300 bg-white dark:bg-gray-900 border-gray-200 dark:border-gray-600"
        >
            <div className="container mx-auto flex h-16 items-center justify-between px-4 max-w-6xl">
                <Link
                    href="/"
                    className="text-xl font-bold text-cyan-500 hover:text-cyan-400 transition-colors"
                >
                    Tariff<LineShadowText className="italic" shadowColor={isDark ? "#0891b2" : "#06b6d4"}>Ease</LineShadowText>
                </Link>

                <nav className="hidden md:flex items-center space-x-6">
                    <Link
                        href="/calculator"
                        className={`transition-all duration-300 px-3 py-2 rounded-md ${isActiveLink('/calculator')
                            ? 'text-cyan-500 bg-cyan-500/10 font-semibold'
                            : isDark
                                ? 'text-gray-300 hover:text-cyan-400 hover:bg-gray-800'
                                : 'text-gray-500 hover:text-cyan-500 hover:bg-gray-100'
                            }`}
                    >
                        Calculator
                    </Link>
                    <Link
                        href="/products"
                        className={`transition-all duration-300 px-3 py-2 rounded-md ${isActiveLink('/products') || pathname?.startsWith('/products/')
                            ? 'text-cyan-500 bg-cyan-500/10 font-semibold'
                            : isDark
                                ? 'text-gray-300 hover:text-cyan-400 hover:bg-gray-800'
                                : 'text-gray-500 hover:text-cyan-500 hover:bg-gray-100'
                            }`}
                    >
                        Products
                    </Link>
                    <Link
                        href="/dashboard"
                        className={`transition-all duration-300 px-3 py-2 rounded-md ${isActiveLink('/dashboard')
                            ? 'text-cyan-500 bg-cyan-500/10 font-semibold'
                            : isDark
                                ? 'text-gray-300 hover:text-cyan-400 hover:bg-gray-800'
                                : 'text-gray-500 hover:text-cyan-500 hover:bg-gray-100'
                            }`}
                    >
                        Dashboard
                    </Link>
                    <Link
                        href="/newsroom"
                        className={`transition-all duration-300 px-3 py-2 rounded-md ${isActiveLink('/newsroom') || pathname?.startsWith('/newsroom/')
                            ? 'text-cyan-500 bg-cyan-500/10 font-semibold'
                            : isDark
                                ? 'text-gray-300 hover:text-cyan-400 hover:bg-gray-800'
                                : 'text-gray-500 hover:text-cyan-500 hover:bg-gray-100'
                            }`}
                    >
                        News
                    </Link>
                    {isAdmin && (
                        <Link
                            href="/admin"
                            className={`transition-all duration-300 px-3 py-2 rounded-md ${isActiveLink('/admin')
                                ? 'text-cyan-500 bg-cyan-500/10 font-semibold'
                                : isDark
                                    ? 'text-gray-300 hover:text-cyan-400 hover:bg-gray-800'
                                    : 'text-gray-500 hover:text-cyan-500 hover:bg-gray-100'
                                }`}
                        >
                            Admin
                        </Link>
                    )}
                    {isSuperAdmin && (
                        <>
                            <Link
                                href="/superadmin/applications"
                                className={`transition-all duration-300 px-3 py-2 rounded-md ${isActiveLink('/superadmin/applications')
                                    ? 'text-cyan-500 bg-cyan-500/10 font-semibold'
                                    : isDark
                                        ? 'text-gray-300 hover:text-cyan-400 hover:bg-gray-800'
                                        : 'text-gray-500 hover:text-cyan-500 hover:bg-gray-100'
                                    }`}
                            >
                                Applications
                            </Link>
                            <Link
                                href="/superadmin/admins"
                                className={`transition-all duration-300 px-3 py-2 rounded-md ${isActiveLink('/superadmin/admins')
                                    ? 'text-cyan-500 bg-cyan-500/10 font-semibold'
                                    : isDark
                                        ? 'text-gray-300 hover:text-cyan-400 hover:bg-gray-800'
                                        : 'text-gray-500 hover:text-cyan-500 hover:bg-gray-100'
                                    }`}
                            >
                                Admins
                            </Link>
                        </>
                    )}
                </nav>

                <div className="flex items-center space-x-4">
                    <ThemeToggle />
                    {isLoaded ? (
                        isSignedIn ? (
                            <div className="flex items-center space-x-3">
                                <NotificationBell />
                                <ThemeAwareUserButton />
                            </div>
                        ) : (
                            <Link
                                href="/sign-in"
                                className={`px-4 py-2 text-sm font-medium border rounded-md transition-all duration-300 ${isDark
                                    ? 'border-gray-600 text-gray-300 hover:border-cyan-500 hover:text-cyan-400'
                                    : 'border-gray-300 text-gray-500 hover:border-cyan-500 hover:text-cyan-500'
                                    }`}
                            >
                                Sign In
                            </Link>
                        )
                    ) : (
                        <div className="w-17 h-10" />
                    )}
                </div>
            </div>
        </header>
    )
}
