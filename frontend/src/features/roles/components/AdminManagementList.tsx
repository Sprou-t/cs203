"use client";

import { useRole } from "../hooks/useRole";
import { AdminUser } from "../types";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { Input } from "@/components/ui/input";
import { Textarea } from "@/components/ui/textarea";
import { Label } from "@/components/ui/label";
import {
    AlertDialog,
    AlertDialogAction,
    AlertDialogCancel,
    AlertDialogContent,
    AlertDialogDescription,
    AlertDialogFooter,
    AlertDialogHeader,
    AlertDialogTitle,
} from "@/components/ui/alert-dialog";
import { Loader2, ShieldCheck, UserMinus, Shield, ShieldAlert, Search, User } from "lucide-react";
import { toast } from "sonner";
import { useState, useMemo } from "react";
import { useTheme } from "next-themes";
import { format } from "date-fns";
import { useRouter } from "next/navigation";

export function AdminManagementList() {
    const { admins, isAdminsLoading, revokeAdmin, isRevokingAdmin } = useRole();
    const { resolvedTheme } = useTheme();
    const isDark = useMemo(() => resolvedTheme === 'dark', [resolvedTheme]);
    const router = useRouter();

    const [selectedAdmin, setSelectedAdmin] = useState<AdminUser | null>(null);
    const [showRevokeDialog, setShowRevokeDialog] = useState(false);
    const [revokeReason, setRevokeReason] = useState('');
    const [searchQuery, setSearchQuery] = useState('');

    // Filter admins by search query and exclude SUPERADMINs
    const filteredAdmins = useMemo(() => {
        if (!admins) return [];

        // Only show ADMIN role users, exclude SUPERADMIN
        const adminOnly = admins.filter(admin => admin.role === 'ADMIN');

        if (!searchQuery.trim()) return adminOnly;

        const query = searchQuery.toLowerCase();
        return adminOnly.filter(admin =>
            admin.name.toLowerCase().includes(query) ||
            admin.email.toLowerCase().includes(query)
        );
    }, [admins, searchQuery]);

    const handleRevoke = (admin: AdminUser) => {
        setSelectedAdmin(admin);
        setShowRevokeDialog(true);
    };

    const confirmRevoke = () => {
        if (selectedAdmin && revokeReason.length >= 10) {
            revokeAdmin(
                { clerkUserId: selectedAdmin.clerkUserId, reason: revokeReason },
                {
                    onSuccess: () => {
                        toast.success(`${selectedAdmin.name}'s admin role has been revoked`);
                        setSelectedAdmin(null);
                        setShowRevokeDialog(false);
                        setRevokeReason('');
                    },
                    onError: (error: Error) => {
                        toast.error(error.message || "Failed to revoke admin role");
                        setSelectedAdmin(null);
                        setShowRevokeDialog(false);
                        setRevokeReason('');
                    },
                }
            );
        }
    };

    if (isAdminsLoading) {
        return (
            <div className="flex items-center justify-center py-8">
                <Loader2 className="h-8 w-8 animate-spin text-muted-foreground" />
            </div>
        );
    }

    return (
        <>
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
                <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                    <Card className={`${isDark ? 'bg-gray-800 border-gray-700' : 'bg-white border-gray-200'}`}>
                        <CardContent className="pt-6 pb-6">
                            <div className="flex items-center justify-between">
                                <div>
                                    <p className="text-sm font-medium text-gray-500 dark:text-gray-400">
                                        Total Admins
                                    </p>
                                    <p className="text-3xl font-bold text-gray-900 dark:text-white mt-2">
                                        {admins?.filter(a => a.role === 'ADMIN').length || 0}
                                    </p>
                                </div>
                                <div className="w-12 h-12 rounded-full bg-cyan-500/10 flex items-center justify-center">
                                    <Shield className="h-6 w-6 text-cyan-500" />
                                </div>
                            </div>
                        </CardContent>
                    </Card>

                    <Card
                        onClick={() => router.push('/superadmin/superadmins')}
                        className={`${isDark ? 'bg-gray-800 border-gray-700 hover:bg-gray-750' : 'bg-white border-gray-200 hover:bg-gray-50'} cursor-pointer transition-colors`}
                    >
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
                                        {filteredAdmins.length}
                                    </p>
                                </div>
                                <div className="w-12 h-12 rounded-full bg-gray-500/10 flex items-center justify-center">
                                    <User className="h-6 w-6 text-gray-500" />
                                </div>
                            </div>
                        </CardContent>
                    </Card>
                </div>

                {/* Admin List */}
                <div className="space-y-3">
                    {filteredAdmins.length === 0 ? (
                        <Card className={`${isDark ? 'bg-gray-800 border-gray-700' : 'bg-white border-gray-200'}`}>
                            <CardContent className={`py-12 text-center ${isDark ? 'text-gray-400' : 'text-gray-500'}`}>
                                <User className="h-12 w-12 mx-auto mb-3 opacity-50" />
                                <p className="text-lg font-medium">
                                    {searchQuery ? 'No admins found matching your search' : 'No admins found'}
                                </p>
                            </CardContent>
                        </Card>
                    ) : (
                        filteredAdmins.map((admin) => (
                            <Card
                                key={admin.clerkUserId}
                                className={`${isDark ? 'bg-gray-800 border-gray-700 hover:bg-gray-750' : 'bg-white border-gray-200 hover:bg-gray-50'} transition-colors`}
                            >
                                <CardContent className="py-2 px-4">
                                    <div className="flex items-center justify-between gap-3">
                                        {/* Left: Avatar + Info */}
                                        <div className="flex items-center gap-3 flex-1 min-w-0">
                                            <div className={`w-8 h-8 rounded-full flex items-center justify-center flex-shrink-0 ${admin.role === 'SUPERADMIN'
                                                    ? 'bg-purple-500/10'
                                                    : 'bg-cyan-500/10'
                                                }`}>
                                                {admin.role === 'SUPERADMIN' ? (
                                                    <ShieldAlert className="h-4 w-4 text-purple-500" />
                                                ) : (
                                                    <Shield className="h-4 w-4 text-cyan-500" />
                                                )}
                                            </div>

                                            <div className="flex-1 min-w-0">
                                                <div className="flex items-center gap-2">
                                                    <h3 className={`text-sm font-semibold truncate ${isDark ? 'text-white' : 'text-gray-900'}`}>
                                                        {admin.name === admin.email ? '—' : admin.name}
                                                    </h3>
                                                    <Badge
                                                        variant="outline"
                                                        className={`text-xs px-1.5 py-0 h-4 ${admin.role === 'SUPERADMIN'
                                                                ? 'bg-purple-100 text-purple-700 border-purple-300 dark:bg-purple-900/30 dark:text-purple-300 dark:border-purple-700'
                                                                : 'bg-cyan-100 text-cyan-700 border-cyan-300 dark:bg-cyan-900/30 dark:text-cyan-300 dark:border-cyan-700'
                                                            }`}
                                                    >
                                                        {admin.role}
                                                    </Badge>
                                                </div>
                                                <p className={`text-xs truncate ${isDark ? 'text-gray-400' : 'text-gray-500'}`}>
                                                    {admin.email}
                                                </p>
                                            </div>
                                        </div>

                                        {/* Middle: Revoke Button (for ADMIN only) */}
                                        <div className="flex-shrink-0">
                                            {admin.role === 'ADMIN' && (
                                                <Button
                                                    onClick={() => handleRevoke(admin)}
                                                    variant="destructive"
                                                    size="sm"
                                                    className="h-7 px-2 text-xs cursor-pointer hover:scale-105 transition-transform duration-200"
                                                    disabled={isRevokingAdmin}
                                                >
                                                    <UserMinus className="h-3 w-3 mr-1" />
                                                    Revoke
                                                </Button>
                                            )}
                                        </div>

                                        {/* Right: Date */}
                                        <div className="text-right flex-shrink-0 hidden sm:block min-w-[100px]">
                                            <p className={`text-xs ${isDark ? 'text-gray-300' : 'text-gray-700'}`}>
                                                {(() => {
                                                    try {
                                                        // Clerk's created_at is in milliseconds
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

            {/* Revoke Confirmation Dialog */}
            <AlertDialog open={showRevokeDialog} onOpenChange={() => {
                setShowRevokeDialog(false);
                setRevokeReason('');
            }}>
                <AlertDialogContent>
                    <AlertDialogHeader>
                        <AlertDialogTitle>Revoke Admin Status</AlertDialogTitle>
                        <AlertDialogDescription>
                            Are you sure you want to revoke admin status for <strong>{selectedAdmin?.name}</strong>?
                            They will be demoted to a regular USER role.
                        </AlertDialogDescription>
                    </AlertDialogHeader>
                    <div className="py-4 space-y-2">
                        <Label htmlFor="revoke-reason">Reason for Revocation</Label>
                        <Textarea
                            id="revoke-reason"
                            placeholder="Provide a clear reason for revoking admin status..."
                            value={revokeReason}
                            onChange={(e) => setRevokeReason(e.target.value)}
                            rows={4}
                        />
                        <p className="text-sm text-gray-500 dark:text-gray-400">
                            {revokeReason.length} / 10 characters minimum
                        </p>
                    </div>
                    <AlertDialogFooter>
                        <AlertDialogCancel onClick={() => setRevokeReason('')}>
                            Cancel
                        </AlertDialogCancel>
                        <AlertDialogAction
                            onClick={confirmRevoke}
                            disabled={revokeReason.length < 10 || isRevokingAdmin}
                            className="bg-red-600 hover:bg-red-700"
                        >
                            {isRevokingAdmin ? 'Revoking...' : 'Revoke Admin Status'}
                        </AlertDialogAction>
                    </AlertDialogFooter>
                </AlertDialogContent>
            </AlertDialog>
        </>
    );
}
