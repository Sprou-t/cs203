"use client";

import { Badge } from "@/components/ui/badge";
import { UserRole } from "../types";

interface RoleBadgeProps {
    role: UserRole;
    className?: string;
}

export function RoleBadge({ role, className }: RoleBadgeProps) {
    const config: Record<UserRole, { bgClass: string; textClass: string }> = {
        USER: {
            bgClass: "bg-gray-100 dark:bg-gray-800",
            textClass: "text-gray-700 dark:text-gray-300"
        },
        ADMIN: {
            bgClass: "bg-cyan-100 dark:bg-cyan-900/30",
            textClass: "text-cyan-700 dark:text-cyan-400"
        },
        SUPERADMIN: {
            bgClass: "bg-cyan-500/20 dark:bg-cyan-500/20 border border-cyan-500/50",
            textClass: "text-cyan-600 dark:text-cyan-400 font-semibold"
        },
    };

    const roleConfig = config[role];

    return (
        <Badge
            variant="outline"
            className={`${roleConfig.bgClass} ${roleConfig.textClass} ${className}`}
        >
            {role}
        </Badge>
    );
}
