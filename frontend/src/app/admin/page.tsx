"use client";

import Link from "next/link";
import { useTheme } from "next-themes";
import { useState, useEffect } from "react";
import { Database, Globe, FileText, Key, AlertCircle } from "lucide-react";
import { useAuth } from "@clerk/nextjs";
import { useRouter } from "next/navigation";
import { useRole } from "@/features/roles/hooks/useRole";
import { Alert, AlertDescription } from "@/components/ui/alert";
import { Skeleton } from "@/components/ui/skeleton";

export default function AdminDashboard() {
    const { resolvedTheme } = useTheme();
    const { getToken } = useAuth();
    const router = useRouter();
    const { isAdmin, isLoading } = useRole();
    const [copied, setCopied] = useState(false);
    const isDark = resolvedTheme === "dark";

    // Redirect non-admin users to dashboard
    useEffect(() => {
        if (!isLoading && !isAdmin) {
            router.push('/dashboard');
        }
    }, [isAdmin, isLoading, router]);

    // Show loading state while checking permissions
    if (isLoading) {
        return (
            <div className={`min-h-screen transition-all duration-300 ${isDark ? "bg-gray-900" : "bg-white"}`}>
                <div className="container mx-auto px-4 py-8 max-w-6xl space-y-6">
                    <Skeleton className="h-20 w-full" />
                    <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
                        <Skeleton className="h-32 w-full" />
                        <Skeleton className="h-32 w-full" />
                        <Skeleton className="h-32 w-full" />
                        <Skeleton className="h-32 w-full" />
                    </div>
                    <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                        <Skeleton className="h-48 w-full" />
                        <Skeleton className="h-48 w-full" />
                        <Skeleton className="h-48 w-full" />
                    </div>
                </div>
            </div>
        );
    }

    // Show access denied if not admin
    if (!isAdmin) {
        return (
            <div className={`min-h-screen transition-all duration-300 ${isDark ? "bg-gray-900" : "bg-white"}`}>
                <div className="container mx-auto px-4 py-8 max-w-5xl">
                    <Alert variant="destructive">
                        <AlertCircle className="h-4 w-4" />
                        <AlertDescription>
                            You don't have permission to access this page. Redirecting...
                        </AlertDescription>
                    </Alert>
                </div>
            </div>
        );
    }

    const handleGetToken = async () => {
        try {
            const token = await getToken();
            if (token) {
                console.log("JWT Token:", token);
                // Copy to clipboard
                await navigator.clipboard.writeText(token);
                setCopied(true);
                // Reset copied state after 2 seconds
                setTimeout(() => setCopied(false), 2000);
            }
        } catch (error) {
            console.error("Failed to get JWT token:", error);
        }
    };

    const adminSections = [
        {
            icon: Database,
            title: "Tariff Measures",
            description: "View, create, edit, and delete tariff measures",
            href: "/admin/tariff-measures",
            available: true,
            color: "cyan",
        },
        {
            icon: Globe,
            title: "Countries",
            description: "Manage country information and codes",
            href: "/admin/countries",
            available: false,
            color: "emerald",
        },
        {
            icon: FileText,
            title: "HTS Codes",
            description: "Manage Harmonized Tariff Schedule codes",
            href: "/admin/hts-codes",
            available: false,
            color: "purple",
        },
    ];

    const stats = [
        { label: "Total Tariff Measures", value: "107,828", color: "cyan" },
        { label: "Countries", value: "240+", color: "emerald" },
        { label: "HTS Codes", value: "20,000+", color: "purple" },
        { label: "System Status", value: "Active", color: "green" },
    ];

    return (
        <div
            className={`min-h-screen transition-all duration-300 ${isDark ? "bg-gray-900" : "bg-white"}`}
        >
            <div className="container mx-auto px-4 py-8 max-w-6xl">
                {/* Header */}
                <div className="mb-8">
                    <div className="flex items-center justify-between">
                        <div>
                            <h1 className="text-4xl font-bold mb-2 text-cyan-500">
                                Admin Dashboard
                            </h1>
                            <p className={isDark ? "text-gray-400" : "text-gray-500"}>
                                Manage your tariff and trade data
                            </p>
                        </div>
                        <button
                            type="button"
                            onClick={handleGetToken}
                            className={`inline-flex items-center gap-2 px-3 py-2 text-sm font-medium rounded-lg border transition-colors ${isDark
                                    ? "border-gray-600 text-gray-300 hover:border-cyan-500 hover:text-cyan-400 hover:bg-gray-800"
                                    : "border-gray-300 text-gray-600 hover:border-cyan-500 hover:text-cyan-500 hover:bg-gray-50"
                                }`}
                            title="Get JWT Token and Copy to Clipboard"
                        >
                            <Key className="w-4 h-4" />
                            {copied ? "Copied!" : "Get Token"}
                        </button>
                    </div>
                </div>

                {/* Stats Grid */}
                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
                    {stats.map((stat) => (
                        <div
                            key={stat.label}
                            className={`p-6 rounded-lg border ${isDark
                                    ? "bg-gray-800 border-gray-600"
                                    : "bg-white border-gray-200"
                                }`}
                        >
                            <div>
                                <p
                                    className={`text-2xl font-bold ${isDark ? "text-white" : "text-gray-900"}`}
                                >
                                    {stat.value}
                                </p>
                                <p
                                    className={`text-sm ${isDark ? "text-gray-400" : "text-gray-500"}`}
                                >
                                    {stat.label}
                                </p>
                            </div>
                        </div>
                    ))}
                </div>

                {/* Admin Sections */}
                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                    {adminSections.map((section) => {
                        const IconComponent = section.icon;
                        return (
                            <div
                                key={section.title}
                                className={`p-6 rounded-lg border ${isDark
                                        ? "bg-gray-800 border-gray-600"
                                        : "bg-white border-gray-200"
                                    }`}
                            >
                                <div className="mb-4">
                                    <div className="w-12 h-12 rounded-lg flex items-center justify-center bg-cyan-500/10 mb-4">
                                        <IconComponent className="w-6 h-6 text-cyan-500" />
                                    </div>
                                    <h3
                                        className={`text-xl font-semibold ${isDark ? "text-white" : "text-gray-900"}`}
                                    >
                                        {section.title}
                                    </h3>
                                    <p
                                        className={`text-sm mt-2 ${isDark ? "text-gray-400" : "text-gray-500"}`}
                                    >
                                        {section.description}
                                    </p>
                                </div>

                                {section.available ? (
                                    <Link
                                        href={section.href}
                                        className="inline-flex items-center justify-center rounded-lg text-sm font-medium bg-cyan-500 hover:bg-cyan-600 text-white px-4 py-2 transition-colors"
                                    >
                                        Manage {section.title}
                                    </Link>
                                ) : (
                                    <div
                                        className={`inline-flex items-center justify-center rounded-lg text-sm font-medium px-4 py-2 cursor-not-allowed ${isDark
                                                ? "bg-gray-600 text-gray-400"
                                                : "bg-gray-200 text-gray-500"
                                            }`}
                                    >
                                        Coming Soon
                                    </div>
                                )}
                            </div>
                        );
                    })}
                </div>
            </div>
        </div>
    );
}
