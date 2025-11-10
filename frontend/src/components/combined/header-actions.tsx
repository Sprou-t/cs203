"use client";

import Link from "next/link";
import { useUser } from "@clerk/nextjs";
import { ThemeToggle } from "@/components/custom/theme-toggle";
import { ThemeAwareUserButton } from "@/components/custom/theme-aware-clerk";
import { NotificationBell } from "@/features/notifications/components/NotificationBell";
import { Skeleton } from "@/components/ui/skeleton";

export function HeaderActions() {
	const { isSignedIn, isLoaded } = useUser();

	if (!isLoaded) {
		return (
			<div className="flex items-center space-x-4">
				<ThemeToggle />
				<Skeleton className="h-10 w-20" />
			</div>
		);
	}

	return (
		<div className="flex items-center space-x-4">
			<ThemeToggle />
			{isSignedIn ? (
				<div className="flex items-center space-x-3">
					<NotificationBell />
					<ThemeAwareUserButton />
				</div>
			) : (
				<Link
					href="/sign-in"
					className="px-4 py-2 text-sm font-medium border rounded-md transition-all duration-300 border-gray-300 dark:border-gray-600 text-gray-500 dark:text-gray-300 hover:border-cyan-500 hover:text-cyan-500 dark:hover:text-cyan-400"
				>
					Sign In
				</Link>
			)}
		</div>
	);
}

