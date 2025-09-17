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
        className={`min-h-screen flex items-center justify-center p-8 transition-all duration-300 ${
          isDark ? 'bg-gray-900' : 'bg-white'
        }`}
      >
        <div className={isDark ? 'text-white' : 'text-gray-900'}>Redirecting to dashboard...</div>
      </div>
    )
  }

  return (
    <div
      className={`min-h-screen flex items-center justify-center p-8 transition-all duration-300 ${
        isDark ? 'bg-gray-900' : 'bg-white'
      }`}
    >
      <ThemeAwareAuth type="signup" />
    </div>
  )
}
