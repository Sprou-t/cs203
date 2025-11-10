"use client";

import { useState } from "react";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import {
	DropdownMenu,
	DropdownMenuContent,
	DropdownMenuItem,
	DropdownMenuTrigger,
	DropdownMenuSeparator,
} from "@/components/ui/dropdown-menu";
import { RoleApplicationDialog } from "./RoleApplicationDialog";
import { useRole } from "../hooks/useRole";
import { RoleBadge } from "./RoleBadge";
import { Shield, ChevronDown, Loader2, Clock, UserCog } from "lucide-react";

export function ApplyForRoleButton() {
	const [dialogOpen, setDialogOpen] = useState(false);
	const [targetRole, setTargetRole] = useState<"ADMIN" | "SUPERADMIN">("ADMIN");
	const { role, permissions, hasPendingApplication, isLoading } = useRole();

	if (isLoading) {
		return (
			<div className="flex items-center justify-center gap-3 h-full">
				<div className="h-8 w-20 bg-gray-200 dark:bg-gray-800 rounded-full animate-pulse" />
				<Button variant="outline" size="sm" disabled className="min-w-[140px]">
					<Loader2 className="h-4 w-4 animate-spin mr-2" />
					Loading...
				</Button>
			</div>
		);
	}

	// Default to USER role if role is not available (shouldn't happen normally, but handle gracefully)
	const currentRole = role || "USER";

	const canApplyForAdmin =
		permissions?.canApplyForAdmin && !hasPendingApplication;
	const canApplyForSuperAdmin =
		permissions?.canApplyForSuperAdmin && !hasPendingApplication;
	const hasApplicationOptions = canApplyForAdmin || canApplyForSuperAdmin;

	const handleApply = (role: "ADMIN" | "SUPERADMIN") => {
		setTargetRole(role);
		setDialogOpen(true);
	};

	if (hasPendingApplication) {
		return (
			<div className="flex items-center justify-center gap-3 h-full">
				<RoleBadge role={currentRole} />
				<Badge
					variant="outline"
					className="bg-amber-50 dark:bg-amber-950/30 text-amber-700 dark:text-amber-400 border-amber-300 dark:border-amber-800 px-3 py-1.5 font-medium shadow-sm"
				>
					<Clock className="h-3.5 w-3.5 mr-1.5" />
					Application Pending
				</Badge>
			</div>
		);
	}

	if (!hasApplicationOptions) {
		return (
			<div className="flex items-center justify-center h-full">
				<RoleBadge role={currentRole} />
			</div>
		);
	}

	return (
		<>
			<div className="flex items-center gap-2.5 h-full">
				<RoleBadge role={currentRole} />

				<div className="h-6 w-px bg-gray-300 dark:bg-gray-700" />

				<DropdownMenu>
					<DropdownMenuTrigger asChild>
						<Button
							variant="outline"
							size="sm"
							className="border-cyan-200 dark:border-cyan-800 bg-white dark:bg-gray-800 hover:bg-cyan-50 dark:hover:bg-cyan-950/20 hover:border-cyan-300 dark:hover:border-cyan-700 text-gray-700 dark:text-gray-200 font-medium shadow-sm transition-all duration-200"
						>
							<Shield className="h-4 w-4 mr-2 text-cyan-600 dark:text-cyan-400" />
							Apply for Role
							<ChevronDown className="h-4 w-4 ml-2 text-gray-500 dark:text-gray-400" />
						</Button>
					</DropdownMenuTrigger>
					<DropdownMenuContent align="end" className="w-56">
						{canApplyForAdmin && (
							<DropdownMenuItem
								onClick={() => handleApply("ADMIN")}
								className="cursor-pointer focus:bg-cyan-50 dark:focus:bg-cyan-950/20"
							>
								<UserCog className="h-4 w-4 mr-2 text-cyan-600 dark:text-cyan-400" />
								<span className="font-medium">Apply for Admin</span>
							</DropdownMenuItem>
						)}
						{canApplyForAdmin && canApplyForSuperAdmin && (
							<DropdownMenuSeparator />
						)}
						{canApplyForSuperAdmin && (
							<DropdownMenuItem
								onClick={() => handleApply("SUPERADMIN")}
								className="cursor-pointer focus:bg-cyan-50 dark:focus:bg-cyan-950/20"
							>
								<Shield className="h-4 w-4 mr-2 text-cyan-600 dark:text-cyan-400" />
								<span className="font-medium">Apply for Super Admin</span>
							</DropdownMenuItem>
						)}
					</DropdownMenuContent>
				</DropdownMenu>
			</div>

			<RoleApplicationDialog
				open={dialogOpen}
				onOpenChange={setDialogOpen}
				targetRole={targetRole}
			/>
		</>
	);
}
