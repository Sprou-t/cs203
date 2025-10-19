import { Calculator } from "lucide-react";
import type { ReactNode } from "react";
import type { DynamicTariffForm as DynamicFormData } from "@/features/tariff-calculator/utils/dynamic-form-mapper";

type ProductSummaryCardProps = {
	isDark: boolean;
	data: DynamicFormData;
	formatMoney: (value: number | string | null | undefined) => string;
	actions?: ReactNode;
};

export function ProductSummaryCard({
	isDark,
	data,
	formatMoney,
	actions,
}: ProductSummaryCardProps) {
	return (
		<div
			className={`p-6 mt-6 border rounded-xl ${
				isDark ? "bg-gray-800 border-gray-700" : "bg-white border-gray-200"
			}`}
		>
			<h3
				className={`text-lg font-semibold mb-4 flex items-center gap-2 ${
					isDark ? "text-white" : "text-gray-900"
				}`}
			>
				<Calculator className="w-5 h-5 text-cyan-500" />
				Product Summary
			</h3>
			<div className="space-y-6">
				<div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4 text-sm">
					<SummaryItem
						isDark={isDark}
						label="Product"
						value={data.productName || "Not specified"}
					/>
					<SummaryItem
						isDark={isDark}
						label="Trade Route"
						value={
							(data.exportCountry && data.exportCountry.trim().length > 0
								? data.exportCountry
								: "Set origin in scenarios") +
							" → " +
							(data.importCountry && data.importCountry.trim().length > 0
								? data.importCountry
								: "Destination")
						}
					/>
					<SummaryItem isDark={isDark} label="HTS Code" value={data.htsCode} />
					<SummaryItem
						isDark={isDark}
						label="Customs Value"
						value={formatMoney(data.customsValue)}
					/>
					{data.quantity && (
						<SummaryItem
							isDark={isDark}
							label="Quantity"
							value={
								data.quantity2 ? `${data.quantity} + ${data.quantity2}` : data.quantity
							}
						/>
					)}
				</div>

				{actions ? (
					<div className="pt-4 border-t border-dashed flex flex-wrap items-center justify-between gap-4">
						{actions}
					</div>
				) : null}
			</div>
		</div>
	);
}

type SummaryItemProps = {
	isDark: boolean;
	label: string;
	value?: string | number | null;
};

function SummaryItem({ isDark, label, value }: SummaryItemProps) {
	return (
		<div>
			<span className={`font-medium ${isDark ? "text-gray-400" : "text-gray-500"}`}>
				{label}:
			</span>
			<div className={`font-semibold ${isDark ? "text-white" : "text-gray-900"}`}>
				{value ?? "—"}
			</div>
		</div>
	);
}
