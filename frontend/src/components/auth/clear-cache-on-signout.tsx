"use client";

import { useEffect } from "react";
import { useAuth } from "@clerk/nextjs";
import { useQueryClient } from "@/lib/react-query-provider";

/**
 * Component that clears React Query cache when user signs out
 * This ensures no user-specific data persists after logout
 */
export function ClearCacheOnSignOut() {
	const { isSignedIn } = useAuth();
	const queryClient = useQueryClient();

	useEffect(() => {
		// When user signs out (isSignedIn becomes false), clear all cached data
		if (isSignedIn === false) {
			queryClient.clear();
			console.log("React Query cache cleared after sign-out");
		}
	}, [isSignedIn, queryClient]);

	return null; // This component doesn't render anything
}

