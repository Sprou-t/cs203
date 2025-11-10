"use client";

import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { ReactNode, useState, createContext, useContext } from "react";

// Create a context to share the QueryClient
const QueryClientContext = createContext<QueryClient | null>(null);

export function ReactQueryProvider({ children }: { children: ReactNode }) {
	const [client] = useState(() => new QueryClient());

	return (
		<QueryClientContext.Provider value={client}>
			<QueryClientProvider client={client}>
				<>{children}</>
			</QueryClientProvider>
		</QueryClientContext.Provider>
	);
}

// Hook to access the QueryClient
export function useQueryClient() {
	const client = useContext(QueryClientContext);
	if (!client) {
		throw new Error("useQueryClient must be used within ReactQueryProvider");
	}
	return client;
}
