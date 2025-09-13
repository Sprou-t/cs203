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
      className="border-t py-16 px-8 mt-20 transition-all"
      style={{
        backgroundColor: isDark ? '#1f2937' : '#f9fafb',
        borderTop: `1px solid ${isDark ? '#374151' : '#e5e7eb'}`,
        padding: '4rem 2rem',
        marginTop: '5rem',
        transition: 'all 0.3s ease'
      }}
    >
      <div 
        className="container mx-auto"
        style={{ maxWidth: '1200px', margin: '0 auto' }}
      >
        {/* Main Footer Content */}
        <div 
          className="grid grid-cols-1 md:grid-cols-4 gap-12 mb-12"
          style={{ 
            display: 'grid', 
            gridTemplateColumns: 'repeat(auto-fit, minmax(250px, 1fr))', 
            gap: '3rem', 
            marginBottom: '3rem' 
          }}
        >
          {/* Brand Section */}
          <div>
            <div 
              className="text-xl font-bold mb-4"
              style={{ fontSize: '1.25rem', fontWeight: 'bold', color: '#06b6d4', marginBottom: '1rem' }}
            >
              TariffEase
            </div>
            <p 
              className="leading-relaxed mb-6 transition-colors"
              style={{ 
                color: isDark ? '#9ca3af' : '#6b7280', 
                lineHeight: '1.75', 
                marginBottom: '1.5rem',
                transition: 'color 0.3s ease'
              }}
            >
              The most advanced tariff calculator for global trade professionals. Calculate duties, taxes, and fees with precision.
            </p>
            <div 
              className="flex gap-4"
              style={{ display: 'flex', gap: '1rem' }}
            >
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
                    className="flex items-center justify-center rounded-lg transition-all"
                    style={{
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'center',
                      width: '2.5rem',
                      height: '2.5rem',
                      borderRadius: '0.5rem',
                      backgroundColor: isDark ? '#374151' : '#e5e7eb',
                      color: isDark ? '#9ca3af' : '#6b7280',
                      textDecoration: 'none',
                      transition: 'all 0.3s ease'
                    }}
                    onMouseEnter={(e) => {
                      e.currentTarget.style.backgroundColor = '#06b6d4'
                      e.currentTarget.style.color = '#ffffff'
                    }}
                    onMouseLeave={(e) => {
                      e.currentTarget.style.backgroundColor = isDark ? '#374151' : '#e5e7eb'
                      e.currentTarget.style.color = isDark ? '#9ca3af' : '#6b7280'
                    }}
                  >
                    <IconComponent style={{ width: '1.125rem', height: '1.125rem' }} />
                  </Link>
                )
              })}
            </div>
          </div>

          {/* Product Links */}
          <div>
            <h3 
              className="text-lg font-semibold mb-4 transition-colors"
              style={{ 
                fontSize: '1.125rem', 
                fontWeight: '600', 
                color: isDark ? '#ffffff' : '#1f2937', 
                marginBottom: '1rem',
                transition: 'color 0.3s ease'
              }}
            >
              Product
            </h3>
            <ul style={{ listStyle: 'none', padding: 0, margin: 0, display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
              {['Calculator', 'Dashboard', 'Analytics', 'API Access', 'Mobile App'].map((item) => (
                <li key={item}>
                  <Link 
                    href="#" 
                    className="text-sm transition-colors"
                    style={{ 
                      color: isDark ? '#9ca3af' : '#6b7280', 
                      textDecoration: 'none', 
                      fontSize: '0.875rem',
                      transition: 'color 0.3s ease'
                    }}
                    onMouseEnter={(e) => e.currentTarget.style.color = '#06b6d4'}
                    onMouseLeave={(e) => e.currentTarget.style.color = isDark ? '#9ca3af' : '#6b7280'}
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
              className="text-lg font-semibold mb-4 transition-colors"
              style={{ 
                fontSize: '1.125rem', 
                fontWeight: '600', 
                color: isDark ? '#ffffff' : '#1f2937', 
                marginBottom: '1rem',
                transition: 'color 0.3s ease'
              }}
            >
              Resources
            </h3>
            <ul style={{ listStyle: 'none', padding: 0, margin: 0, display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
              {['Documentation', 'Help Center', 'HS Code Database', 'Country Guides', 'Blog'].map((item) => (
                <li key={item}>
                  <Link 
                    href="#" 
                    className="text-sm transition-colors"
                    style={{ 
                      color: isDark ? '#9ca3af' : '#6b7280', 
                      textDecoration: 'none', 
                      fontSize: '0.875rem',
                      transition: 'color 0.3s ease'
                    }}
                    onMouseEnter={(e) => e.currentTarget.style.color = '#06b6d4'}
                    onMouseLeave={(e) => e.currentTarget.style.color = isDark ? '#9ca3af' : '#6b7280'}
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
              className="text-lg font-semibold mb-4 transition-colors"
              style={{ 
                fontSize: '1.125rem', 
                fontWeight: '600', 
                color: isDark ? '#ffffff' : '#1f2937', 
                marginBottom: '1rem',
                transition: 'color 0.3s ease'
              }}
            >
              Company
            </h3>
            <ul style={{ listStyle: 'none', padding: 0, margin: 0, display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
              {['About Us', 'Careers', 'Contact', 'Privacy Policy', 'Terms of Service'].map((item) => (
                <li key={item}>
                  <Link 
                    href="#" 
                    className="text-sm transition-colors"
                    style={{ 
                      color: isDark ? '#9ca3af' : '#6b7280', 
                      textDecoration: 'none', 
                      fontSize: '0.875rem',
                      transition: 'color 0.3s ease'
                    }}
                    onMouseEnter={(e) => e.currentTarget.style.color = '#06b6d4'}
                    onMouseLeave={(e) => e.currentTarget.style.color = isDark ? '#9ca3af' : '#6b7280'}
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
          className="border-t pt-8 flex flex-wrap justify-between items-center gap-4 transition-colors"
          style={{
            borderTop: `1px solid ${isDark ? '#374151' : '#e5e7eb'}`,
            paddingTop: '2rem',
            display: 'flex',
            justifyContent: 'space-between',
            alignItems: 'center',
            flexWrap: 'wrap',
            gap: '1rem',
            transition: 'border-color 0.3s ease'
          }}
        >
          <p 
            className="text-sm transition-colors"
            style={{
              color: isDark ? '#9ca3af' : '#6b7280',
              fontSize: '0.875rem',
              margin: 0,
              transition: 'color 0.3s ease'
            }}
          >
            © 2025 TariffEase. All rights reserved.
          </p>
          <div 
            className="flex items-center gap-2 text-sm transition-colors"
            style={{
              display: 'flex',
              alignItems: 'center',
              gap: '0.5rem',
              color: isDark ? '#9ca3af' : '#6b7280',
              fontSize: '0.875rem',
              transition: 'color 0.3s ease'
            }}
          >
            <Globe style={{ width: '1rem', height: '1rem' }} />
            Made for global trade
          </div>
        </div>
      </div>
    </footer>
  )
}
