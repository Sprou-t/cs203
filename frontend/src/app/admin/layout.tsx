"use client";

import { useRole } from "@/features/roles/hooks/useRole";
import { Alert, AlertDescription } from "@/components/ui/alert";
import { Loader2, ShieldAlert } from "lucide-react";
import { useRouter } from "next/navigation";
import { useEffect } from "react";

/**
 * Layout for admin routes - requires ADMIN or SUPERADMIN role
 * Applies access control to all /admin/* routes
 */
export default function AdminLayout({
    children,
}: {
    children: React.ReactNode;
}) {
    const { role, isLoading, isAdmin } = useRole();
    const router = useRouter();

    useEffect(() => {
        // Redirect non-admins to home page
        if (!isLoading && !isAdmin) {
            router.push("/");
        }
    }, [isLoading, isAdmin, router]);

    if (isLoading) {
        return (
            <div className="container mx-auto py-8 flex items-center justify-center min-h-[60vh]">
                <Loader2 className="h-8 w-8 animate-spin text-muted-foreground" />
            </div>
        );
    }

    if (!isAdmin) {
        return (
            <div className="container mx-auto py-8">
                <Alert variant="destructive">
                    <ShieldAlert className="h-4 w-4" />
                    <AlertDescription>
                        You do not have permission to access this page. Admin privileges required.
                    </AlertDescription>
                </Alert>
            </div>
        );
    }

    return <>{children}</>;
}
