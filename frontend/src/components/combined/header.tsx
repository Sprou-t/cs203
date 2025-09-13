'use client'

import Link from 'next/link'
import { useUser } from '@clerk/nextjs'
import { ThemeToggle } from '@/components/custom/theme-toggle'
import { ThemeAwareUserButton } from '@/components/custom/theme-aware-clerk'
import { useTheme } from 'next-themes'
import { usePathname } from 'next/navigation'
import { useEffect, useState } from 'react'

export function Header() {
  const { isSignedIn, isLoaded } = useUser()
  const { resolvedTheme } = useTheme()
  const pathname = usePathname()
  const [mounted, setMounted] = useState(false)

  useEffect(() => {
    setMounted(true)
  }, [])

  const isDark = mounted ? resolvedTheme === 'dark' : true

  const isActiveLink = (path: string) => pathname === path

  return (
    <header 
      className="sticky top-0 z-50 border-b"
      style={{
        position: 'sticky',
        top: 0,
        zIndex: 50,
        borderBottom: `1px solid ${isDark ? '#374151' : '#e5e7eb'}`,
        backgroundColor: isDark ? '#111827' : '#ffffff',
        transition: 'all 0.3s ease'
      }}
    >
      <div 
        className="container mx-auto flex h-16 items-center justify-between px-4"
        style={{ 
          maxWidth: '1200px', 
          margin: '0 auto', 
          display: 'flex', 
          height: '4rem', 
          alignItems: 'center', 
          justifyContent: 'space-between', 
          padding: '0 1rem'
        }}
      >
        <Link 
          href="/" 
          className="text-xl font-bold"
          style={{ 
            fontSize: '1.25rem', 
            fontWeight: 'bold', 
            color: '#06b6d4', 
            textDecoration: 'none'
          }}
        >
          TariffEase
        </Link>
        
        <nav 
          className="hidden md:flex items-center space-x-6"
          style={{ display: 'flex', alignItems: 'center', gap: '1.5rem' }}
        >
          <Link 
            href="/calculator"
            className="transition-colors px-3 py-2 rounded-md"
            style={{ 
              color: isActiveLink('/calculator') ? '#06b6d4' : (isDark ? '#d1d5db' : '#6b7280'),
              backgroundColor: isActiveLink('/calculator') ? 'rgba(6, 182, 212, 0.1)' : 'transparent',
              textDecoration: 'none',
              transition: 'all 0.3s ease',
              padding: '0.5rem 0.75rem',
              borderRadius: '0.375rem',
              fontWeight: isActiveLink('/calculator') ? '600' : '400'
            }}
          >
            Calculator
          </Link>
          <Link 
            href="/dashboard"
            className="transition-colors px-3 py-2 rounded-md"
            style={{ 
              color: isActiveLink('/dashboard') ? '#06b6d4' : (isDark ? '#d1d5db' : '#6b7280'),
              backgroundColor: isActiveLink('/dashboard') ? 'rgba(6, 182, 212, 0.1)' : 'transparent',
              textDecoration: 'none',
              transition: 'all 0.3s ease',
              padding: '0.5rem 0.75rem',
              borderRadius: '0.375rem',
              fontWeight: isActiveLink('/dashboard') ? '600' : '400'
            }}
          >
            Dashboard
          </Link>
        </nav>

        <div 
          className="flex items-center space-x-4"
          style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}
        >
          <ThemeToggle />
          {mounted && isLoaded ? (
            isSignedIn ? (
              <ThemeAwareUserButton />
            ) : (
              <Link 
                href="/sign-in" 
                className="px-4 py-2 text-sm font-medium border rounded-md transition-colors"
                style={{
                  padding: '0.5rem 1rem',
                  fontSize: '0.875rem',
                  fontWeight: '500',
                  border: `1px solid ${isDark ? '#374151' : '#d1d5db'}`,
                  color: isDark ? '#d1d5db' : '#6b7280',
                  borderRadius: '0.375rem',
                  textDecoration: 'none',
                  transition: 'all 0.3s ease'
                }}
                onMouseEnter={(e) => {
                  e.currentTarget.style.borderColor = '#06b6d4'
                  e.currentTarget.style.color = '#06b6d4'
                }}
                onMouseLeave={(e) => {
                  e.currentTarget.style.borderColor = isDark ? '#374151' : '#d1d5db'
                  e.currentTarget.style.color = isDark ? '#d1d5db' : '#6b7280'
                }}
              >
                Sign In
              </Link>
            )
          ) : (
            <div style={{ width: '68px', height: '40px' }} /> // Placeholder to prevent layout shift
          )}
        </div>
      </div>
    </header>
  )
}
