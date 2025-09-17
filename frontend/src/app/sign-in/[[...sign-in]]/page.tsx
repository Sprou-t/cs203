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
        className={`min-h-screen flex items-center justify-center p-8 transition-all duration-300 ${
          isDark ? 'bg-gray-900' : 'bg-white'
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
      className={`min-h-screen flex items-center justify-center p-8 transition-all duration-300 ${
        isDark ? 'bg-gray-900' : 'bg-white'
      }`}
    >
      <ThemeAwareAuth type="signin" />
    </div>
  )
}
