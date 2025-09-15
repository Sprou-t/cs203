'use client'

import { ThemeAwareAuth } from '@/components/custom/theme-aware-clerk'
import { useUser } from '@clerk/nextjs'
import { useRouter } from 'next/navigation'
import { useTheme } from 'next-themes'
import { useEffect, useState } from 'react'

export default function SignUpPage() {
  const { isSignedIn, isLoaded } = useUser()
  const router = useRouter()
  const { resolvedTheme } = useTheme()
  const [mounted, setMounted] = useState(false)

  useEffect(() => {
    setMounted(true)
  }, [])

  useEffect(() => {
    if (isLoaded && isSignedIn) {
      router.push('/dashboard')
    }
  }, [isLoaded, isSignedIn, router])

  const isDark = mounted ? resolvedTheme === 'dark' : true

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
        <div style={{ color: isDark ? '#ffffff' : '#1f2937' }}>Redirecting to dashboard...</div>
      </div>
    )
  }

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
      <ThemeAwareAuth type="signup" />
    </div>
  )
}
