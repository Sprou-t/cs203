import { CheckCircle, History, Info, Save } from "lucide-react";
import { NumberTicker } from "@/components/ui/number-ticker";
import {
	CostBreakdown,
	type CostBreakdownItem,
} from "@/features/tariff-calculator/components/cost-breakdown";
import type { CalculateTariffResponse } from "@/lib/api-client";

type ResultPanelProps = {
	isDark: boolean;
	isDutyFree: boolean;
	tradeRouteLabel: string;
	tariffResult: CalculateTariffResponse;
	grandTotal: number;
	breakdownItems: CostBreakdownItem[];
	expandedCostIds: string[];
	onExpandedChange: (ids: string[]) => void;
	isSaved: boolean;
	saveMessage: string;
	onSave: () => void;
	onRestart: () => void;
};

export function ResultPanel({
	isDark,
	isDutyFree,
	tradeRouteLabel,
	tariffResult,
	grandTotal,
	breakdownItems,
	expandedCostIds,
	onExpandedChange,
	isSaved,
	saveMessage,
	onSave,
	onRestart,
}: ResultPanelProps) {
	return (
		<div
			className={`p-8 mt-8 border rounded-2xl shadow-lg transition-all duration-500 ${
				isDark ? "bg-gray-800 border-gray-700" : "bg-white border-gray-200"
			}`}
		>
			<div className="flex justify-between items-start mb-8">
				<div>
					<h3
						className={`text-3xl font-bold flex items-center gap-3 ${
							isDark ? "text-white" : "text-gray-900"
						}`}
					>
						<CheckCircle className="w-8 h-8 text-emerald-500" />
						Calculation Complete
					</h3>
					<p className={`mt-2 text-base ${isDark ? "text-gray-400" : "text-gray-500"}`}>
						Here's your comprehensive import cost breakdown
					</p>
				</div>
			</div>

			{isDutyFree && (
				<div
					className={`mb-6 flex items-start gap-3 rounded-xl border px-4 py-3 ${
						isDark ? "border-emerald-500/40 bg-emerald-500/10" : "border-emerald-200 bg-emerald-50"
					}`}
				>
					<Info className={`mt-0.5 h-5 w-5 ${isDark ? "text-emerald-300" : "text-emerald-600"}`} />
					<div className="text-sm leading-relaxed">
						<p className={`font-semibold ${isDark ? "text-white" : "text-gray-900"}`}>
							No import duty applies on HTS {tariffResult.htsCode} for {tradeRouteLabel}.
						</p>
						<p className={isDark ? "text-emerald-200" : "text-emerald-700"}>
							Only customs fees (e.g. MPF/HMF) and logistics costs impact the total landing cost.
						</p>
					</div>
				</div>
			)}

			<div className="grid grid-cols-1 lg:grid-cols-5 gap-8 mb-8">
				<div className="lg:col-span-2">
					<div
						className={`p-8 rounded-2xl text-center h-full flex flex-col justify-center ${
							isDark
								? "bg-gradient-to-br from-emerald-900/20 to-cyan-900/20 border border-emerald-700/30"
								: "bg-gradient-to-br from-emerald-50 to-cyan-50 border border-emerald-200"
						}`}
					>
						<p className={`text-lg font-medium mb-3 ${isDark ? "text-emerald-300" : "text-emerald-600"}`}>
							Total Landing Cost
						</p>
						<div
							className={`flex items-center justify-center font-bold ${isDark ? "text-white" : "text-gray-900"}`}
						>
							<span className="text-3xl mr-2">$</span>
							<NumberTicker
								value={grandTotal}
								decimalPlaces={2}
								className="text-5xl md:text-6xl"
								style={{ color: isDark ? "#ffffff" : "#111827" }}
							/>
						</div>
						<p className={`text-sm mt-3 ${isDark ? "text-gray-400" : "text-gray-500"}`}>
							All duties, fees, and logistics included
						</p>
					</div>
				</div>

				<div className="lg:col-span-3">
					<CostBreakdown
						items={breakdownItems}
						openValues={expandedCostIds}
						onOpenChange={onExpandedChange}
					/>
				</div>
			</div>

			<div className="flex flex-col sm:flex-row items-center justify-center gap-4 pt-6 border-t border-dashed">
				<button
					onClick={onSave}
					disabled={isSaved}
					className={`w-full sm:w-auto flex items-center justify-center gap-2 px-8 py-3 text-sm font-semibold rounded-lg transition-all duration-200 ${
						isSaved
							? isDark
								? "bg-emerald-600 text-white"
								: "bg-emerald-500 text-white"
							: isDark
								? "bg-gray-600 hover:bg-gray-500 text-white"
								: "bg-gray-700 hover:bg-gray-800 text-white"
					} disabled:opacity-70 disabled:cursor-not-allowed`}
				>
					<Save className="w-4 h-4" />
					{isSaved ? "Saved!" : "Save Calculation"}
				</button>
				<button
					onClick={onRestart}
					className={`w-full sm:w-auto flex items-center justify-center gap-2 px-8 py-3 text-sm font-semibold rounded-lg transition-colors ${
						isDark ? "bg-cyan-600 hover:bg-cyan-700 text-white" : "bg-cyan-500 hover:bg-cyan-600 text-white"
					}`}
				>
					<History className="w-4 h-4" />
					Start New Calculation
				</button>
			</div>
			{saveMessage && (
				<p className="text-center text-sm text-emerald-500 mt-4">{saveMessage}</p>
			)}
		</div>
	);
}
