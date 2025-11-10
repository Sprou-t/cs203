"use client";

import type { ReactNode } from "react";
import { ReactQueryProvider } from "@/lib/react-query-provider";
import { ThemeProvider } from "@/lib/theme-provider";
import { ReactQueryDevtools } from "@tanstack/react-query-devtools";
import { ClearCacheOnSignOut } from "@/components/auth/clear-cache-on-signout";

export function AppProviders({ children }: { children: ReactNode }) {
	return (
		<ReactQueryProvider>
			<ClearCacheOnSignOut />
			<ThemeProvider
				attribute="class"
				defaultTheme="dark"
				enableSystem={false}
				storageKey="tariffease-theme"
				disableTransitionOnChange
			>
				{children}
				<ReactQueryDevtools buttonPosition="bottom-left" />
			</ThemeProvider>
		</ReactQueryProvider>
	);
}
