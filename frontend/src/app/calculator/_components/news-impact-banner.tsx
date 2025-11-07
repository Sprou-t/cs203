"use client";

import {
	AlertTriangle,
	ArrowDownRight,
	ArrowUpRight,
	Calendar,
	ExternalLink,
	TrendingDown,
	TrendingUp,
} from "lucide-react";
import { useNewsImpactQuery } from "@/lib/api-hooks";
import type { NewsImpactDTO } from "@/lib/api-client";

interface NewsImpactBannerProps {
	htsCode: string;
	importIso3: string;
	exportIso3: string;
	currentTotalDuty: number;
	isDark: boolean;
}

export function NewsImpactBanner({
	htsCode,
	importIso3,
	exportIso3,
	currentTotalDuty,
	isDark,
}: NewsImpactBannerProps) {
	const {
		data: impacts,
		isLoading,
		error,
	} = useNewsImpactQuery(htsCode, importIso3, exportIso3, currentTotalDuty);

	// Don't show anything while loading or if there are no impacts
	if (isLoading || !impacts || impacts.length === 0) {
		return null;
	}

	if (error) {
		return (
			<div
				className={`mb-6 rounded-xl border p-4 ${
					isDark
						? "border-red-500/40 bg-red-500/10 text-red-300"
						: "border-red-200 bg-red-50 text-red-700"
				}`}
			>
				<p className="text-sm">Unable to load news impact analysis</p>
			</div>
		);
	}

	return (
		<div className="mb-6 space-y-3">
			<div className="flex items-center gap-2">
				<AlertTriangle
					className={`h-5 w-5 ${isDark ? "text-amber-400" : "text-amber-600"}`}
				/>
				<h4
					className={`text-lg font-semibold ${isDark ? "text-white" : "text-gray-900"}`}
				>
					Trade News Impact Analysis
				</h4>
			</div>

			<div className="space-y-3">
				{impacts.map((impact) => (
					<NewsImpactCard key={impact.newsId} impact={impact} isDark={isDark} />
				))}
			</div>
		</div>
	);
}

interface NewsImpactCardProps {
	impact: NewsImpactDTO;
	isDark: boolean;
}

function NewsImpactCard({ impact, isDark }: NewsImpactCardProps) {
	const urgencyConfig = {
		urgent: {
			bg: isDark
				? "border-red-500/40 bg-red-500/10"
				: "border-red-200 bg-red-50",
			text: isDark ? "text-red-300" : "text-red-700",
			badge: isDark ? "bg-red-600 text-white" : "bg-red-500 text-white",
			label: "URGENT",
		},
		high: {
			bg: isDark
				? "border-orange-500/40 bg-orange-500/10"
				: "border-orange-200 bg-orange-50",
			text: isDark ? "text-orange-300" : "text-orange-700",
			badge: isDark ? "bg-orange-600 text-white" : "bg-orange-500 text-white",
			label: "HIGH",
		},
		medium: {
			bg: isDark
				? "border-yellow-500/40 bg-yellow-500/10"
				: "border-yellow-200 bg-yellow-50",
			text: isDark ? "text-yellow-300" : "text-yellow-700",
			badge: isDark ? "bg-yellow-600 text-white" : "bg-yellow-500 text-white",
			label: "MEDIUM",
		},
		low: {
			bg: isDark
				? "border-blue-500/40 bg-blue-500/10"
				: "border-blue-200 bg-blue-50",
			text: isDark ? "text-blue-300" : "text-blue-700",
			badge: isDark ? "bg-blue-600 text-white" : "bg-blue-500 text-white",
			label: "LOW",
		},
	};

	const config =
		urgencyConfig[impact.urgencyLevel as keyof typeof urgencyConfig];

	// NEGATIVE direction = tariff increase (costs go UP)
	// POSITIVE direction = tariff decrease (costs go DOWN)
	const isCostIncrease = impact.affectedDirection === "NEGATIVE";
	const changeSymbol = isCostIncrease ? "+" : "-";
	const changeIcon = isCostIncrease ? (
		<ArrowUpRight className="h-4 w-4" />
	) : (
		<ArrowDownRight className="h-4 w-4" />
	);
	const trendIcon = isCostIncrease ? (
		<TrendingUp className="h-4 w-4" />
	) : (
		<TrendingDown className="h-4 w-4" />
	);

	return (
		<div className={`rounded-xl border-l-4 p-4 ${config.bg}`}>
			<div className="flex items-start justify-between gap-3 mb-2">
				<h5 className={`font-semibold text-base ${config.text} flex-1`}>
					{impact.headline}
				</h5>
				<span className={`px-2 py-1 text-xs font-bold rounded ${config.badge}`}>
					{config.label}
				</span>
			</div>

			<p
				className={`text-sm mb-3 ${isDark ? "text-gray-300" : "text-gray-600"}`}
			>
				{impact.summary}
			</p>

			<div className="grid grid-cols-1 md:grid-cols-2 gap-3 mb-3">
				<div
					className={`flex items-center gap-2 text-sm font-medium ${
						isCostIncrease
							? isDark
								? "text-red-400"
								: "text-red-600"
							: isDark
								? "text-green-400"
								: "text-green-600"
					}`}
				>
					{changeIcon}
					<span>
						{changeSymbol}
						{impact.affectedPercentage}% predicted change
					</span>
				</div>

				<div
					className={`flex items-center gap-2 text-sm ${isDark ? "text-gray-300" : "text-gray-700"}`}
				>
					{trendIcon}
					<span>
						New duty estimate:{" "}
						<strong>${impact.predictedNewCost.toFixed(2)}</strong>
					</span>
				</div>
			</div>

			<div
				className={`text-xs space-y-1 ${isDark ? "text-gray-400" : "text-gray-500"}`}
			>
				<div className="flex items-center gap-2">
					<Calendar className="h-3 w-3" />
					<span>
						Effective: {new Date(impact.effectiveDate).toLocaleDateString()}
					</span>
				</div>
				<div>
					<span className="font-medium">Affected HTS codes: </span>
					{impact.matchedHtsCodes.join(", ")}
				</div>
			</div>

			{impact.userImpact && (
				<div
					className={`mt-3 pt-3 border-t text-sm ${
						isDark
							? "border-gray-600 text-gray-300"
							: "border-gray-200 text-gray-600"
					}`}
				>
					<p className="font-medium mb-1">Impact Analysis:</p>
					<p>{impact.userImpact}</p>
				</div>
			)}

			<a
				href={`/newsroom/${impact.newsId}`}
				className={`mt-3 inline-flex items-center gap-1 text-sm font-medium hover:underline ${
					isDark ? "text-cyan-400" : "text-cyan-600"
				}`}
				target="_blank"
			>
				View full analysis
				<ExternalLink className="h-3 w-3" />
			</a>
		</div>
	);
}
