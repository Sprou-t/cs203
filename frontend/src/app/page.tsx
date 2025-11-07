'use client'

import Link from 'next/link'
import { Calculator, Zap, Shield, Check, ArrowRight, BarChart3 } from 'lucide-react'
import { useTheme } from 'next-themes'
import { useUser } from '@clerk/nextjs'
import { LineShadowText } from "@/components/ui/line-shadow-text"

export default function HomePage() {
    const { resolvedTheme } = useTheme()
    const { isSignedIn, isLoaded } = useUser()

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
        <div className="min-h-screen transition-all duration-300 bg-white dark:bg-gray-900 text-gray-900 dark:text-white">
            <div className="container mx-auto px-4 py-20">
                {/* Hero Section */}
                <div className="text-center space-y-8 mb-20">
                    <div className="flex flex-col items-center space-y-6">
                        <h1 className="font-bold text-4xl md:text-6xl lg:text-7xl leading-tight text-gray-900 dark:text-gray-50">
                            <span className="text-cyan-500">Tariff<LineShadowText className="italic" shadowColor="#0891b2">Ease</LineShadowText></span>
                        </h1>
                        <p className="text-lg md:text-xl lg:text-2xl leading-relaxed max-w-4xl mx-auto text-gray-500 dark:text-gray-300">
                            Calculate import duties, taxes, and shipping costs with precision. Make informed decisions for your international trade operations.
                        </p>
                        <div className="flex flex-wrap justify-center items-center gap-8 text-sm text-gray-500 dark:text-gray-400">
                            <div className="flex items-center gap-2">
                                <Check className="w-5 h-5 text-cyan-500" />
                                <span>200+ Countries</span>
                            </div>
                            <div className="flex items-center gap-2">
                                <Check className="w-5 h-5 text-cyan-500" />
                                <span>Real-time Data</span>
                            </div>
                            <div className="flex items-center gap-2">
                                <Check className="w-5 h-5 text-cyan-500" />
                                <span>Instant Results</span>
                            </div>
                        </div>
                    </div>
                </div>

                {/* Features Grid */}
                <div className="grid grid-cols-1 md:grid-cols-3 gap-8 mb-20">
                    {features.map((feature) => (
                        <div key={feature.title} className="text-center p-8 rounded-xl transition-all duration-300 hover:shadow-xl bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700">
                            <div className="w-16 h-16 rounded-2xl flex items-center justify-center mx-auto mb-4 bg-cyan-500/10 dark:bg-cyan-500/20">
                                <feature.icon className="w-8 h-8 text-cyan-500" />
                            </div>
                            <h3 className="text-xl font-semibold mb-3 text-gray-900 dark:text-white">
                                {feature.title}
                            </h3>
                            <p className="leading-relaxed text-gray-500 dark:text-gray-300">
                                {feature.description}
                            </p>
                        </div>
                    ))}
                </div>

                {/* CTA Section */}
                <div className="rounded-2xl border p-8 lg:p-12 bg-white dark:bg-gray-800 border-gray-200 dark:border-gray-600">
                    <div className="grid grid-cols-1 lg:grid-cols-2 gap-12 items-center">
                        <div className="flex flex-col gap-6">
                            <h2 className="text-3xl font-bold text-gray-900 dark:text-white">
                                Everything you need for tariff calculations
                            </h2>
                            <p className="text-lg text-gray-500 dark:text-gray-300">
                                Our comprehensive platform provides all the tools and data you need to make accurate trade cost calculations.
                            </p>
                            <ul className="space-y-3">
                                {benefits.map((benefit) => (
                                    <li key={benefit} className="flex items-start gap-3">
                                        <Check className="w-5 h-5 text-cyan-500 mt-0.5 flex-shrink-0" />
                                        <span className="text-gray-700 dark:text-gray-200">{benefit}</span>
                                    </li>
                                ))}
                            </ul>
                        </div>

                        <div className="rounded-xl p-8 text-center bg-gradient-to-br from-cyan-500/10 to-blue-500/10 dark:from-cyan-500/10 dark:to-blue-500/10">
                            <BarChart3 className="w-16 h-16 mx-auto mb-4 text-cyan-500" />
                            <h3 className="text-xl font-semibold mb-2 text-gray-900 dark:text-white">
                                Ready to get started?
                            </h3>
                            <p className="mb-6 text-gray-500 dark:text-gray-300">
                                Join thousands of traders who trust TariffEase for their calculations.
                            </p>
                            {!isSignedIn && isLoaded && (
                                <Link
                                    href="/sign-up"
                                    className="inline-flex items-center gap-2 px-8 py-4 rounded-lg font-semibold transition-all duration-300 bg-cyan-500 text-white hover:bg-cyan-600 shadow-lg hover:shadow-xl"
                                >
                                    Create Free Account
                                    <ArrowRight className="w-5 h-5" />
                                </Link>
                            )}
                        </div>
                    </div>
                </div>

                {/* Bottom CTA */}
                <div className="mt-20 text-center space-y-6">
                    <h2 className="text-3xl font-bold text-gray-900 dark:text-white">
                        Start Calculating Now
                    </h2>
                    <p className="text-lg text-gray-500 dark:text-gray-300 max-w-2xl mx-auto">
                        Get accurate, real-time calculations for your international trade operations. No setup fees, no hidden costs.
                    </p>
                    <Link
                        href="/calculator"
                        className="inline-flex items-center gap-2 px-8 py-4 rounded-lg font-semibold transition-all duration-300 bg-cyan-500 text-white hover:bg-cyan-600 shadow-lg hover:shadow-xl"
                    >
                        Open Calculator
                        <ArrowRight className="w-5 h-5" />
                    </Link>
                </div>
            </div>
        </div>
    )
}
