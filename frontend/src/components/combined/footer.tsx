'use client'

import Link from 'next/link'
import { useTheme } from 'next-themes'
import { useEffect, useState } from 'react'
import { Globe, Mail, Github, Twitter } from 'lucide-react'

export function Footer() {
  const { resolvedTheme } = useTheme()
  const [mounted, setMounted] = useState(false)

  useEffect(() => {
    setMounted(true)
  }, [])

  const isDark = mounted ? resolvedTheme === 'dark' : true

  return (
    <footer
      className={`border-t py-16 px-8 mt-20 transition-all duration-300 ${
        isDark ? 'bg-gray-800 border-gray-600' : 'bg-gray-50 border-gray-200'
      }`}
    >
      <div className="container mx-auto max-w-6xl">
        {/* Main Footer Content */}
        <div className="grid grid-cols-1 md:grid-cols-4 gap-12 mb-12">
          {/* Brand Section */}
          <div>
            <div className="text-xl font-bold mb-4 text-cyan-500">
              TariffEase
            </div>
            <p
              className={`leading-relaxed mb-6 transition-colors duration-300 ${
                isDark ? 'text-gray-400' : 'text-gray-500'
              }`}
            >
              The most advanced tariff calculator for global trade professionals. Calculate duties, taxes, and fees with precision.
            </p>
            <div className="flex gap-4">
              {[
                { icon: Twitter, href: '#' },
                { icon: Github, href: '#' },
                { icon: Mail, href: '#' }
              ].map((social, index) => {
                const IconComponent = social.icon
                return (
                  <Link
                    key={index}
                    href={social.href}
                    className={`flex items-center justify-center w-10 h-10 rounded-lg transition-all duration-300 hover:bg-cyan-500 hover:text-white ${
                      isDark ? 'bg-gray-600 text-gray-400' : 'bg-gray-200 text-gray-500'
                    }`}
                  >
                    <IconComponent className="w-4.5 h-4.5" />
                  </Link>
                )
              })}
            </div>
          </div>

          {/* Product Links */}
          <div>
            <h3
              className={`text-lg font-semibold mb-4 transition-colors duration-300 ${
                isDark ? 'text-white' : 'text-gray-900'
              }`}
            >
              Product
            </h3>
            <ul className="space-y-2">
              {['Calculator', 'Dashboard', 'Analytics', 'API Access', 'Mobile App'].map((item) => (
                <li key={item}>
                  <Link
                    href="#"
                    className={`text-sm transition-colors duration-300 hover:text-cyan-500 ${
                      isDark ? 'text-gray-400' : 'text-gray-500'
                    }`}
                  >
                    {item}
                  </Link>
                </li>
              ))}
            </ul>
          </div>

          {/* Resources */}
          <div>
            <h3
              className={`text-lg font-semibold mb-4 transition-colors duration-300 ${
                isDark ? 'text-white' : 'text-gray-900'
              }`}
            >
              Resources
            </h3>
            <ul className="space-y-2">
              {['Documentation', 'Help Center', 'HS Code Database', 'Country Guides', 'Blog'].map((item) => (
                <li key={item}>
                  <Link
                    href="#"
                    className={`text-sm transition-colors duration-300 hover:text-cyan-500 ${
                      isDark ? 'text-gray-400' : 'text-gray-500'
                    }`}
                  >
                    {item}
                  </Link>
                </li>
              ))}
            </ul>
          </div>

          {/* Company */}
          <div>
            <h3
              className={`text-lg font-semibold mb-4 transition-colors duration-300 ${
                isDark ? 'text-white' : 'text-gray-900'
              }`}
            >
              Company
            </h3>
            <ul className="space-y-2">
              {['About Us', 'Careers', 'Contact', 'Privacy Policy', 'Terms of Service'].map((item) => (
                <li key={item}>
                  <Link
                    href="#"
                    className={`text-sm transition-colors duration-300 hover:text-cyan-500 ${
                      isDark ? 'text-gray-400' : 'text-gray-500'
                    }`}
                  >
                    {item}
                  </Link>
                </li>
              ))}
            </ul>
          </div>
        </div>

        {/* Bottom Bar */}
        <div
          className={`border-t pt-8 flex flex-wrap justify-between items-center gap-4 transition-colors duration-300 ${
            isDark ? 'border-gray-600' : 'border-gray-200'
          }`}
        >
          <p
            className={`text-sm transition-colors duration-300 ${
              isDark ? 'text-gray-400' : 'text-gray-500'
            }`}
          >
            © 2025 TariffEase. All rights reserved.
          </p>
          <div
            className={`flex items-center gap-2 text-sm transition-colors duration-300 ${
              isDark ? 'text-gray-400' : 'text-gray-500'
            }`}
          >
            <Globe className="w-4 h-4" />
            Made for global trade
          </div>
        </div>
      </div>
    </footer>
  )
}
