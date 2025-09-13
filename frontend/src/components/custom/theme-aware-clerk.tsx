'use client'

import { SignIn, SignUp, UserButton } from '@clerk/nextjs'
import { dark } from '@clerk/themes'
import { useTheme } from 'next-themes'
import { useRouter } from 'next/navigation'
import { useEffect, useState } from 'react'

interface ThemeAwareAuthProps {
  type: 'signin' | 'signup'
}

export function ThemeAwareAuth({ type }: ThemeAwareAuthProps) {
  const { resolvedTheme } = useTheme()
  const router = useRouter()
  const [mounted, setMounted] = useState(false)

  useEffect(() => {
    setMounted(true)
  }, [])

  const isDark = mounted ? resolvedTheme === 'dark' : true

  const appearance = {
    baseTheme: isDark ? dark : undefined,
    variables: {
      colorPrimary: '#06b6d4',
      colorBackground: isDark ? '#1f2937' : '#ffffff',
      colorInputBackground: isDark ? '#111827' : '#f9fafb',
      colorInputText: isDark ? '#ffffff' : '#111827',
      colorText: isDark ? '#ffffff' : '#111827'
    },
    elements: {
      card: {
        backgroundColor: isDark ? '#1f2937' : '#ffffff',
        border: `1px solid ${isDark ? '#374151' : '#e5e7eb'}`,
        borderRadius: '0.5rem',
        boxShadow: isDark 
          ? '0 10px 25px rgba(0, 0, 0, 0.3)' 
          : '0 10px 25px rgba(0, 0, 0, 0.1)'
      }
    }
  }

  // Handle successful sign in/up
  const handleSuccess = () => {
    // Use window.location for more reliable redirect
    setTimeout(() => {
      window.location.href = '/dashboard'
    }, 500)
  }

  if (type === 'signin') {
    return (
      <SignIn 
        appearance={appearance}
        afterSignInUrl="/dashboard"
        redirectUrl="/dashboard"
        routing="hash"
        afterSignIn={handleSuccess}
      />
    )
  }
  
  return (
    <SignUp 
      appearance={appearance}
      afterSignUpUrl="/dashboard"
      redirectUrl="/dashboard"
      routing="hash"
      afterSignUp={handleSuccess}
    />
  )
}

export function ThemeAwareUserButton() {
  const { resolvedTheme } = useTheme()
  const [mounted, setMounted] = useState(false)

  useEffect(() => {
    setMounted(true)
  }, [])

  if (!mounted) {
    return <div style={{ width: '2rem', height: '2rem', borderRadius: '50%', backgroundColor: '#374151' }} />
  }

  const isDark = resolvedTheme === 'dark'

  return (
    <UserButton 
      appearance={{
        baseTheme: isDark ? dark : undefined,
        variables: {
          colorPrimary: '#06b6d4',
          colorBackground: isDark ? '#1f2937' : '#ffffff',
          colorText: isDark ? '#ffffff' : '#111827'
        },
        elements: {
          avatarBox: {
            width: '2rem',
            height: '2rem',
            border: `2px solid ${isDark ? '#374151' : '#e5e7eb'}`
          },
          userButtonPopoverCard: {
            backgroundColor: isDark ? '#1f2937' : '#ffffff',
            border: `1px solid ${isDark ? '#374151' : '#e5e7eb'}`,
            boxShadow: isDark 
              ? '0 10px 25px rgba(0, 0, 0, 0.3)' 
              : '0 10px 25px rgba(0, 0, 0, 0.1)'
          }
        }
      }}
      afterSignOutUrl="/"
    />
  )
}
