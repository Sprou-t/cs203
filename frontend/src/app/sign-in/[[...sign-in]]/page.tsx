'use client'

import { ThemeAwareAuth } from '@/components/custom/theme-aware-clerk'
import { useUser } from '@clerk/nextjs'
import { useRouter } from 'next/navigation'
import { useTheme } from 'next-themes'
import { useEffect, useState } from 'react'

export default function SignInPage() {
  const { isSignedIn, isLoaded } = useUser()
  const router = useRouter()
  const { resolvedTheme } = useTheme()
  const [mounted, setMounted] = useState(false)
  const [redirecting, setRedirecting] = useState(false)

  useEffect(() => {
    setMounted(true)
  }, [])

  useEffect(() => {
    if (isLoaded && isSignedIn && !redirecting) {
      setRedirecting(true)
      
      // Force redirect with replace
      router.replace('/dashboard')
      
      // Backup redirect after short delay
      setTimeout(() => {
        window.location.href = '/dashboard'
      }, 1000)
    }
  }, [isLoaded, isSignedIn, router, redirecting])

  const isDark = mounted ? resolvedTheme === 'dark' : true

  // Show redirecting message if user is signed in
  if (isLoaded && isSignedIn) {
    return (
      <div 
        className="min-h-screen flex items-center justify-center p-8"
        style={{
          minHeight: '100vh',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          padding: '2rem',
          backgroundColor: isDark ? '#111827' : '#ffffff',
          transition: 'all 0.3s ease'
        }}
      >
        <div style={{ textAlign: 'center' }}>
          <div style={{ color: isDark ? '#ffffff' : '#1f2937', fontSize: '1.125rem', marginBottom: '1rem' }}>
            Redirecting to dashboard...
          </div>
          <div 
            style={{
              width: '2rem',
              height: '2rem',
              border: '3px solid #374151',
              borderTop: '3px solid #06b6d4',
              borderRadius: '50%',
              animation: 'spin 1s linear infinite',
              margin: '0 auto'
            }}
          />
        </div>
      </div>
    )
  }

  // Show sign-in form if not signed in
  return (
    <div 
      className="min-h-screen flex items-center justify-center p-8"
      style={{
        minHeight: '100vh',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        padding: '2rem',
        backgroundColor: isDark ? '#111827' : '#ffffff',
        transition: 'all 0.3s ease'
      }}
    >
      <ThemeAwareAuth type="signin" />
    </div>
  )
}
