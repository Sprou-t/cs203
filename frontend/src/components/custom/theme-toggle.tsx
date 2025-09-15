"use client"

import { Moon, Sun } from "lucide-react"
import { useTheme } from "next-themes"
import { useEffect, useState } from "react"

export function ThemeToggle() {
  const { setTheme, resolvedTheme } = useTheme()
  const [mounted, setMounted] = useState(false)

  useEffect(() => {
    setMounted(true)
  }, [])

  // Don't render anything until mounted to avoid hydration mismatch
  if (!mounted) {
    return (
      <div 
        className="w-10 h-10 rounded-md border bg-gray-800"
        style={{
          display: 'inline-flex',
          alignItems: 'center',
          justifyContent: 'center',
          width: '2.5rem',
          height: '2.5rem',
          borderRadius: '0.375rem',
          border: '1px solid #374151',
          backgroundColor: '#1f2937'
        }}
      />
    )
  }

  const isDark = resolvedTheme === 'dark'

  return (
    <button
      onClick={() => setTheme(isDark ? 'light' : 'dark')}
      className="inline-flex items-center justify-center rounded-md border transition-colors"
      style={{
        display: 'inline-flex',
        alignItems: 'center',
        justifyContent: 'center',
        width: '2.5rem',
        height: '2.5rem',
        borderRadius: '0.375rem',
        border: `1px solid ${isDark ? '#374151' : '#d1d5db'}`,
        backgroundColor: isDark ? '#1f2937' : '#f9fafb',
        transition: 'all 0.3s ease'
      }}
      onMouseEnter={(e) => e.currentTarget.style.backgroundColor = isDark ? '#374151' : '#f3f4f6'}
      onMouseLeave={(e) => e.currentTarget.style.backgroundColor = isDark ? '#1f2937' : '#f9fafb'}
    >
      {isDark ? (
        <Sun className="h-4 w-4" style={{ width: '1rem', height: '1rem', color: '#d1d5db' }} />
      ) : (
        <Moon className="h-4 w-4" style={{ width: '1rem', height: '1rem', color: '#374151' }} />
      )}
    </button>
  )
}
