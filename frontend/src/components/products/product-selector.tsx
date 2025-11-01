"use client";

import React from "react";
import { useTheme } from "next-themes";
import type { Product } from "@/lib/api-client";
import { useProductsQuery } from "@/lib/api-hooks";
import { Package, ChevronDown } from "lucide-react";

interface ProductSelectorProps {
	onSelectProduct: (product: Product) => void;
	label?: string;
	placeholder?: string;
	className?: string;
}

export function ProductSelector({
	onSelectProduct,
	label = "Load Saved Product",
	placeholder = "Select a product...",
	className = "",
}: ProductSelectorProps) {
	const { resolvedTheme } = useTheme();
	const isDark = resolvedTheme === "dark";

	const { data: products = [], isLoading } = useProductsQuery();

	const handleChange = (e: React.ChangeEvent<HTMLSelectElement>) => {
		const productId = parseInt(e.target.value);
		const product = products.find((p) => p.id === productId);
		if (product) {
			onSelectProduct(product);
			// Reset select to placeholder
			e.target.value = "";
		}
	};

	if (products.length === 0 && !isLoading) {
		return null; // Don't show selector if no products
	}

	return (
		<div className={className}>
			<label
				className={`block text-sm font-medium mb-2 ${
					isDark ? "text-gray-300" : "text-gray-700"
				}`}
			>
				<div className="flex items-center gap-2">
					<Package className="w-4 h-4 text-cyan-500" />
					{label}
				</div>
			</label>
			<div className="relative">
				<select
					onChange={handleChange}
					defaultValue=""
					disabled={isLoading}
					className={`block w-full px-3 py-2 pr-10 border rounded-md shadow-sm appearance-none focus:outline-none focus:ring-cyan-500 focus:border-cyan-500 transition-colors ${
						isDark
							? "bg-gray-700 border-gray-600 text-white"
							: "bg-white border-gray-300 text-gray-900"
					} ${isLoading ? "cursor-wait opacity-50" : "cursor-pointer"}`}
				>
					<option value="" disabled>
						{isLoading ? "Loading products..." : placeholder}
					</option>
					{products.map((product) => (
						<option key={product.id} value={product.id}>
							{product.name || "Unnamed Product"} - {product.htsCode.htsCode}
						</option>
					))}
				</select>
				<div className="pointer-events-none absolute inset-y-0 right-0 flex items-center px-2">
					<ChevronDown
						className={`w-4 h-4 ${isDark ? "text-gray-400" : "text-gray-500"}`}
					/>
				</div>
			</div>
			<div
				className={`text-xs mt-1 ${isDark ? "text-gray-400" : "text-gray-500"}`}
			>
				Select a saved product to auto-fill the form
			</div>
		</div>
	);
}
