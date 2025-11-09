"use client";

import { useState } from "react";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import {
    DropdownMenu,
    DropdownMenuContent,
    DropdownMenuItem,
    DropdownMenuTrigger,
} from "@/components/ui/dropdown-menu";
import { RoleApplicationDialog } from "./RoleApplicationDialog";
import { useRole } from "../hooks/useRole";
import { RoleBadge } from "./RoleBadge";
import { Shield, ChevronDown } from "lucide-react";

export function ApplyForRoleButton() {
    const [dialogOpen, setDialogOpen] = useState(false);
    const [targetRole, setTargetRole] = useState<"ADMIN" | "SUPERADMIN">("ADMIN");
    const { role, permissions, hasPendingApplication, isLoading } = useRole();

    if (isLoading || !role) {
        return (
            <Button variant="outline" size="sm" disabled>
                <Shield className="mr-2 h-4 w-4" />
                Loading...
            </Button>
        );
    }

    const canApplyForAdmin = permissions?.canApplyForAdmin && !hasPendingApplication;
    const canApplyForSuperAdmin = permissions?.canApplyForSuperAdmin && !hasPendingApplication;
    const hasApplicationOptions = canApplyForAdmin || canApplyForSuperAdmin;

    const handleApply = (role: "ADMIN" | "SUPERADMIN") => {
        setTargetRole(role);
        setDialogOpen(true);
    };

    if (hasPendingApplication) {
        return (
            <div className="flex items-center gap-2">
                <RoleBadge role={role} />
                <Badge variant="outline" className="text-yellow-600 border-yellow-600">
                    Application Pending
                </Badge>
            </div>
        );
    }

    if (!hasApplicationOptions) {
        return <RoleBadge role={role} />;
    }

    return (
        <>
            <div className="flex items-center gap-2">
                <RoleBadge role={role} />

                {hasApplicationOptions && (
                    <DropdownMenu>
                        <DropdownMenuTrigger asChild>
                            <Button variant="outline" size="sm">
                                <Shield className="mr-2 h-4 w-4" />
                                Apply for Role
                                <ChevronDown className="ml-2 h-4 w-4" />
                            </Button>
                        </DropdownMenuTrigger>
                        <DropdownMenuContent align="end">
                            {canApplyForAdmin && (
                                <DropdownMenuItem onClick={() => handleApply("ADMIN")}>
                                    Apply for admin
                                </DropdownMenuItem>
                            )}
                            {canApplyForSuperAdmin && (
                                <DropdownMenuItem onClick={() => handleApply("SUPERADMIN")}>
                                    Apply for superadmin
                                </DropdownMenuItem>
                            )}
                        </DropdownMenuContent>
                    </DropdownMenu>
                )}
            </div>

            <RoleApplicationDialog
                open={dialogOpen}
                onOpenChange={setDialogOpen}
                targetRole={targetRole}
            />
        </>
    );
}
