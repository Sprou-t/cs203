'use client'

import Link from 'next/link'
import { Calculator, Zap, Shield, Check, ArrowRight, BarChart3 } from 'lucide-react'
import { useTheme } from 'next-themes'
// TEMPORARY: Clerk disabled for debugging
// import { useUser } from '@clerk/nextjs'
import { useMemo } from 'react'
import { LineShadowText } from "@/components/ui/line-shadow-text"

export default function HomePage() {
    const { resolvedTheme } = useTheme()
    // TEMPORARY: Clerk disabled for debugging
    // const { isSignedIn, isLoaded } = useUser()
    const isSignedIn = false; // Stub for testing
    const isLoaded = true; // Stub for testing
    const isDark = useMemo(() => resolvedTheme === 'dark', [resolvedTheme])
    const canRenderAuth = isLoaded

    const features = [
        {
            icon: Calculator,
            title: 'Accurate Calculations',
            description: 'Get precise tariff calculations using real-time data from official trade APIs and current exchange rates.'
        },
        {
            icon: Zap,
            title: 'Lightning Fast',
            description: 'Calculate complex tariffs and shipping costs in seconds. No more waiting hours for estimates.'
        },
        {
            icon: Shield,
            title: 'Always Secure',
            description: 'Your sensitive trade data is protected with enterprise-grade security and end-to-end encryption.'
        }
    ]

    const benefits = [
        'Real-time HS code lookup and verification',
        'Dynamic shipping cost estimation',
        'Multi-currency support with live exchange rates',
        'Save and manage calculation history',
        'Export results in multiple formats',
    ]

    return (
        <div
            className={`min-h-screen transition-all duration-300 ${isDark ? 'bg-gray-900 text-white' : 'bg-white text-gray-900'
                }`}
        >
            <div className="container mx-auto px-4 py-20 max-w-6xl flex flex-col gap-16">

                {/* Hero Section */}
                <div className="text-center flex flex-col gap-8">
                    <div className="flex flex-col gap-4">
                        <h1
                            className={`font-bold text-4xl md:text-6xl lg:text-7xl leading-tight ${isDark ? 'text-gray-50' : 'text-gray-900'
                                }`}
                        >
                            <span className="text-cyan-500">
                                Tariff<LineShadowText className="italic" shadowColor={isDark ? "#0891b2" : "#06b6d4"}>Ease</LineShadowText>
                            </span>
                        </h1>
                        <p
                            className={`text-lg md:text-xl lg:text-2xl leading-relaxed max-w-4xl mx-auto ${isDark ? 'text-gray-300' : 'text-gray-500'
                                }`}
                        >
                            Calculate import duties, taxes, and shipping costs with precision.
                            Make informed decisions for your international trade operations.
                        </p>
                    </div>

                    {/* Show different buttons based on auth state */}
                    {canRenderAuth && (
                        <div className="flex flex-col sm:flex-row gap-4 justify-center">
                            {isSignedIn ? (
                                <Link
                                    href="/calculator"
                                    className="inline-flex items-center gap-2 justify-center font-semibold text-lg bg-cyan-500 text-white px-8 py-4 rounded-lg transition-all duration-300 hover:bg-cyan-600"
                                >
                                    Start Calculating
                                    <ArrowRight className="w-5 h-5" />
                                </Link>
                            ) : (
                                <>
                                    <Link
                                        href="/sign-up"
                                        className="inline-flex items-center gap-2 justify-center font-semibold text-lg bg-cyan-500 text-white px-8 py-4 rounded-lg transition-all duration-300 hover:bg-cyan-600"
                                    >
                                        Get Started Free
                                    </Link>
                                    <Link
                                        href="/sign-in"
                                        className={`font-semibold text-lg bg-transparent px-8 py-4 rounded-lg border transition-all duration-300 hover:border-cyan-500 hover:text-cyan-500 ${isDark
                                                ? 'border-gray-600 text-gray-300'
                                                : 'border-gray-300 text-gray-500'
                                            }`}
                                    >
                                        Sign In
                                    </Link>
                                </>
                            )}
                        </div>
                    )}

                    {/* Trust Indicators */}
                    <div
                        className={`flex flex-wrap justify-center items-center gap-8 text-sm ${isDark ? 'text-gray-400' : 'text-gray-500'
                            }`}
                    >
                        {[
                            { text: 'Free to use' },
                            { text: 'No credit card required' },
                            { text: 'Instant results' }
                        ].map((item, index) => (
                            <div key={index} className="flex items-center gap-2">
                                <Check className="w-5 h-5 text-emerald-500" />
                                <span>{item.text}</span>
                            </div>
                        ))}
                    </div>
                </div>

                {/* Features Section */}
                <div className="grid grid-cols-1 md:grid-cols-3 gap-8">
                    {features.map((feature, index) => {
                        const IconComponent = feature.icon
                        return (
                            <div
                                key={index}
                                className="text-center flex flex-col gap-4"
                            >
                                <div
                                    className={`w-16 h-16 rounded-2xl flex items-center justify-center mx-auto ${isDark ? 'bg-cyan-500/10' : 'bg-cyan-500/5'
                                        }`}
                                >
                                    <IconComponent className="w-8 h-8 text-cyan-500" />
                                </div>
                                <h3
                                    className={`text-xl font-semibold ${isDark ? 'text-white' : 'text-gray-900'
                                        }`}
                                >
                                    {feature.title}
                                </h3>
                                <p
                                    className={`leading-relaxed ${isDark ? 'text-gray-300' : 'text-gray-500'
                                        }`}
                                >
                                    {feature.description}
                                </p>
                            </div>
                        )
                    })}
                </div>

                {/* Benefits Section */}
                <div
                    className={`rounded-2xl border p-8 lg:p-12 ${isDark ? 'bg-gray-800 border-gray-600' : 'bg-white border-gray-200'
                        }`}
                >
                    <div className="grid grid-cols-1 lg:grid-cols-2 gap-8 items-center">
                        <div className="flex flex-col gap-6">
                            <h2
                                className={`text-3xl font-bold ${isDark ? 'text-white' : 'text-gray-900'
                                    }`}
                            >
                                Everything you need for tariff calculations
                            </h2>
                            <p
                                className={`text-lg ${isDark ? 'text-gray-300' : 'text-gray-500'
                                    }`}
                            >
                                Our comprehensive platform provides all the tools and data you need
                                to make accurate trade cost calculations.
                            </p>
                            <ul className="space-y-3">
                                {benefits.map((benefit, index) => (
                                    <li key={index} className="flex items-start gap-3">
                                        <Check className="w-5 h-5 text-cyan-500 mt-0.5 flex-shrink-0" />
                                        <span className={isDark ? 'text-gray-200' : 'text-gray-700'}>{benefit}</span>
                                    </li>
                                ))}
                            </ul>
                        </div>

                        {/* Ready to Get Started Box */}
                        <div
                            className={`rounded-xl p-8 text-center ${isDark
                                    ? 'bg-gradient-to-br from-cyan-500/10 to-blue-500/10'
                                    : 'bg-gradient-to-br from-cyan-500/5 to-blue-500/5'
                                }`}
                        >
                            <div className="w-16 h-16 bg-cyan-500 rounded-2xl flex items-center justify-center mx-auto mb-6">
                                <BarChart3 className="w-8 h-8 text-white" />
                            </div>

                            <h3
                                className={`text-xl font-semibold mb-2 ${isDark ? 'text-white' : 'text-gray-900'
                                    }`}
                            >
                                Ready to get started?
                            </h3>
                            <p
                                className={`mb-6 ${isDark ? 'text-gray-300' : 'text-gray-500'
                                    }`}
                            >
                                Join thousands of traders who trust TariffEase for their calculations.
                            </p>
                            {!isSignedIn && isLoaded && (
                                <Link
                                    href="/sign-up"
                                    className="font-medium bg-cyan-500 text-white px-6 py-3 rounded-lg transition-all duration-300 hover:bg-cyan-600 inline-block"
                                >
                                    Create Free Account
                                </Link>
                            )}
                        </div>
                    </div>
                </div>

                {/* CTA Section */}
                <div className="text-center rounded-2xl p-8 lg:p-12 text-white bg-gradient-to-br from-cyan-500 to-cyan-600">
                    <h2 className="text-3xl font-bold mb-4">
                        Start calculating tariffs today
                    </h2>
                    <p className="text-xl mb-8 max-w-2xl mx-auto text-white/90">
                        Get accurate, real-time calculations for your international trade operations.
                        No setup fees, no hidden costs.
                    </p>
                    <Link
                        href="/calculator"
                        className="inline-flex items-center gap-2 font-medium bg-white text-cyan-500 px-8 py-3 rounded-lg transition-all duration-300 hover:bg-white/90 hover:-translate-y-0.5"
                    >
                        <span>Open Calculator</span>
                        <ArrowRight className="w-5 h-5" />
                    </Link>
                </div>
            </div>
        </div>
    )
}
