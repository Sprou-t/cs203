"use client";

import { useRole } from "../hooks/useRole";
import { AdminUser } from "../types";
import { Card, CardContent } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import {
    AlertDialog,
    AlertDialogAction,
    AlertDialogCancel,
    AlertDialogContent,
    AlertDialogDescription,
    AlertDialogFooter,
    AlertDialogHeader,
    AlertDialogTitle,
    AlertDialogTrigger,
} from "@/components/ui/alert-dialog";
import { Avatar, AvatarFallback, AvatarImage } from "@/components/ui/avatar";
import { Loader2, ShieldCheck, UserMinus, Calendar } from "lucide-react";
import { toast } from "sonner";
import { useState } from "react";

export function AdminManagementList() {
    const { admins, isAdminsLoading, revokeAdmin, isRevokingAdmin } = useRole();
    const [selectedAdmin, setSelectedAdmin] = useState<string | null>(null);

    if (isAdminsLoading) {
        return (
            <div className="flex items-center justify-center py-8">
                <Loader2 className="h-8 w-8 animate-spin text-muted-foreground" />
            </div>
        );
    }

    if (!admins || admins.length === 0) {
        return (
            <div className="text-center py-8 text-muted-foreground">
                <ShieldCheck className="h-12 w-12 mx-auto mb-3 opacity-50" />
                <p className="text-lg font-medium">No Admins Found</p>
                <p className="text-sm">There are currently no users with ADMIN role.</p>
            </div>
        );
    }

    const handleRevoke = (admin: AdminUser) => {
        setSelectedAdmin(admin.id);
        revokeAdmin(admin.clerkUserId, {
            onSuccess: () => {
                toast.success(`${admin.name}'s admin role has been revoked`);
                setSelectedAdmin(null);
            },
            onError: (error: Error) => {
                toast.error(error.message || "Failed to revoke admin role");
                setSelectedAdmin(null);
            },
        });
    };

    const getInitials = (name: string) => {
        const parts = name.split(" ");
        if (parts.length >= 2) {
            return `${parts[0][0]}${parts[1][0]}`.toUpperCase();
        }
        return name.substring(0, 2).toUpperCase();
    };

    const formatDate = (dateString?: string) => {
        if (!dateString) return "Unknown";
        return new Date(dateString).toLocaleDateString("en-US", {
            year: "numeric",
            month: "short",
            day: "numeric",
        });
    };

    return (
        <div className="space-y-4">
            <div className="flex items-center justify-between mb-4">
                <div>
                    <p className="text-sm text-muted-foreground">
                        Total: {admins.length} admin{admins.length !== 1 ? "s" : ""}
                    </p>
                </div>
            </div>

            <div className="grid gap-4">
                {admins.map((admin) => (
                    <Card key={admin.id} className="overflow-hidden">
                        <CardContent className="p-6">
                            <div className="flex items-start justify-between">
                                <div className="flex items-start gap-4 flex-1">
                                    <Avatar className="h-12 w-12">
                                        <AvatarImage src={admin.profileImageUrl} alt={admin.name} />
                                        <AvatarFallback className="bg-cyan-100 text-cyan-700 dark:bg-cyan-900 dark:text-cyan-300">
                                            {getInitials(admin.name)}
                                        </AvatarFallback>
                                    </Avatar>

                                    <div className="flex-1 space-y-2">
                                        <div>
                                            <h3 className="font-semibold text-lg">{admin.name}</h3>
                                            <p className="text-sm text-muted-foreground">{admin.email}</p>
                                        </div>

                                        <div className="flex items-center gap-4 text-xs text-muted-foreground">
                                            <div className="flex items-center gap-1">
                                                <Calendar className="h-3 w-3" />
                                                <span>Promoted: {formatDate(admin.promotedAt)}</span>
                                            </div>
                                            {admin.promotedBy && (
                                                <div>
                                                    <span>By: {admin.promotedBy}</span>
                                                </div>
                                            )}
                                        </div>

                                        <div className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-md bg-cyan-100 dark:bg-cyan-900 border border-cyan-300 dark:border-cyan-700 text-xs font-medium">
                                            <ShieldCheck className="h-3 w-3 text-cyan-600 dark:text-cyan-400" />
                                            <span className="text-cyan-700 dark:text-cyan-300">ADMIN</span>
                                        </div>
                                    </div>
                                </div>

                                <AlertDialog>
                                    <AlertDialogTrigger asChild>
                                        <Button
                                            variant="destructive"
                                            size="sm"
                                            disabled={isRevokingAdmin && selectedAdmin === admin.id}
                                        >
                                            {isRevokingAdmin && selectedAdmin === admin.id ? (
                                                <>
                                                    <Loader2 className="h-4 w-4 mr-2 animate-spin" />
                                                    Revoking...
                                                </>
                                            ) : (
                                                <>
                                                    <UserMinus className="h-4 w-4 mr-2" />
                                                    Revoke Admin
                                                </>
                                            )}
                                        </Button>
                                    </AlertDialogTrigger>
                                    <AlertDialogContent>
                                        <AlertDialogHeader>
                                            <AlertDialogTitle>Revoke Admin Role?</AlertDialogTitle>
                                            <AlertDialogDescription>
                                                Are you sure you want to revoke admin privileges for{" "}
                                                <strong>{admin.name}</strong>? They will be demoted to a regular USER role
                                                and lose all admin permissions.
                                            </AlertDialogDescription>
                                        </AlertDialogHeader>
                                        <AlertDialogFooter>
                                            <AlertDialogCancel>Cancel</AlertDialogCancel>
                                            <AlertDialogAction
                                                onClick={() => handleRevoke(admin)}
                                                className="bg-destructive text-destructive-foreground hover:bg-destructive/90"
                                            >
                                                Revoke Admin Role
                                            </AlertDialogAction>
                                        </AlertDialogFooter>
                                    </AlertDialogContent>
                                </AlertDialog>
                            </div>
                        </CardContent>
                    </Card>
                ))}
            </div>
        </div>
    );
}
