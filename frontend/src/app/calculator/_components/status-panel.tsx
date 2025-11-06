"use client";

import { useEffect, useState } from "react";
import { Loader2 } from "lucide-react";

type StatusPanelProps = {
	isDark: boolean;
	loading: boolean;
	error: string | null;
	fieldErrors: Record<string, string> | null;
	progressMessage?: string;
};

const LOADING_MESSAGES = [
	"Reviewing product classification details...",
	"Matching duties and tariffs for selected trade route...",
	"Checking trade agreement eligibility and exemptions...",
	"Optimizing logistics scenarios against handling constraints...",
	"Finalizing duties, fees, and carrier comparisons...",
];

const STEP_INTERVAL_MS = 3000;

export function StatusPanel({
	isDark,
	loading,
	error,
	fieldErrors,
	progressMessage,
}: StatusPanelProps) {
	const [loadingStep, setLoadingStep] = useState(0);

	useEffect(() => {
		if (!loading) {
			setLoadingStep(0);
			return;
		}

		setLoadingStep(0);
		const intervalId = window.setInterval(() => {
			setLoadingStep((prev) => (prev + 1) % LOADING_MESSAGES.length);
		}, STEP_INTERVAL_MS);

		return () => {
			window.clearInterval(intervalId);
		};
	}, [loading]);

	const detailMessage = progressMessage && progressMessage.trim().length > 0
		? progressMessage
		: LOADING_MESSAGES[loadingStep];
	const progressPercent = Math.round(
		((loadingStep + 1) / LOADING_MESSAGES.length) * 100,
	);

	if (!loading && !error && !fieldErrors) {
		return null;
	}

	return (
		<div
			className={`p-4 mt-6 rounded-xl border shadow-sm ${
				isDark ? "bg-gray-800 border-gray-600" : "bg-white border-gray-200"
			}`}
		>
			{loading && (
				<div
					className={`space-y-3 ${
						isDark ? "text-white" : "text-gray-900"
					}`}
					aria-live="polite"
				>
					<div className="flex items-center gap-3">
						<Loader2 className="w-5 h-5 text-cyan-500 animate-spin" />
						<div>
							<p className="text-sm font-medium">
								Calculating tariff with optimal duty selection...
							</p>
							<p className="text-xs opacity-80">{detailMessage}</p>
						</div>
					</div>
					<div
						className={`h-1.5 w-full overflow-hidden rounded-full ${
							isDark ? "bg-gray-700" : "bg-cyan-100"
						}`}
					>
						<div
							className="h-full rounded-full bg-cyan-500 transition-all duration-700 ease-out"
							style={{ width: `${progressPercent}%` }}
						/>
					</div>
				</div>
			)}
			{error && (
				<div className="flex items-center gap-2 text-red-500">
					<span className="text-xl">⚠️</span>
					{error}
				</div>
			)}
			{fieldErrors && (
				<div className="mt-2">
					<div className={`font-semibold ${isDark ? "text-red-300" : "text-red-700"}`}>
						Validation errors:
					</div>
					<ul className={`mt-2 pl-4 ${isDark ? "text-red-300" : "text-red-700"}`}>
						{Object.entries(fieldErrors).map(([field, msg]) => (
							<li key={field} className="mb-1">
								<strong>{field}</strong>: {msg}
							</li>
						))}
					</ul>
				</div>
			)}
		</div>
	);
}
