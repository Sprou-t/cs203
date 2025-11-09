"use client";

import { useUser } from "@clerk/nextjs";
import { useTheme } from "next-themes";
import { useMemo, useEffect, useState } from "react";
import {
    TrendingUp,
    Calculator,
    FileText,
    Clock,
    DollarSign,
    Globe,
    Package,
    Users,
    Loader2,
} from "lucide-react";
import { useProductCountQuery, useCalculationStatsQuery } from "@/lib/api-hooks";
import { ApplyForRoleButton } from "@/features/roles/components/ApplyForRoleButton";

export default function Dashboard() {
    const { user, isLoaded } = useUser();
    const { resolvedTheme } = useTheme();
    const isDark = useMemo(() => resolvedTheme === "dark", [resolvedTheme]);
    const [isMounted, setIsMounted] = useState(false);

    // Fetch data from backend
    const { data: productCount, isLoading: isLoadingProductCount } = useProductCountQuery();
    const { data: statsData, isLoading: isLoadingStats } = useCalculationStatsQuery();

    useEffect(() => {
        setIsMounted(true);
    }, []);

    // Helper function to format percentage change
    const formatPercentageChange = (percent: number | null | undefined): string => {
        if (percent === null || percent === undefined) {
            return "New";  // Indicates this is new data with no previous period
        }
        const sign = percent >= 0 ? "+" : "";
        return `${sign}${percent.toFixed(1)}%`;
    };

    // Helper function to determine trend direction
    const getTrend = (percent: number | null | undefined): "up" | "down" => {
        if (percent === null || percent === undefined || percent >= 0) {
            return "up";
        }
        return "down";
    };

    // Memoize stats to prevent hydration mismatch
    const stats = useMemo(() => [
        {
            icon: Calculator,
            label: "Total Calculations",
            value: isLoadingStats ? "..." : String(statsData?.totalCalculations ?? 0),
            change: formatPercentageChange(statsData?.calculationsChangePercent),
            trend: getTrend(statsData?.calculationsChangePercent),
        },
        {
            icon: DollarSign,
            label: "Duties Calculated",
            value: isLoadingStats
                ? "..."
                : `$${(statsData?.totalDutiesCalculated ?? 0).toLocaleString("en-US", {
                    minimumFractionDigits: 2,
                    maximumFractionDigits: 2,
                })}`,
            change: formatPercentageChange(statsData?.dutiesChangePercent),
            trend: getTrend(statsData?.dutiesChangePercent),
        },
        {
            icon: Globe,
            label: "Countries",
            value: isLoadingStats ? "..." : String(statsData?.uniqueCountriesCount ?? 0),
            change: formatPercentageChange(statsData?.countriesChangePercent),
            trend: getTrend(statsData?.countriesChangePercent),
        },
        {
            icon: Package,
            label: "Product Types",
            value: !isMounted || isLoadingProductCount ? "..." : String(productCount ?? 0),
            change: !isMounted || !productCount || productCount === 0 ? "New" : `+${productCount}`,
            trend: "up",
        },
    ], [isMounted, isLoadingProductCount, productCount, isLoadingStats, statsData]);

    // Use real data from backend or fallback to empty array
    const recentActivity = useMemo(() => {
        if (!statsData?.recentActivity) return [];
        return statsData.recentActivity;
    }, [statsData]);

    const quickActions = [
        {
            icon: Calculator,
            title: "New Calculation",
            description: "Start a new tariff calculation",
            action: "/calculator",
        },
        {
            icon: FileText,
            title: "View History",
            description: "Access your saved calculations",
            action: "/history",
        },
        {
            icon: Package,
            title: "Manage Products",
            description: "Add or edit your product catalog",
            action: "/products",
        },
    ];

    return (
        <div
            className={`min-h-screen transition-all duration-300 ${isDark ? "bg-gray-900" : "bg-white"
                }`}
        >
            <div className="container mx-auto px-4 py-8 max-w-6xl">
                {/* Header */}
                <div className="mb-8 flex items-start justify-between">
                    <div>
                        <h1 className="text-4xl font-bold mb-2 text-cyan-500">
                            Welcome back, {user?.firstName || "User"}!
                        </h1>
                        <p className={isDark ? "text-gray-400" : "text-gray-500"}>
                            Here's your tariff calculation overview and recent activity
                        </p>
                    </div>
                    <ApplyForRoleButton />
                </div>

                {/* Stats Grid */}
                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
                    {stats.map((stat) => {
                        const IconComponent = stat.icon;
                        return (
                            <div
                                key={stat.label}
                                className={`p-6 rounded-lg border ${isDark
                                    ? "bg-gray-800 border-gray-600"
                                    : "bg-white border-gray-200"
                                    }`}
                            >
                                <div className="flex items-center justify-between mb-4">
                                    <div className="w-12 h-12 rounded-lg flex items-center justify-center bg-cyan-500/10">
                                        <IconComponent className="w-6 h-6 text-cyan-500" />
                                    </div>
                                    {stat.value !== "..." && (
                                        <div
                                            className={`text-sm font-medium ${stat.trend === "up"
                                                ? "text-emerald-500"
                                                : "text-amber-500"
                                                }`}
                                        >
                                            {stat.change}
                                        </div>
                                    )}
                                </div>
                                <div>
                                    <p
                                        className={`text-2xl font-bold ${isDark ? "text-white" : "text-gray-900"
                                            }`}
                                    >
                                        {stat.value}
                                    </p>
                                    <p
                                        className={`text-sm ${isDark ? "text-gray-400" : "text-gray-500"
                                            }`}
                                    >
                                        {stat.label}
                                    </p>
                                </div>
                            </div>
                        );
                    })}
                </div>

                {/* Main Content Grid */}
                <div className="grid grid-cols-1 gap-8 lg:grid-cols-[2fr_1fr]">
                    {/* Recent Activity */}
                    <div className="lg:col-span-1">
                        <div
                            className={`rounded-lg border ${isDark
                                ? "bg-gray-800 border-gray-600"
                                : "bg-white border-gray-200"
                                }`}
                        >
                            <div
                                className={`p-6 border-b ${isDark ? "border-gray-600" : "border-gray-200"
                                    }`}
                            >
                                <h2
                                    className={`text-xl font-semibold ${isDark ? "text-white" : "text-gray-900"
                                        }`}
                                >
                                    Recent Activity
                                </h2>
                            </div>
                            <div className="p-6">
                                {isLoadingStats ? (
                                    <div className="flex items-center justify-center py-8">
                                        <Loader2 className="w-8 h-8 animate-spin text-cyan-500" />
                                    </div>
                                ) : recentActivity.length === 0 ? (
                                    <div className="text-center py-8">
                                        <p className={isDark ? "text-gray-400" : "text-gray-500"}>
                                            No recent activity yet. Start by creating your first calculation!
                                        </p>
                                    </div>
                                ) : (
                                    <div className="flex flex-col gap-4">
                                        {recentActivity.map((activity, index) => (
                                            <div
                                                key={activity.id || index}
                                                className={`flex items-center justify-between p-4 rounded-lg ${isDark ? "bg-gray-600" : "bg-gray-50"
                                                    }`}
                                            >
                                                <div className="flex items-center gap-3">
                                                    <div
                                                        className={`w-2 h-2 rounded-full ${activity.status === "completed"
                                                            ? "bg-emerald-500"
                                                            : "bg-amber-500"
                                                            }`}
                                                    />
                                                    <div>
                                                        <p
                                                            className={`font-medium ${isDark ? "text-white" : "text-gray-900"
                                                                }`}
                                                        >
                                                            {activity.action}
                                                        </p>
                                                        <p
                                                            className={`text-sm ${isDark ? "text-gray-400" : "text-gray-500"
                                                                }`}
                                                        >
                                                            {activity.timeAgo}
                                                        </p>
                                                    </div>
                                                </div>
                                                {activity.amount > 0 && (
                                                    <div className="font-semibold text-emerald-500">
                                                        ${activity.amount.toLocaleString("en-US", {
                                                            minimumFractionDigits: 2,
                                                            maximumFractionDigits: 2,
                                                        })}
                                                    </div>
                                                )}
                                            </div>
                                        ))}
                                    </div>
                                )}
                            </div>
                        </div>
                    </div>

                    {/* Quick Actions */}
                    <div>
                        <div
                            className={`rounded-lg border ${isDark
                                ? "bg-gray-800 border-gray-600"
                                : "bg-white border-gray-200"
                                }`}
                        >
                            <div
                                className={`p-6 border-b ${isDark ? "border-gray-600" : "border-gray-200"
                                    }`}
                            >
                                <h2
                                    className={`text-xl font-semibold ${isDark ? "text-white" : "text-gray-900"
                                        }`}
                                >
                                    Quick Actions
                                </h2>
                            </div>
                            <div className="p-6">
                                <div className="flex flex-col gap-3">
                                    {quickActions.map((action) => {
                                        const IconComponent = action.icon;
                                        const isLink = action.action !== "#";

                                        if (isLink) {
                                            return (
                                                <a
                                                    key={action.title}
                                                    href={action.action}
                                                    className={`flex items-center gap-3 p-3 rounded-lg w-full text-left transition-all duration-300 border-none bg-transparent cursor-pointer hover:${isDark ? "bg-gray-600" : "bg-gray-50"}`}
                                                >
                                                    <div className="w-10 h-10 rounded-lg flex items-center justify-center bg-cyan-500/10">
                                                        <IconComponent className="w-5 h-5 text-cyan-500" />
                                                    </div>
                                                    <div>
                                                        <p
                                                            className={`font-medium ${isDark ? "text-white" : "text-gray-900"
                                                                }`}
                                                        >
                                                            {action.title}
                                                        </p>
                                                        <p
                                                            className={`text-sm ${isDark ? "text-gray-400" : "text-gray-500"
                                                                }`}
                                                        >
                                                            {action.description}
                                                        </p>
                                                    </div>
                                                </a>
                                            );
                                        }

                                        return (
                                            <button
                                                key={action.title}
                                                type="button"
                                                disabled
                                                className={`flex items-center gap-3 p-3 rounded-lg w-full text-left transition-all duration-300 border-none bg-transparent cursor-not-allowed opacity-50`}
                                            >
                                                <div className="w-10 h-10 rounded-lg flex items-center justify-center bg-cyan-500/10">
                                                    <IconComponent className="w-5 h-5 text-cyan-500" />
                                                </div>
                                                <div>
                                                    <p
                                                        className={`font-medium ${isDark ? "text-white" : "text-gray-900"
                                                            }`}
                                                    >
                                                        {action.title}
                                                    </p>
                                                    <p
                                                        className={`text-sm ${isDark ? "text-gray-400" : "text-gray-500"
                                                            }`}
                                                    >
                                                        {action.description}
                                                    </p>
                                                </div>
                                            </button>
                                        );
                                    })}
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
}
