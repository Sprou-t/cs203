"use client";

import { useRole } from "@/features/roles/hooks/useRole";
import { PendingApplicationsList } from "@/features/roles/components/PendingApplicationsList";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Alert, AlertDescription } from "@/components/ui/alert";
import { Loader2, ShieldAlert } from "lucide-react";
import { useRouter } from "next/navigation";
import { useEffect } from "react";

export default function ApplicationsPage() {
    const { role, isLoading, isSuperAdmin } = useRole();
    const router = useRouter();

    useEffect(() => {
        // Redirect non-superadmins
        if (!isLoading && !isSuperAdmin) {
            router.push("/");
        }
    }, [isLoading, isSuperAdmin, router]);

    if (isLoading) {
        return (
            <div className="container mx-auto py-8 flex items-center justify-center min-h-[60vh]">
                <Loader2 className="h-8 w-8 animate-spin text-muted-foreground" />
            </div>
        );
    }

    if (!isSuperAdmin) {
        return (
            <div className="container mx-auto py-8">
                <Alert variant="destructive">
                    <ShieldAlert className="h-4 w-4" />
                    <AlertDescription>
                        You do not have permission to access this page. SuperAdmin role required.
                    </AlertDescription>
                </Alert>
            </div>
        );
    }

    return (
        <div className="container mx-auto py-8 space-y-6">
            <Card>
                <CardHeader>
                    <CardTitle className="text-3xl">Role Applications</CardTitle>
                    <CardDescription>
                        Review and manage pending role applications from users
                    </CardDescription>
                </CardHeader>
                <CardContent>
                    <PendingApplicationsList />
                </CardContent>
            </Card>
        </div>
    );
}
