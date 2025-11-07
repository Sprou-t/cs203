"use client";

import { ReactNode } from "react";
import { ClerkProvider } from "@clerk/nextjs";
import { ReactQueryProvider } from "@/lib/react-query-provider";
import { ThemeProvider } from "@/lib/theme-provider";
import { ReactQueryDevtools } from "@tanstack/react-query-devtools";

export function AppProviders({ children }: { children: ReactNode }) {
	return (
		<ReactQueryProvider>
			<ThemeProvider 
				attribute="class" 
				defaultTheme="dark"
				enableSystem={false}
				storageKey="tariffease-theme"
				disableTransitionOnChange
				>
				{children}
				<ReactQueryDevtools />
			</ThemeProvider>
		</ReactQueryProvider>
	);
}
