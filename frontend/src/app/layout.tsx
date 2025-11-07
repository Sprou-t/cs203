import type { Metadata } from 'next'
import { Inter } from 'next/font/google'
import './globals.css'
import { AppProviders } from '@/components/app-providers'
import { Header } from '@/components/combined/header'
import { Footer } from '@/components/combined/footer'
import { ChatBot } from '@/components/ui/chatbot'
import { ClerkProvider } from '@clerk/nextjs'

const inter = Inter({ subsets: ['latin'] })

export const metadata: Metadata = {
    title: 'TariffEase - Tariff Calculator',
    description: 'Interactive tariff and duty calculator',
}

export default function RootLayout({
    children,
}: {
    children: React.ReactNode
}) {
    return (
        <ClerkProvider>
            <html lang="en" suppressHydrationWarning>
                <body className={inter.className}>
                    <AppProviders>
                        <div className="min-h-screen flex flex-col">
                            <Header />
                            <main className="flex-1">
                                {children}
                            </main>
                            <Footer />
                        </div>
                        <ChatBot />
                    </AppProviders>
                </body>
            </html>
        </ClerkProvider>
    )
}
