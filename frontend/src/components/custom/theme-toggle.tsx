"use client"

import { Moon, Sun } from "lucide-react"
import { useTheme } from "next-themes"
import { useEffect, useState } from "react"

export function ThemeToggle() {
  const { setTheme, resolvedTheme } = useTheme()
  const [mounted, setMounted] = useState(false)

  // Wait until mounted to avoid hydration mismatch
  useEffect(() => {
    setMounted(true)
  }, [])

  // Return placeholder while mounting
  if (!mounted) {
    return (
      <div className="inline-flex items-center justify-center w-10 h-10 rounded-md border border-gray-300 bg-gray-50">
        <div className="h-4 w-4" />
      </div>
    )
  }

  const isDark = resolvedTheme === 'dark'

  return (
    <button
      onClick={() => setTheme(isDark ? 'light' : 'dark')}
      className={`inline-flex items-center justify-center w-10 h-10 rounded-md border transition-all duration-300 ${
        isDark
          ? 'border-gray-600 bg-gray-800 hover:bg-gray-600'
          : 'border-gray-300 bg-gray-50 hover:bg-gray-100'
      }`}
      aria-label="Toggle theme"
    >
      {isDark ? (
        <Sun className="h-4 w-4 text-gray-300" />
      ) : (
        <Moon className="h-4 w-4 text-gray-600" />
      )}
    </button>
  )
}
