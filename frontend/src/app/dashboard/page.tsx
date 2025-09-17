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
        className={`min-h-screen flex items-center justify-center ${
          isDark ? 'bg-gray-900' : 'bg-white'
        }`}
      >
        <div className={isDark ? 'text-white' : 'text-gray-900'}>Loading...</div>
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
      className={`min-h-screen transition-all duration-300 ${
        isDark ? 'bg-gray-900' : 'bg-white'
      }`}
    >
      <div className="container mx-auto px-4 py-8 max-w-6xl">
        {/* Header */}
        <div className="mb-8">
          <h1 className="text-4xl font-bold mb-2 text-cyan-500">
            Welcome back, {user?.firstName || 'User'}!
          </h1>
          <p className={isDark ? 'text-gray-400' : 'text-gray-500'}>
            Here's your tariff calculation overview and recent activity
          </p>
        </div>

        {/* Stats Grid */}
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
          {stats.map((stat, index) => {
            const IconComponent = stat.icon
            return (
              <div
                key={index}
                className={`p-6 rounded-lg border ${
                  isDark ? 'bg-gray-800 border-gray-600' : 'bg-white border-gray-200'
                }`}
              >
                <div className="flex items-center justify-between mb-4">
                  <div className="w-12 h-12 rounded-lg flex items-center justify-center bg-cyan-500/10">
                    <IconComponent className="w-6 h-6 text-cyan-500" />
                  </div>
                  <div
                    className={`text-sm font-medium ${
                      stat.trend === 'up' ? 'text-emerald-500' : 'text-amber-500'
                    }`}
                  >
                    {stat.change}
                  </div>
                </div>
                <div>
                  <p
                    className={`text-2xl font-bold ${
                      isDark ? 'text-white' : 'text-gray-900'
                    }`}
                  >
                    {stat.value}
                  </p>
                  <p
                    className={`text-sm ${
                      isDark ? 'text-gray-400' : 'text-gray-500'
                    }`}
                  >
                    {stat.label}
                  </p>
                </div>
              </div>
            )
          })}
        </div>

        {/* Main Content Grid */}
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8 lg:grid-cols-[2fr_1fr]">
          {/* Recent Activity */}
          <div className="lg:col-span-1">
            <div
              className={`rounded-lg border ${
                isDark ? 'bg-gray-800 border-gray-600' : 'bg-white border-gray-200'
              }`}
            >
              <div
                className={`p-6 border-b ${
                  isDark ? 'border-gray-600' : 'border-gray-200'
                }`}
              >
                <h2
                  className={`text-xl font-semibold ${
                    isDark ? 'text-white' : 'text-gray-900'
                  }`}
                >
                  Recent Activity
                </h2>
              </div>
              <div className="p-6">
                <div className="flex flex-col gap-4">
                  {recentActivity.map((activity, index) => (
                    <div
                      key={index}
                      className={`flex items-center justify-between p-4 rounded-lg ${
                        isDark ? 'bg-gray-600' : 'bg-gray-50'
                      }`}
                    >
                      <div className="flex items-center gap-3">
                        <div className="w-2 h-2 rounded-full bg-emerald-500" />
                        <div>
                          <p
                            className={`font-medium ${
                              isDark ? 'text-white' : 'text-gray-900'
                            }`}
                          >
                            {activity.action}
                          </p>
                          <p
                            className={`text-sm ${
                              isDark ? 'text-gray-400' : 'text-gray-500'
                            }`}
                          >
                            {activity.time}
                          </p>
                        </div>
                      </div>
                      {activity.amount && (
                        <div className="font-semibold text-emerald-500">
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
              className={`rounded-lg border ${
                isDark ? 'bg-gray-800 border-gray-600' : 'bg-white border-gray-200'
              }`}
            >
              <div
                className={`p-6 border-b ${
                  isDark ? 'border-gray-600' : 'border-gray-200'
                }`}
              >
                <h2
                  className={`text-xl font-semibold ${
                    isDark ? 'text-white' : 'text-gray-900'
                  }`}
                >
                  Quick Actions
                </h2>
              </div>
              <div className="p-6">
                <div className="flex flex-col gap-3">
                  {quickActions.map((action, index) => {
                    const IconComponent = action.icon
                    return (
                      <button
                        key={index}
                        className={`flex items-center gap-3 p-3 rounded-lg w-full text-left transition-all duration-300 border-none bg-transparent cursor-pointer hover:${isDark ? 'bg-gray-600' : 'bg-gray-50'}`}
                      >
                        <div className="w-10 h-10 rounded-lg flex items-center justify-center bg-cyan-500/10">
                          <IconComponent className="w-5 h-5 text-cyan-500" />
                        </div>
                        <div>
                          <p
                            className={`font-medium ${
                              isDark ? 'text-white' : 'text-gray-900'
                            }`}
                          >
                            {action.title}
                          </p>
                          <p
                            className={`text-sm ${
                              isDark ? 'text-gray-400' : 'text-gray-500'
                            }`}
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
