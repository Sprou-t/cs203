'use client'

import { useUser } from '@clerk/nextjs'
import { useRouter } from 'next/navigation'
import { useTheme } from 'next-themes'
import { useEffect, useState } from 'react'
import { TrendingUp, Calculator, FileText, Clock, DollarSign, Globe, Package, Users } from 'lucide-react'

export default function Dashboard() {
  const { user, isSignedIn, isLoaded } = useUser()
  const router = useRouter()
  const { resolvedTheme } = useTheme()
  const [mounted, setMounted] = useState(false)

  useEffect(() => {
    setMounted(true)
  }, [])

  useEffect(() => {
    if (isLoaded && !isSignedIn) {
      router.push('/sign-in')
    }
  }, [isLoaded, isSignedIn, router])

  const isDark = mounted ? resolvedTheme === 'dark' : true

  if (!isLoaded || !isSignedIn) {
    return (
      <div 
        className="min-h-screen flex items-center justify-center"
        style={{
          minHeight: '100vh',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          backgroundColor: isDark ? '#111827' : '#ffffff'
        }}
      >
        <div style={{ color: isDark ? '#ffffff' : '#1f2937' }}>Loading...</div>
      </div>
    )
  }

  const stats = [
    {
      icon: Calculator,
      label: 'Total Calculations',
      value: '24',
      change: '+12%',
      trend: 'up'
    },
    {
      icon: DollarSign,
      label: 'Duties Calculated',
      value: '$45,230',
      change: '+8%',
      trend: 'up'
    },
    {
      icon: Globe,
      label: 'Countries',
      value: '12',
      change: '+2',
      trend: 'up'
    },
    {
      icon: Package,
      label: 'Product Types',
      value: '18',
      change: '+5',
      trend: 'up'
    }
  ]

  const recentActivity = [
    {
      action: 'Calculated tariff for Electronic Components',
      time: '2 hours ago',
      amount: '$2,450',
      status: 'completed'
    },
    {
      action: 'Added new product - Textile Materials',
      time: '1 day ago',
      amount: '$1,230',
      status: 'completed'
    },
    {
      action: 'Updated shipping details for Steel Products',
      time: '2 days ago',
      amount: '$5,670',
      status: 'completed'
    },
    {
      action: 'Created calculation template',
      time: '3 days ago',
      amount: null,
      status: 'completed'
    }
  ]

  const quickActions = [
    {
      icon: Calculator,
      title: 'New Calculation',
      description: 'Start a new tariff calculation',
      action: '/calculator'
    },
    {
      icon: FileText,
      title: 'View Reports',
      description: 'Access your calculation reports',
      action: '#'
    },
    {
      icon: Package,
      title: 'Manage Products',
      description: 'Add or edit your product catalog',
      action: '#'
    },
    {
      icon: Globe,
      title: 'Country Settings',
      description: 'Configure trade preferences',
      action: '#'
    }
  ]

  return (
    <div 
      className="min-h-screen"
      style={{
        minHeight: '100vh',
        backgroundColor: isDark ? '#111827' : '#ffffff',
        transition: 'all 0.3s ease'
      }}
    >
      <div className="container mx-auto px-4 py-8" style={{ maxWidth: '1200px', margin: '0 auto', padding: '2rem 1rem' }}>
        {/* Header */}
        <div className="mb-8" style={{ marginBottom: '2rem' }}>
          <h1 
            className="text-4xl font-bold mb-2"
            style={{ fontSize: '2.25rem', fontWeight: 'bold', color: '#06b6d4', marginBottom: '0.5rem' }}
          >
            Welcome back, {user?.firstName || 'User'}!
          </h1>
          <p style={{ color: isDark ? '#9ca3af' : '#6b7280' }}>
            Here's your tariff calculation overview and recent activity
          </p>
        </div>

        {/* Stats Grid */}
        <div 
          className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8"
          style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(250px, 1fr))', gap: '1.5rem', marginBottom: '2rem' }}
        >
          {stats.map((stat, index) => {
            const IconComponent = stat.icon
            return (
              <div 
                key={index}
                className="p-6 rounded-lg border"
                style={{
                  backgroundColor: isDark ? '#1f2937' : '#ffffff',
                  padding: '1.5rem',
                  borderRadius: '0.5rem',
                  border: `1px solid ${isDark ? '#374151' : '#e5e7eb'}`
                }}
              >
                <div className="flex items-center justify-between mb-4" style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '1rem' }}>
                  <div 
                    className="w-12 h-12 rounded-lg flex items-center justify-center"
                    style={{
                      width: '3rem',
                      height: '3rem',
                      backgroundColor: 'rgba(6, 182, 212, 0.1)',
                      borderRadius: '0.5rem',
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'center'
                    }}
                  >
                    <IconComponent style={{ width: '1.5rem', height: '1.5rem', color: '#06b6d4' }} />
                  </div>
                  <div 
                    className="text-sm font-medium"
                    style={{ 
                      fontSize: '0.875rem', 
                      fontWeight: '500',
                      color: stat.trend === 'up' ? '#10b981' : '#f59e0b'
                    }}
                  >
                    {stat.change}
                  </div>
                </div>
                <div>
                  <p 
                    className="text-2xl font-bold"
                    style={{ fontSize: '1.5rem', fontWeight: 'bold', color: isDark ? '#ffffff' : '#1f2937' }}
                  >
                    {stat.value}
                  </p>
                  <p 
                    className="text-sm"
                    style={{ fontSize: '0.875rem', color: isDark ? '#9ca3af' : '#6b7280' }}
                  >
                    {stat.label}
                  </p>
                </div>
              </div>
            )
          })}
        </div>

        {/* Main Content Grid */}
        <div 
          className="grid grid-cols-1 lg:grid-cols-3 gap-8"
          style={{ display: 'grid', gridTemplateColumns: '2fr 1fr', gap: '2rem' }}
        >
          {/* Recent Activity */}
          <div 
            className="lg:col-span-2"
            style={{ gridColumn: 'span 1' }}
          >
            <div 
              className="rounded-lg border"
              style={{
                backgroundColor: isDark ? '#1f2937' : '#ffffff',
                borderRadius: '0.5rem',
                border: `1px solid ${isDark ? '#374151' : '#e5e7eb'}`
              }}
            >
              <div 
                className="p-6 border-b"
                style={{ padding: '1.5rem', borderBottom: `1px solid ${isDark ? '#374151' : '#e5e7eb'}` }}
              >
                <h2 
                  className="text-xl font-semibold"
                  style={{ fontSize: '1.25rem', fontWeight: '600', color: isDark ? '#ffffff' : '#1f2937' }}
                >
                  Recent Activity
                </h2>
              </div>
              <div style={{ padding: '1.5rem' }}>
                <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
                  {recentActivity.map((activity, index) => (
                    <div 
                      key={index}
                      className="flex items-center justify-between p-4 rounded-lg"
                      style={{
                        display: 'flex',
                        alignItems: 'center',
                        justifyContent: 'space-between',
                        padding: '1rem',
                        backgroundColor: isDark ? '#374151' : '#f9fafb',
                        borderRadius: '0.5rem'
                      }}
                    >
                      <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
                        <div 
                          className="w-2 h-2 rounded-full"
                          style={{
                            width: '0.5rem',
                            height: '0.5rem',
                            borderRadius: '50%',
                            backgroundColor: '#10b981'
                          }}
                        />
                        <div>
                          <p 
                            className="font-medium"
                            style={{ fontWeight: '500', color: isDark ? '#ffffff' : '#1f2937' }}
                          >
                            {activity.action}
                          </p>
                          <p 
                            className="text-sm"
                            style={{ fontSize: '0.875rem', color: isDark ? '#9ca3af' : '#6b7280' }}
                          >
                            {activity.time}
                          </p>
                        </div>
                      </div>
                      {activity.amount && (
                        <div 
                          className="font-semibold"
                          style={{ fontWeight: '600', color: '#10b981' }}
                        >
                          {activity.amount}
                        </div>
                      )}
                    </div>
                  ))}
                </div>
              </div>
            </div>
          </div>

          {/* Quick Actions */}
          <div>
            <div 
              className="rounded-lg border"
              style={{
                backgroundColor: isDark ? '#1f2937' : '#ffffff',
                borderRadius: '0.5rem',
                border: `1px solid ${isDark ? '#374151' : '#e5e7eb'}`
              }}
            >
              <div 
                className="p-6 border-b"
                style={{ padding: '1.5rem', borderBottom: `1px solid ${isDark ? '#374151' : '#e5e7eb'}` }}
              >
                <h2 
                  className="text-xl font-semibold"
                  style={{ fontSize: '1.25rem', fontWeight: '600', color: isDark ? '#ffffff' : '#1f2937' }}
                >
                  Quick Actions
                </h2>
              </div>
              <div style={{ padding: '1.5rem' }}>
                <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
                  {quickActions.map((action, index) => {
                    const IconComponent = action.icon
                    return (
                      <button
                        key={index}
                        className="flex items-center gap-3 p-3 rounded-lg w-full text-left transition-colors"
                        style={{
                          display: 'flex',
                          alignItems: 'center',
                          gap: '0.75rem',
                          padding: '0.75rem',
                          borderRadius: '0.5rem',
                          width: '100%',
                          textAlign: 'left',
                          border: 'none',
                          backgroundColor: 'transparent',
                          cursor: 'pointer',
                          transition: 'all 0.3s ease'
                        }}
                        onMouseEnter={(e) => e.currentTarget.style.backgroundColor = isDark ? '#374151' : '#f9fafb'}
                        onMouseLeave={(e) => e.currentTarget.style.backgroundColor = 'transparent'}
                      >
                        <div 
                          className="w-10 h-10 rounded-lg flex items-center justify-center"
                          style={{
                            width: '2.5rem',
                            height: '2.5rem',
                            backgroundColor: 'rgba(6, 182, 212, 0.1)',
                            borderRadius: '0.5rem',
                            display: 'flex',
                            alignItems: 'center',
                            justifyContent: 'center'
                          }}
                        >
                          <IconComponent style={{ width: '1.25rem', height: '1.25rem', color: '#06b6d4' }} />
                        </div>
                        <div>
                          <p 
                            className="font-medium"
                            style={{ fontWeight: '500', color: isDark ? '#ffffff' : '#1f2937' }}
                          >
                            {action.title}
                          </p>
                          <p 
                            className="text-sm"
                            style={{ fontSize: '0.875rem', color: isDark ? '#9ca3af' : '#6b7280' }}
                          >
                            {action.description}
                          </p>
                        </div>
                      </button>
                    )
                  })}
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}
