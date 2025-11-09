'use client'

import Link from 'next/link'
import { Globe, Mail, Github, Twitter } from 'lucide-react'

export function Footer() {
    return (
        <footer className="border-t py-16 px-8  transition-all duration-300 bg-gray-50 dark:bg-gray-800 border-gray-200 dark:border-gray-600">
            <div className="container mx-auto max-w-6xl">
                {/* Main Footer Content */}
                <div className="grid grid-cols-1 md:grid-cols-4 gap-12 mb-12">
                    {/* Brand Section */}
                    <div>
                        <div className="text-xl font-bold mb-4 text-cyan-500">
                            TariffEase
                        </div>
                        <p className="leading-relaxed mb-6 transition-colors duration-300 text-gray-500 dark:text-gray-400">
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
                                        className="flex items-center justify-center w-10 h-10 rounded-lg transition-all duration-300 hover:bg-cyan-500 hover:text-white bg-gray-200 dark:bg-gray-600 text-gray-500 dark:text-gray-400"
                                    >
                                        <IconComponent className="w-4.5 h-4.5" />
                                    </Link>
                                )
                            })}
                        </div>
                    </div>

                    {/* Navigation Links */}
                    <div>
                        <h3 className="text-lg font-semibold mb-4 transition-colors duration-300 text-gray-900 dark:text-white">
                            Navigation
                        </h3>
                        <ul className="space-y-2">
                            {[
                                { name: 'Home', href: '/' },
                                { name: 'Calculator', href: '/calculator' },
                                { name: 'Dashboard', href: '/dashboard' },
                                { name: 'News', href: '/newsroom' },
                                { name: 'Admin', href: '/admin' }
                            ].map((item) => (
                                <li key={item.name}>
                                    <Link
                                        href={item.href}
                                        className="text-sm transition-colors duration-300 hover:text-cyan-500 text-gray-500 dark:text-gray-400"
                                    >
                                        {item.name}
                                    </Link>
                                </li>
                            ))}
                        </ul>
                    </div>

                    {/* Resources */}
                    <div>
                        <h3 className="text-lg font-semibold mb-4 transition-colors duration-300 text-gray-900 dark:text-white">
                            Resources
                        </h3>
                        <ul className="space-y-2">
                            {[
                                { name: 'Documentation', href: '#' },
                                { name: 'Help Center', href: '#' },
                                { name: 'HS Code Database', href: '#' },
                                { name: 'Country Guides', href: '#' },
                                { name: 'Blog', href: '#' }
                            ].map((item) => (
                                <li key={item.name}>
                                    <Link
                                        href={item.href}
                                        className="text-sm transition-colors duration-300 hover:text-cyan-500 text-gray-500 dark:text-gray-400"
                                    >
                                        {item.name}
                                    </Link>
                                </li>
                            ))}
                        </ul>
                    </div>

                    {/* Company */}
                    <div>
                        <h3 className="text-lg font-semibold mb-4 transition-colors duration-300 text-gray-900 dark:text-white">
                            Company
                        </h3>
                        <ul className="space-y-2">
                            {[
                                { name: 'About Us', href: '#' },
                                { name: 'Careers', href: '#' },
                                { name: 'Contact', href: '#' },
                                { name: 'Privacy Policy', href: '#' },
                                { name: 'Terms of Service', href: '#' }
                            ].map((item) => (
                                <li key={item.name}>
                                    <Link
                                        href={item.href}
                                        className="text-sm transition-colors duration-300 hover:text-cyan-500 text-gray-500 dark:text-gray-400"
                                    >
                                        {item.name}
                                    </Link>
                                </li>
                            ))}
                        </ul>
                    </div>
                </div>

                {/* Bottom Bar */}
                <div className="border-t pt-8 flex flex-wrap justify-between items-center gap-4 transition-colors duration-300 border-gray-200 dark:border-gray-600">
                    <p className="text-sm transition-colors duration-300 text-gray-500 dark:text-gray-400">
                        © 2025 TariffEase. All rights reserved.
                    </p>
                    <div className="flex items-center gap-2 text-sm transition-colors duration-300 text-gray-500 dark:text-gray-400">
                        <Globe className="w-4 h-4" />
                        Made for global trade
                    </div>
                </div>
            </div>
        </footer>
    )
}
