"use client";

import { useRole } from "../hooks/useRole";
import { AdminUser } from "../types";
import { Card, CardContent } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { Input } from "@/components/ui/input";
import { Loader2, ShieldAlert, Search, User } from "lucide-react";
import { useState, useMemo } from "react";
import { useTheme } from "next-themes";
import { format } from "date-fns";

export function SuperAdminManagementList() {
    const { admins, isAdminsLoading } = useRole();
    const { resolvedTheme } = useTheme();
    const isDark = useMemo(() => resolvedTheme === 'dark', [resolvedTheme]);

    const [searchQuery, setSearchQuery] = useState('');

    // Filter superadmins by search query - only show SUPERADMIN role users
    const filteredSuperAdmins = useMemo(() => {
        if (!admins) return [];

        // Only show SUPERADMIN role users
        const superAdminOnly = admins.filter(admin => admin.role === 'SUPERADMIN');

        if (!searchQuery.trim()) return superAdminOnly;

        const query = searchQuery.toLowerCase();
        return superAdminOnly.filter(admin =>
            admin.name.toLowerCase().includes(query) ||
            admin.email.toLowerCase().includes(query)
        );
    }, [admins, searchQuery]);

    if (isAdminsLoading) {
        return (
            <div className="flex items-center justify-center py-8">
                <Loader2 className="h-8 w-8 animate-spin text-muted-foreground" />
            </div>
        );
    }

    return (
        <div className="space-y-6">
            {/* Search Bar */}
            <Card className={`${isDark ? 'bg-gray-800 border-gray-700' : 'bg-white border-gray-200'}`}>
                <CardContent className="pt-4 pb-4">
                    <div className="relative">
                        <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 h-4 w-4 text-gray-400" />
                        <Input
                            type="text"
                            placeholder="Search by name or email..."
                            value={searchQuery}
                            onChange={(e) => setSearchQuery(e.target.value)}
                            className={`pl-10 h-10 ${isDark ? 'bg-gray-900 border-gray-600' : 'bg-white border-gray-300'}`}
                        />
                    </div>
                </CardContent>
            </Card>

            {/* Stats */}
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <Card className={`${isDark ? 'bg-gray-800 border-gray-700' : 'bg-white border-gray-200'}`}>
                    <CardContent className="pt-6 pb-6">
                        <div className="flex items-center justify-between">
                            <div>
                                <p className="text-sm font-medium text-gray-500 dark:text-gray-400">
                                    Total SuperAdmins
                                </p>
                                <p className="text-3xl font-bold text-gray-900 dark:text-white mt-2">
                                    {admins?.filter(a => a.role === 'SUPERADMIN').length || 0}
                                </p>
                            </div>
                            <div className="w-12 h-12 rounded-full bg-purple-500/10 flex items-center justify-center">
                                <ShieldAlert className="h-6 w-6 text-purple-500" />
                            </div>
                        </div>
                    </CardContent>
                </Card>

                <Card className={`${isDark ? 'bg-gray-800 border-gray-700' : 'bg-white border-gray-200'}`}>
                    <CardContent className="pt-6 pb-6">
                        <div className="flex items-center justify-between">
                            <div>
                                <p className="text-sm font-medium text-gray-500 dark:text-gray-400">
                                    Search Results
                                </p>
                                <p className="text-3xl font-bold text-gray-900 dark:text-white mt-2">
                                    {filteredSuperAdmins.length}
                                </p>
                            </div>
                            <div className="w-12 h-12 rounded-full bg-gray-500/10 flex items-center justify-center">
                                <User className="h-6 w-6 text-gray-500" />
                            </div>
                        </div>
                    </CardContent>
                </Card>
            </div>

            {/* SuperAdmin List */}
            <div className="space-y-3">
                {filteredSuperAdmins.length === 0 ? (
                    <Card className={`${isDark ? 'bg-gray-800 border-gray-700' : 'bg-white border-gray-200'}`}>
                        <CardContent className={`py-12 text-center ${isDark ? 'text-gray-400' : 'text-gray-500'}`}>
                            <User className="h-12 w-12 mx-auto mb-3 opacity-50" />
                            <p className="text-lg font-medium">
                                {searchQuery ? 'No superadmins found matching your search' : 'No superadmins found'}
                            </p>
                        </CardContent>
                    </Card>
                ) : (
                    filteredSuperAdmins.map((admin) => (
                        <Card
                            key={admin.clerkUserId}
                            className={`${isDark ? 'bg-gray-800 border-gray-700' : 'bg-white border-gray-200'}`}
                        >
                            <CardContent className="py-3 px-4">
                                <div className="flex items-center justify-between gap-3">
                                    {/* Left: Icon + Info */}
                                    <div className="flex items-center gap-3 flex-1 min-w-0">
                                        <div className="w-8 h-8 rounded-full flex items-center justify-center flex-shrink-0 bg-purple-500/10">
                                            <ShieldAlert className="h-4 w-4 text-purple-500" />
                                        </div>

                                        <div className="flex-1 min-w-0">
                                            <div className="flex items-center gap-2">
                                                <h3 className={`text-sm font-semibold truncate ${isDark ? 'text-white' : 'text-gray-900'}`}>
                                                    {admin.name === admin.email ? '—' : admin.name}
                                                </h3>
                                                <Badge
                                                    variant="outline"
                                                    className="text-xs px-1.5 py-0 h-4 bg-purple-100 text-purple-700 border-purple-300 dark:bg-purple-900/30 dark:text-purple-300 dark:border-purple-700"
                                                >
                                                    SUPERADMIN
                                                </Badge>
                                            </div>
                                            <p className={`text-xs truncate ${isDark ? 'text-gray-400' : 'text-gray-500'}`}>
                                                {admin.email}
                                            </p>
                                        </div>
                                    </div>

                                    {/* Right: Date */}
                                    <div className="text-right flex-shrink-0 hidden sm:block min-w-[100px]">
                                        <p className={`text-xs ${isDark ? 'text-gray-300' : 'text-gray-700'}`}>
                                            {(() => {
                                                try {
                                                    const timestamp = typeof admin.createdAt === 'number'
                                                        ? admin.createdAt
                                                        : parseInt(admin.createdAt || '0')
                                                    const date = new Date(timestamp)

                                                    if (isNaN(date.getTime())) {
                                                        return 'Invalid date'
                                                    }

                                                    return format(date, 'MMM dd, yyyy')
                                                } catch (e) {
                                                    console.error('Date parsing error:', e, admin.createdAt)
                                                    return 'Invalid date'
                                                }
                                            })()}
                                        </p>
                                    </div>
                                </div>
                            </CardContent>
                        </Card>
                    ))
                )}
            </div>
        </div>
    );
}
