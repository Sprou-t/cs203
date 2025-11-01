"use client";

import React, { useState } from "react";
import { useTheme } from "next-themes";
import { useRouter } from "next/navigation";
import type { Product } from "@/lib/api-client";
import {
	useProductsQuery,
	useDeleteProductMutation,
} from "@/lib/api-hooks";
import {
	Dialog,
	DialogContent,
	DialogDescription,
	DialogFooter,
	DialogHeader,
	DialogTitle,
} from "@/components/ui/dialog";
import {
	Edit,
	Trash2,
	Plus,
	Package,
	MapPin,
	DollarSign,
	Weight,
	Box,
} from "lucide-react";

interface ProductsTableProps {
	onAdd?: () => void;
}

export function ProductsTable({ onAdd }: ProductsTableProps) {
	const router = useRouter();
	const [showDeleteConfirm, setShowDeleteConfirm] = useState<number | null>(
		null,
	);

	// Theme support
	const { resolvedTheme } = useTheme();
	const isDark = resolvedTheme === "dark";

	// React Query hooks
	const { data: products = [], isLoading, error } = useProductsQuery();

	const deleteMutation = useDeleteProductMutation({
		onSuccess: () => {
			setShowDeleteConfirm(null);
		},
		onError: (error) => {
			console.error("Failed to delete product:", error);
			alert("Failed to delete product");
		},
	});

	const handleDelete = (id: number) => {
		deleteMutation.mutate(id);
	};

	const handleEdit = (id: number) => {
		router.push(`/products/${id}/edit`);
	};

	const formatMoney = (value?: number | null) => {
		if (value == null) return "—";
		return new Intl.NumberFormat(undefined, {
			style: "currency",
			currency: "USD",
		}).format(value);
	};

	const formatNumber = (value?: number | null, suffix?: string) => {
		if (value == null) return "—";
		return `${new Intl.NumberFormat(undefined, {
			maximumFractionDigits: 2,
		}).format(value)}${suffix || ""}`;
	};

	return (
		<div
			className={`shadow rounded-lg ${isDark ? "bg-gray-800 border-gray-700" : "bg-white border-gray-200"}`}
		>
			<div
				className={`px-6 py-4 border-b ${isDark ? "border-gray-700" : "border-gray-200"}`}
			>
				<div className="flex items-center justify-between mb-4">
					<div>
						<h3
							className={`text-lg font-medium ${isDark ? "text-white" : "text-gray-900"}`}
						>
							My Saved Products
						</h3>
						<p
							className={`mt-1 text-sm ${isDark ? "text-gray-400" : "text-gray-500"}`}
						>
							Manage your frequently used products for quick calculator access
						</p>
					</div>
					<button
						type="button"
						onClick={onAdd}
						className="inline-flex items-center px-3 py-2 border border-transparent text-sm leading-4 font-medium rounded-md text-white bg-cyan-600 hover:bg-cyan-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-cyan-500"
					>
						<Plus className="h-4 w-4 mr-2" />
						Add Product
					</button>
				</div>
			</div>

			<div className="px-6 py-4">
				{isLoading ? (
					<div className="flex justify-center py-8">
						<div className="text-gray-500">Loading...</div>
					</div>
				) : error ? (
					<div className="flex justify-center py-8">
						<div className="text-red-500">Error loading products</div>
					</div>
				) : (
					<>
						<div
							className={`overflow-x-auto shadow ring-opacity-5 rounded-lg ${isDark ? "bg-gray-800" : "bg-white"}`}
						>
							<table
								className={`min-w-full divide-y ${isDark ? "divide-gray-700" : "divide-gray-300"}`}
							>
								<thead className={`${isDark ? "bg-gray-700" : "bg-gray-50"}`}>
									<tr>
										<th
											className={`px-6 py-3 text-left text-xs font-medium uppercase tracking-wider ${isDark ? "text-gray-300" : "text-gray-500"}`}
										>
											Product
										</th>
										<th
											className={`px-6 py-3 text-left text-xs font-medium uppercase tracking-wider ${isDark ? "text-gray-300" : "text-gray-500"}`}
										>
											HTS Code
										</th>
										<th
											className={`px-6 py-3 text-left text-xs font-medium uppercase tracking-wider ${isDark ? "text-gray-300" : "text-gray-500"}`}
										>
											Countries
										</th>
										<th
											className={`px-6 py-3 text-left text-xs font-medium uppercase tracking-wider ${isDark ? "text-gray-300" : "text-gray-500"}`}
										>
											Dimensions
										</th>
										<th
											className={`px-6 py-3 text-left text-xs font-medium uppercase tracking-wider ${isDark ? "text-gray-300" : "text-gray-500"}`}
										>
											Value
										</th>
										<th
											className={`px-6 py-3 text-left text-xs font-medium uppercase tracking-wider ${isDark ? "text-gray-300" : "text-gray-500"}`}
										>
											Actions
										</th>
									</tr>
								</thead>
								<tbody
									className={`divide-y ${isDark ? "bg-gray-800 divide-gray-700" : "bg-white divide-gray-200"}`}
								>
									{products.length === 0 ? (
										<tr>
											<td
												colSpan={6}
												className={`px-6 py-8 text-center ${isDark ? "text-gray-400" : "text-gray-500"}`}
											>
												<Package className="w-12 h-12 mx-auto mb-3 opacity-50" />
												<div className="text-lg font-medium mb-1">
													No saved products yet
												</div>
												<div className="text-sm">
													Click &ldquo;Add Product&rdquo; to save your first
													product for quick calculator access
												</div>
											</td>
										</tr>
									) : (
										products.map((product) => (
											<tr
												key={product.id}
												className={`transition-colors ${isDark ? "hover:bg-gray-700" : "hover:bg-gray-50"}`}
											>
												<td className="px-6 py-4 whitespace-nowrap">
													<div>
														<div
															className={`text-sm font-medium ${isDark ? "text-white" : "text-gray-900"}`}
														>
															{product.name || "Unnamed Product"}
														</div>
														{product.notes && (
															<div
																className={`text-xs mt-1 ${isDark ? "text-gray-400" : "text-gray-500"}`}
															>
																{product.notes.slice(0, 50)}
																{product.notes.length > 50 ? "..." : ""}
															</div>
														)}
													</div>
												</td>
												<td className="px-6 py-4 whitespace-nowrap">
													<div>
														<div
															className={`text-sm font-mono ${isDark ? "text-white" : "text-gray-900"}`}
														>
															{product.htsCode.htsCode}
														</div>
														<div
															className={`text-xs mt-1 ${isDark ? "text-gray-400" : "text-gray-500"}`}
														>
															{product.htsCode.briefDescription?.slice(0, 40)}
															{(product.htsCode.briefDescription?.length || 0) >
															40
																? "..."
																: ""}
														</div>
													</div>
												</td>
												<td className="px-6 py-4 whitespace-nowrap">
													<div className="flex items-center gap-1 text-xs">
														{(() => {
															const importIso3 = product.importCountryIso3;
															const exportIso3 = product.exportCountryIso3;

															// Both countries present: show as "Export → Import"
															if (importIso3 && exportIso3) {
																return (
																	<span
																		className={`inline-flex items-center gap-1 px-2 py-1 rounded ${isDark ? "bg-cyan-900 text-cyan-200" : "bg-cyan-100 text-cyan-800"}`}
																	>
																		<MapPin className="w-3 h-3" />
																		{exportIso3} → {importIso3}
																	</span>
																);
															}

															// Only import country
															if (importIso3) {
																return (
																	<span
																		className={`inline-flex items-center gap-1 px-2 py-1 rounded ${isDark ? "bg-cyan-900 text-cyan-200" : "bg-cyan-100 text-cyan-800"}`}
																	>
																		<MapPin className="w-3 h-3" />
																		→ {importIso3}
																	</span>
																);
															}

															// Only export country
															if (exportIso3) {
																return (
																	<span
																		className={`inline-flex items-center gap-1 px-2 py-1 rounded ${isDark ? "bg-emerald-900 text-emerald-200" : "bg-emerald-100 text-emerald-800"}`}
																	>
																		<MapPin className="w-3 h-3" />
																		{exportIso3} →
																	</span>
																);
															}

															// No countries
															return <span className="text-gray-500">—</span>;
														})()}
													</div>
												</td>
												<td className="px-6 py-4 whitespace-nowrap">
													<div className="text-xs space-y-1">
														{product.weightKg && (
															<div
																className={`flex items-center gap-1 ${isDark ? "text-gray-300" : "text-gray-600"}`}
															>
																<Weight className="w-3 h-3" />
																{formatNumber(product.weightKg, " kg")}
															</div>
														)}
														{product.volumeCubicMeters && (
															<div
																className={`flex items-center gap-1 ${isDark ? "text-gray-300" : "text-gray-600"}`}
															>
																<Box className="w-3 h-3" />
																{formatNumber(product.volumeCubicMeters, " m³")}
															</div>
														)}
														{!product.weightKg && !product.volumeCubicMeters && (
															<span className="text-gray-500">—</span>
														)}
													</div>
												</td>
												<td
													className={`px-6 py-4 whitespace-nowrap text-sm ${isDark ? "text-white" : "text-gray-900"}`}
												>
													<div className="flex items-center gap-1">
														<DollarSign className="w-3 h-3" />
														{formatMoney(product.goodsValue)}
													</div>
												</td>
												<td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
													<div className="flex items-center justify-end gap-2">
														<button
															type="button"
															onClick={() => handleEdit(product.id)}
															className="text-cyan-600 hover:text-cyan-900 dark:text-cyan-400 dark:hover:text-cyan-300"
															title="Edit product"
														>
															<Edit className="h-4 w-4" />
														</button>
														<button
															type="button"
															onClick={() => setShowDeleteConfirm(product.id)}
															disabled={deleteMutation.isPending}
															className="text-red-600 hover:text-red-900 dark:text-red-400 dark:hover:text-red-300 disabled:opacity-50"
															title="Delete product"
														>
															<Trash2 className="h-4 w-4" />
														</button>
													</div>
												</td>
											</tr>
										))
									)}
								</tbody>
							</table>
						</div>
					</>
				)}
			</div>

			{/* Delete Confirmation Dialog */}
			<Dialog
				open={!!showDeleteConfirm}
				onOpenChange={() => setShowDeleteConfirm(null)}
			>
				<DialogContent>
					<DialogHeader>
						<DialogTitle>Delete Product</DialogTitle>
						<DialogDescription>
							Are you sure you want to delete this product? This action cannot be
							undone.
						</DialogDescription>
					</DialogHeader>

					<DialogFooter>
						<button
							type="button"
							onClick={() => setShowDeleteConfirm(null)}
							className={`px-4 py-2 text-sm font-medium border rounded-md focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-cyan-500 transition-colors ${
								isDark
									? "bg-gray-700 text-white border-gray-600 hover:bg-gray-600"
									: "bg-white text-gray-700 border-gray-300 hover:bg-gray-50"
							}`}
						>
							Cancel
						</button>
						<button
							type="button"
							onClick={() => showDeleteConfirm && handleDelete(showDeleteConfirm)}
							disabled={deleteMutation.isPending}
							className="px-4 py-2 text-sm font-medium text-white bg-red-600 hover:bg-red-700 border border-transparent rounded-md focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-red-500 disabled:opacity-50"
						>
							{deleteMutation.isPending ? "Deleting..." : "Delete Product"}
						</button>
					</DialogFooter>
				</DialogContent>
			</Dialog>
		</div>
	);
}
