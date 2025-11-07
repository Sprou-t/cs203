"use client";

import { ReactNode } from "react";
import { ClerkProvider } from "@clerk/nextjs";
import { ReactQueryProvider } from "@/lib/react-query-provider";
import { ThemeProvider } from "@/lib/theme-provider";
import { ReactQueryDevtools } from "@tanstack/react-query-devtools";

export function AppProviders({ children }: { children: ReactNode }) {
    return (
        <ClerkProvider>
            <ReactQueryProvider>
                <ThemeProvider attribute="class" defaultTheme="dark" enableSystem={false}>
                    {children}
                    <ReactQueryDevtools />
                </ThemeProvider>
            </ReactQueryProvider>
        </ClerkProvider>
    );
}
