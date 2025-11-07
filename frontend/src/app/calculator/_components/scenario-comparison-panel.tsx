"use client";

import { useMemo } from "react";
import {
    AlertTriangle,
    Crown,
    Info,
    Loader2,
    Plane,
    Ship,
    Truck,
} from "lucide-react";

import { RiskAssessmentPanel } from "./risk-assessment-panel";
import { NewsImpactBanner } from "./news-impact-banner";

import { NumberTicker } from "@/components/ui/number-ticker";
import {
    CostBreakdown,
    type CostBreakdownItem,
} from "@/features/tariff-calculator/components/cost-breakdown";
import type { ShippingInfoForm } from "@/features/tariff-calculator/schema/calculator-schema";

import type {
    ScenarioPresentation,
    SharedShippingData,
} from "./scenario-types";

interface ScenarioComparisonPanelProps {
    isDark: boolean;
    presentations: ScenarioPresentation[];
    sharedShippingData?: SharedShippingData | null;
    expandedMap: Record<string, string[]>;
    onExpandedChange: (scenarioId: string, ids: string[]) => void;
    onRestart: () => void;
    onSave: () => void;
    isSaved: boolean;
    saveMessage: string;
    bestScenarioId: string | null;
    discovering: boolean;
    discoverySummary?: { completed: number; total: number; truncated: boolean } | null;
    stageSteps?: Array<{ step: number; total: number; message: string }>;
    importIso3?: string;
}

const methodIcons: Record<
    ShippingInfoForm["shippingMethod"],
    typeof Truck
> = {
    air: Plane,
    sea: Ship,
    land: Truck,
};

const formatMoney = (value: number) =>
    value.toLocaleString(undefined, { style: "currency", currency: "USD" });

const metricPalette = [
    { key: "totalDuty", label: "Import Duties", color: "bg-sky-500" },
    { key: "customsFees", label: "Customs Fees", color: "bg-blue-500" },
    { key: "freightCost", label: "Freight", color: "bg-emerald-500" },
    { key: "insuranceCost", label: "Freight Insurance", color: "bg-teal-500" },
] as const;

type ReadyPresentation = ScenarioPresentation & {
    metrics: NonNullable<ScenarioPresentation["metrics"]>;
};

const byGrandTotalAsc = (
    a: ReadyPresentation,
    b: ReadyPresentation,
) => a.metrics.grandTotal - b.metrics.grandTotal;

const toPercent = (value: number, total: number) =>
    total > 0 ? Math.max(0, (value / total) * 100) : 0;

const deltaLabel = (value: number) => {
    if (Math.abs(value) < 0.01) return "—";
    const prefix = value > 0 ? "+" : "−";
    return `${prefix}${formatMoney(Math.abs(value))}`;
};

export function ScenarioComparisonPanel({
    isDark,
    presentations,
    sharedShippingData,
    expandedMap,
    onExpandedChange,
    onRestart,
    onSave,
    isSaved,
    saveMessage,
    bestScenarioId,
    discovering,
    discoverySummary,
    stageSteps = [],
    importIso3,
}: ScenarioComparisonPanelProps) {
    const readyEntries = useMemo(
        () =>
            presentations.filter(
                (entry): entry is ReadyPresentation =>
                    entry.scenario.status === "ready" && Boolean(entry.metrics),
            ),
        [presentations],
    );

    const sortedReady = useMemo(
        () => [...readyEntries].sort(byGrandTotalAsc),
        [readyEntries],
    );

    const bestReady = sortedReady.find(
        (entry) => entry.scenario.scenarioId === bestScenarioId,
    ) ?? sortedReady[0];

    const maxTotal = sortedReady.reduce(
        (max, entry) => Math.max(max, entry.metrics.grandTotal),
        0,
    );

    const chipClasses = `inline-flex items-center gap-2 rounded-full border px-3 py-1 text-xs font-medium ${isDark
        ? "border-gray-700 bg-gray-800/80 text-gray-200"
        : "border-gray-200 bg-gray-50 text-gray-700"
        }`;

    const containerClasses = `p-8 mt-8 border rounded-3xl shadow-xl transition-all ${isDark ? "bg-gray-950/70 border-gray-800" : "bg-white border-gray-200"
        }`;

    const hasReadyScenario = readyEntries.length > 0;
    const showWinnerBanner = hasReadyScenario && readyEntries.length > 1;
    const showDetailedBreakdowns = presentations.length > 1;
    const progressLabel = discoverySummary && discoverySummary.total > 0
        ? `${discoverySummary.completed}/${discoverySummary.total}`
        : null;

    return (
        <div className={containerClasses}>
            <header className="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
                <div>
                    <h3
                        className={`text-2xl font-semibold ${isDark ? "text-white" : "text-gray-900"
                            }`}
                    >
                        Scenario Comparison
                    </h3>
                    <p
                        className={`text-sm ${isDark ? "text-gray-400" : "text-gray-600"
                            }`}
                    >
                        Visualise how duties, customs fees, and logistics combine to build
                        the total landed cost. The best option is highlighted below.
                    </p>
                </div>

                {sharedShippingData ? (
                    <div className="flex flex-wrap items-center gap-2">
                        <span className={chipClasses}>
                            <span className="font-semibold">Weight</span>
                            {sharedShippingData.weightKg} kg
                        </span>
                        <span className={chipClasses}>
                            <span className="font-semibold">Volume</span>
                            {sharedShippingData.volumeCubicMeters} m³
                        </span>
                        {(["isHazardous", "isRefrigerated", "isFragile"] as const)
                            .filter((key) => sharedShippingData[key] === "yes")
                            .map((key) => (
                                <span key={key} className={chipClasses}>
                                    Special: {key.replace("is", "")}
                                </span>
                            ))}
                    </div>
                ) : null}
            </header>
                {sharedShippingData ? (
                    <div className="flex flex-wrap items-center gap-2">
                        <span className={chipClasses}>
                            <span className="font-semibold">Weight</span>
                            {sharedShippingData.weightKg} kg
                        </span>
                        <span className={chipClasses}>
                            <span className="font-semibold">Volume</span>
                            {sharedShippingData.volumeCubicMeters} m³
                        </span>
                        {(["isHazardous", "isRefrigerated", "isFragile"] as const)
                            .filter((key) => sharedShippingData[key] === "yes")
                            .map((key) => (
                                <span key={key} className={chipClasses}>
                                    Special: {key.replace("is", "")}
                                </span>
                            ))}
                    </div>
                ) : null}
            </header>

            {stageSteps.length > 0 ? (
                <div className={`mt-5 rounded-xl border px-4 py-3 text-xs ${isDark
                    ? "border-cyan-700/40 bg-cyan-950/30 text-cyan-100"
                    : "border-cyan-200 bg-cyan-50 text-cyan-700"
                    }`}
                >
                    <p className="mb-2 font-semibold tracking-wide">Discovery Progress</p>
                    <ol className="space-y-1">
                        {stageSteps
                            .slice()
                            .sort((a, b) => a.step - b.step)
                            .map((stage) => (
                                <li key={`${stage.step}-${stage.message}`}>
                                    <span className="font-medium">
                                        Step {stage.step}/{stage.total}
                                    </span>{" "}
                                    <span className="opacity-80">{stage.message}</span>
                                </li>
                            ))}
                    </ol>
                </div>
            ) : null}
            {stageSteps.length > 0 ? (
                <div className={`mt-5 rounded-xl border px-4 py-3 text-xs ${isDark
                        ? "border-cyan-700/40 bg-cyan-950/30 text-cyan-100"
                        : "border-cyan-200 bg-cyan-50 text-cyan-700"
                    }`}
                >
                    <p className="mb-2 font-semibold tracking-wide">Discovery Progress</p>
                    <ol className="space-y-1">
                        {stageSteps
                            .slice()
                            .sort((a, b) => a.step - b.step)
                            .map((stage) => (
                                <li key={`${stage.step}-${stage.message}`}>
                                    <span className="font-medium">
                                        Step {stage.step}/{stage.total}
                                    </span>{" "}
                                    <span className="opacity-80">{stage.message}</span>
                                </li>
                            ))}
                    </ol>
                </div>
            ) : null}

            {discovering && !hasReadyScenario ? (
                <div
                    className={`mt-6 flex items-center gap-3 rounded-xl border px-4 py-3 text-sm ${isDark
                        ? "border-cyan-700/50 bg-cyan-950/40 text-cyan-100"
                        : "border-cyan-200 bg-cyan-50 text-cyan-700"
                        }`}
                >
                    <Loader2 className="h-4 w-4 animate-spin" />
                    <div>
                        <p className="font-semibold">Searching for cost-effective routes…</p>
                        <p className="text-xs opacity-80">
                            We’ll surface options as soon as the backend finishes each evaluation.
                            {progressLabel ? ` (${progressLabel})` : ""}
                        </p>
                    </div>
                </div>
            ) : null}
            {discovering && hasReadyScenario ? (
                <div
                    className={`mt-6 flex items-center gap-2 rounded-xl border px-3 py-2 text-xs ${isDark
                        ? "border-cyan-700/40 bg-cyan-950/30 text-cyan-100"
                        : "border-cyan-200 bg-cyan-50 text-cyan-700"
                        }`}
                >
                    <Loader2 className="h-3.5 w-3.5 animate-spin" />
                    <span>
                        Still evaluating additional routes
                        {progressLabel ? ` (${progressLabel})` : ""}; the table will
                        update as cheaper options appear.
                    </span>
                </div>
            ) : null}

            {!hasReadyScenario && !discovering ? (
                <div
                    className={`mt-10 rounded-2xl border border-dashed p-8 text-center text-sm ${isDark ? "border-gray-700 text-gray-300" : "border-gray-300 text-gray-600"
                        }`}
                >
                    <p>Add at least one valid scenario and run the comparison to see a full breakdown.</p>
                </div>
            ) : null}

            {hasReadyScenario && bestReady ? (
                <section className="mt-8">
                    <div
                        className={`grid gap-6 lg:grid-cols-[minmax(0,1.75fr)_minmax(0,1fr)] rounded-3xl border p-6 md:p-8 ${isDark
                            ? "border-emerald-700/40 bg-gradient-to-br from-emerald-950/60 via-slate-950/40 to-cyan-950/60"
                            : "border-emerald-200 bg-gradient-to-br from-emerald-50 via-white to-cyan-50"
                            }`}
                    >
                        <div className="space-y-6">
                            <div className="flex flex-wrap items-start justify-between gap-4">
                                <div>
                                    {showWinnerBanner ? (
                                        <p
                                            className={`text-xs uppercase tracking-wide ${isDark ? "text-emerald-200" : "text-emerald-700"
                                                }`}
                                        >
                                            Best total landed cost
                                        </p>
                                    ) : null}
                                    <h4
                                        className={`text-xl font-semibold ${isDark ? "text-white" : "text-gray-900"
                                            }`}
                                    >
                                        {bestReady.scenario.name}
                                    </h4>
                                    <p
                                        className={`text-sm ${isDark ? "text-gray-300" : "text-gray-600"
                                            }`}
                                    >
                                        {bestReady.tradeRouteLabel} •{" "}
                                        {bestReady.scenario.shippingMethod.toUpperCase()}
                                    </p>
                                </div>
                                {showWinnerBanner ? (
                                    <div
                                        className={`inline-flex items-center gap-2 rounded-full px-3 py-1 text-xs font-medium ${isDark
                                            ? "bg-emerald-900/60 text-emerald-100"
                                            : "bg-emerald-100 text-emerald-700"
                                            }`}
                                    >
                                        <Crown className="w-4 h-4" />
                                        Best option
                                    </div>
                                ) : null}
                            </div>

                            <div>
                                <p
                                    className={`text-xs uppercase tracking-wide ${isDark ? "text-emerald-200/80" : "text-emerald-600"
                                        }`}
                                >
                                    Total landing cost
                                </p>
                                <div
                                    className={`mt-2 flex items-end gap-2 text-4xl font-bold ${isDark ? "text-white" : "text-gray-900"
                                        }`}
                                >
                                    <span className="text-3xl">$</span>
                                    <NumberTicker
                                        value={bestReady.metrics.grandTotal}
                                        decimalPlaces={2}
                                        className="leading-none"
                                        style={{ color: isDark ? "#ffffff" : "#111827" }}
                                    />
                                </div>
                                <p
                                    className={`mt-2 text-sm ${isDark ? "text-gray-300" : "text-gray-600"
                                        }`}
                                >
                                    Includes duties, customs fees, freight, insurance, and the value of goods.
                                </p>
                                {discoverySummary ? (
                                    <p
                                        className={`mt-2 text-xs ${isDark ? "text-emerald-200/80" : "text-emerald-700"
                                            }`}
                                    >
                                        Evaluated {discoverySummary.completed} of {discoverySummary.total} scenario
                                        {discoverySummary.total === 1 ? "" : "s"}
                                        {discoverySummary.truncated ? " (more available on demand)" : ""}.
                                    </p>
                                ) : null}
                            </div>

                            <div className="space-y-3">
                                <p
                                    className={`flex items-center gap-2 text-xs uppercase tracking-wide ${isDark ? "text-emerald-200/80" : "text-emerald-600"
                                        }`}
                                >
                                    <Info className="w-4 h-4" />
                                    Cost composition
                                </p>
                                <div
                                    className={`flex h-3 overflow-hidden rounded-full ${isDark ? "bg-gray-900/80" : "bg-gray-100"
                                        }`}
                                >
                                    {metricPalette.map(({ key, color }) => {
                                        const segmentValue = bestReady.metrics[key];
                                        const width = toPercent(
                                            segmentValue,
                                            bestReady.metrics.grandTotal,
                                        );
                                        return (
                                            <div
                                                key={key}
                                                className={`${color} transition-all`}
                                                style={{ width: `${width}%` }}
                                            />
                                        );
                                    })}
                                </div>
                                <div className="grid gap-3 sm:grid-cols-2">
                                    {metricPalette.map(({ key, label, color }) => (
                                        <div
                                            key={key}
                                            className={`flex items-center justify-between rounded-lg border px-3 py-2 text-sm ${isDark
                                                ? "border-white/10 bg-black/20 text-gray-200"
                                                : "border-gray-200 bg-white text-gray-700"
                                                }`}
                                        >
                                            <span className="flex items-center gap-2">
                                                <span
                                                    className={`inline-block size-2.5 rounded-full ${color}`}
                                                />
                                                {label}
                                            </span>
                                            <span className="font-semibold">
                                                {formatMoney(bestReady.metrics[key])}
                                            </span>
                                        </div>
                                    ))}
                                </div>
                            </div>
                        </div>

                        {showWinnerBanner ? (
                            <div
                                className={`rounded-2xl border p-4 md:p-6 ${isDark
                                    ? "border-white/10 bg-black/30"
                                    : "border-white bg-white/80 backdrop-blur"
                                    }`}
                            >
                                <h5
                                    className={`mb-4 text-sm font-semibold uppercase tracking-wide ${isDark ? "text-gray-200" : "text-gray-700"
                                        }`}
                                >
                                    Why this scenario wins
                                </h5>
                                <ul className="space-y-3 text-sm">
                                    {metricPalette.map(({ key, label }) => {
                                        const bestValue = bestReady.metrics[key];
                                        const secondBest = sortedReady[1]?.metrics[key];
                                        const delta =
                                            secondBest != null ? bestValue - secondBest : 0;
                                        return (
                                            <li
                                                key={key}
                                                className={`flex items-start justify-between gap-3 ${isDark ? "text-gray-200" : "text-gray-700"
                                                    }`}
                                            >
                                                <span>{label}</span>
                                                <span
                                                    className={`font-semibold ${delta <= 0
                                                        ? isDark
                                                            ? "text-emerald-300"
                                                            : "text-emerald-600"
                                                        : isDark
                                                            ? "text-red-300"
                                                            : "text-rose-600"
                                                        }`}
                                                >
                                                    {deltaLabel(delta)}
                                                </span>
                                            </li>
                                        );
                                    })}
                                </ul>
                                <p
                                    className={`mt-6 text-xs ${isDark ? "text-gray-400" : "text-gray-500"
                                        }`}
                                >
                                    Compare the breakdown below to see which inputs drive duty
                                    changes. Expand each section for formulas and references.
                                </p>
                            </div>
                        ) : (
                            <div
                                className={`rounded-2xl border p-4 md:p-6 text-sm ${isDark
                                    ? "border-white/10 bg-black/30 text-gray-200"
                                    : "border-white bg-white/80 backdrop-blur text-gray-700"
                                    }`}
                            >
                                <p>
                                    Review the cost composition to understand how duties, customs
                                    fees, freight, and insurance combine for this shipment. Expand
                                    the breakdown below for formulas and references.
                                </p>
                            </div>
                        )}
                    </div>

                    {/* Display risk assessment panel for best option */}
                    {bestReady.scenario.result?.risk && (
                        <div className="mt-6 rounded-2xl border border-dashed p-4 md:p-6">
                            <h5
                                className={`text-sm font-semibold uppercase tracking-wide mb-4 ${isDark ? "text-gray-300" : "text-gray-600"
                                    }`}
                            >
                                Risk Assessment — {bestReady.scenario.name}
                            </h5>
                            <RiskAssessmentPanel
                                isDark={isDark}
                                riskAssessment={bestReady.scenario.result.risk}
                            />
                        </div>
                    )}

                    {/* Highlighted news impact for best scenario */}
                    {bestReady.scenario.result &&
                        importIso3 &&
                        bestReady.scenario.exportCountry && (
                            <div className="mt-6">
                                <NewsImpactBanner
                                    htsCode={bestReady.scenario.result.tariff.htsCode}
                                    importIso3={importIso3}
                                    exportIso3={bestReady.scenario.exportCountry}
                                    currentTotalDuty={bestReady.metrics.totalDuty}
                                    isDark={isDark}
                                />
                            </div>
                        )}

                    <div className="mt-8 rounded-2xl border border-dashed p-4 md:p-6">
                        <h5
                            className={`text-sm font-semibold uppercase tracking-wide ${isDark ? "text-gray-300" : "text-gray-600"
                                }`}
                        >
                            Detailed breakdown — {bestReady.scenario.name}
                        </h5>
                        <div className="mt-4">
                            <CostBreakdown
                                items={
                                    bestReady.metrics.breakdownItems as CostBreakdownItem[]
                                }
                                openValues={expandedMap[`${bestReady.scenario.scenarioId}-best`] ?? []}
                                onOpenChange={(ids) =>
                                    onExpandedChange(`${bestReady.scenario.scenarioId}-best`, ids)
                                }
                            />
                        </div>
                    </div>
                </section>
            ) : null}

            {hasReadyScenario && readyEntries.length > 1 ? (
                <section className="mt-10 space-y-6">
                    <div className="flex items-center justify-between gap-3">
                        <h4
                            className={`text-lg font-semibold ${isDark ? "text-white" : "text-gray-900"
                                }`}
                        >
                            Compare all scenarios
                        </h4>
                        <p
                            className={`text-xs ${isDark ? "text-gray-400" : "text-gray-500"
                                }`}
                        >
                            Rows are sorted by total landed cost. Values show variance versus
                            the best option.
                        </p>
                    </div>

                    <div
                        className={`overflow-hidden rounded-2xl border ${isDark ? "border-gray-800" : "border-gray-200"
                            }`}
                    >
                        <div
                            className={`grid grid-cols-[1.5fr_repeat(4,1fr)_1.2fr] gap-4 px-4 py-3 text-xs font-medium uppercase tracking-wide ${isDark ? "bg-gray-900 text-gray-300" : "bg-gray-50 text-gray-600"
                                }`}
                        >
                            <span>Scenario</span>
                            {metricPalette.map(({ label }) => (
                                <span key={label} className="text-right">
                                    {label}
                                </span>
                            ))}
                            <span className="text-right">Total</span>
                        </div>

                        <div className="divide-y divide-gray-200/60 dark:divide-white/10">
                            {sortedReady.map((entry) => {
                                const isBest = entry.scenario.scenarioId === bestReady?.scenario.scenarioId;
                                return (
                                    <div
                                        key={entry.scenario.scenarioId}
                                        className={`grid items-center gap-4 px-4 py-4 text-sm md:grid-cols-[1.5fr_repeat(4,1fr)_1.2fr] ${isDark ? "bg-gray-950/60 text-gray-200" : "bg-white"
                                            }`}
                                    >
                                        <div className="space-y-1">
                                            <p className="font-semibold">{entry.scenario.name}</p>
                                            <p className="text-xs text-muted-foreground">
                                                {entry.tradeRouteLabel} •{" "}
                                                {entry.scenario.shippingMethod.toUpperCase()}
                                            </p>
                                        </div>
                                        {metricPalette.map(({ key }) => (
                                            <div
                                                key={key}
                                                className="text-right font-medium tabular-nums"
                                            >
                                                <div>{formatMoney(entry.metrics[key])}</div>
                                                <div
                                                    className={`text-xs ${isDark ? "text-emerald-200/80" : "text-emerald-600"
                                                        }`}
                                                >
                                                    {deltaLabel(
                                                        entry.metrics[key] - bestReady.metrics[key],
                                                    )}
                                                </div>
                                            </div>
                                        ))}
                                        <div className="text-right">
                                            <div className="flex items-center justify-end gap-2">
                                                {isBest ? (
                                                    <span
                                                        className={`inline-flex items-center gap-1 rounded-full px-2 py-0.5 text-xs font-medium ${isDark
                                                            ? "bg-emerald-900/80 text-emerald-100"
                                                            : "bg-emerald-100 text-emerald-700"
                                                            }`}
                                                    >
                                                        <Crown className="h-3 w-3" />
                                                        Best
                                                    </span>
                                                ) : null}
                                                <span className="font-semibold tabular-nums">
                                                    {formatMoney(entry.metrics.grandTotal)}
                                                </span>
                                            </div>
                                            <div
                                                className={`text-xs ${isDark ? "text-emerald-200/80" : "text-emerald-600"
                                                    }`}
                                            >
                                                {deltaLabel(
                                                    entry.metrics.grandTotal -
                                                    bestReady.metrics.grandTotal,
                                                )}
                                            </div>
                                            <div
                                                className={`mt-2 h-1.5 rounded-full ${isDark ? "bg-gray-800" : "bg-gray-200"
                                                    }`}
                                            >
                                                <div
                                                    className="h-full rounded-full bg-cyan-500"
                                                    style={{
                                                        width: `${toPercent(
                                                            entry.metrics.grandTotal,
                                                            maxTotal,
                                                        )}%`,
                                                    }}
                                                />
                                            </div>
                                        </div>
                                    </div>
                                );
                            })}
                        </div>
                    </div>
                </section>
            ) : null}

            {showDetailedBreakdowns ? (
                <section className="mt-10 space-y-6">
                    <h4
                        className={`text-lg font-semibold ${isDark ? "text-white" : "text-gray-900"
                            }`}
                    >
                        Detailed scenario breakdowns
                    </h4>
                    <div className="grid gap-6 lg:grid-cols-2">
                        {presentations.map((entry) => {
                            const Icon = methodIcons[entry.scenario.shippingMethod];
                            const expandedIds = expandedMap[entry.scenario.scenarioId] ?? [];

                            if (entry.scenario.status === "loading") {
                                return (
                                    <div
                                        key={entry.scenario.scenarioId}
                                        className={`rounded-2xl border p-6 ${isDark
                                            ? "border-gray-800 bg-gray-950/60"
                                            : "border-gray-200 bg-white"
                                            }`}
                                    >
                                        <div className="flex items-center gap-3 text-sm font-semibold">
                                            <Loader2 className="h-4 w-4 animate-spin" />
                                            Calculating {entry.scenario.name}…
                                        </div>
                                    </div>
                                );
                            }

                            if (entry.scenario.status === "error") {
                                return (
                                    <div
                                        key={entry.scenario.scenarioId}
                                        className={`rounded-2xl border p-6 ${isDark
                                            ? "border-red-700/40 bg-red-950/40"
                                            : "border-red-200 bg-red-50"
                                            }`}
                                    >
                                        <div className="flex items-start gap-3 text-sm">
                                            <AlertTriangle className="mt-0.5 h-5 w-5" />
                                            <div>
                                                <p className="font-semibold">{entry.scenario.name}</p>
                                                <p className="text-xs">
                                                    {entry.scenario.error ||
                                                        "Unexpected error occurred while calculating this scenario."}
                                                </p>
                                            </div>
                                        </div>
                                    </div>
                                );
                            }

                            if (!entry.metrics) {
                                return null;
                            }

                            const isBest =
                                bestReady?.scenario.scenarioId === entry.scenario.scenarioId;

                            return (
                                <div
                                    key={entry.scenario.scenarioId}
                                    className={`flex flex-col gap-4 rounded-2xl border p-6 ${isDark
                                        ? "border-gray-800 bg-gray-950/60"
                                        : "border-gray-200 bg-white"
                                        }`}
                                >
                                    <header className="flex items-start justify-between gap-3">
                                        <div>
                                            <p
                                                className={`text-sm font-semibold ${isDark ? "text-white" : "text-gray-900"
                                                    }`}
                                            >
                                                {entry.scenario.name}
                                            </p>
                                            <p className="text-xs text-muted-foreground">
                                                {entry.tradeRouteLabel}
                                            </p>
                                        </div>
                                        <div
                                            className={`inline-flex items-center gap-2 rounded-full px-3 py-1 text-xs font-medium ${isDark
                                                ? "bg-gray-900 text-gray-300"
                                                : "bg-gray-50 text-gray-600"
                                                }`}
                                        >
                                            <Icon className="w-3.5 h-3.5" />
                                            {entry.scenario.shippingMethod.toUpperCase()}
                                        </div>
                                    </header>

                                    <div className="flex flex-wrap items-center justify-between gap-3">
                                        <div>
                                            <p className="text-xs uppercase tracking-wide text-muted-foreground">
                                                Total landing cost
                                            </p>
                                            <p className="text-xl font-semibold tabular-nums">
                                                {formatMoney(entry.metrics.grandTotal)}
                                            </p>
                                        </div>
                                        {isBest ? (
                                            <span
                                                className={`inline-flex items-center gap-1 rounded-full px-3 py-1 text-xs font-semibold ${isDark
                                                    ? "bg-emerald-900/80 text-emerald-100"
                                                    : "bg-emerald-100 text-emerald-700"
                                                    }`}
                                            >
                                                <Crown className="h-3.5 w-3.5" />
                                                Best pick
                                            </span>
                                        ) : (
                                            <span className="text-xs text-muted-foreground">
                                                Δ vs best:{" "}
                                                {deltaLabel(
                                                    entry.metrics.grandTotal -
                                                    (bestReady?.metrics.grandTotal ?? 0),
                                                )}
                                            </span>
                                        )}
                                    </div>

                                    <div className="grid grid-cols-2 gap-3 text-sm text-muted-foreground">
                                        {metricPalette.map(({ key, label }) => (
                                            <div key={key}>
                                                <p className="text-xs uppercase tracking-wide">
                                                    {label}
                                                </p>
                                                <p className="font-semibold text-foreground">
                                                    {entry.metrics ? formatMoney(entry.metrics[key]) : "—"}
                                                </p>
                                            </div>
                                        ))}
                                    </div>

                                    {/* Scenario-specific trade news impact */}
                                    {entry.scenario.result &&
                                        importIso3 &&
                                        entry.scenario.exportCountry && (
                                            <NewsImpactBanner
                                                htsCode={entry.scenario.result.tariff.htsCode}
                                                importIso3={importIso3}
                                                exportIso3={entry.scenario.exportCountry}
                                                currentTotalDuty={entry.metrics.totalDuty}
                                                isDark={isDark}
                                            />
                                        )}

                                    <CostBreakdown
                                        items={entry.metrics.breakdownItems as CostBreakdownItem[]}
                                        openValues={expandedIds}
                                        onOpenChange={(ids) =>
                                            onExpandedChange(entry.scenario.scenarioId, ids)
                                        }
                                    />
                                </div>
                            );
                        })}
                    </div>
                </section>
            ) : null}

            <CostBreakdown
                items={entry.metrics.breakdownItems as CostBreakdownItem[]}
                openValues={expandedIds}
                onOpenChange={(ids) =>
                    onExpandedChange(entry.scenario.scenarioId, ids)
                }
            />
        </div>
    );
})}
                </div >
            </section >

    <footer className="mt-10 flex flex-col gap-4 border-t border-dashed pt-6 sm:flex-row sm:items-center sm:justify-center">
        <button
            onClick={onSave}
            disabled={isSaved || !hasReadyScenario}
            className={`w-full sm:w-auto flex items-center justify-center gap-2 px-8 py-3 text-sm font-semibold rounded-lg transition-all ${isSaved
                ? isDark
                    ? "bg-emerald-600 text-white"
                    : "bg-emerald-500 text-white"
                : isDark
                    ? "bg-gray-800 hover:bg-gray-700 text-white"
                    : "bg-gray-900 hover:bg-black text-white"
                } disabled:opacity-60 disabled:cursor-not-allowed`}
        >
            {isSaved ? "Saved" : "Save Scenario Set"}
        </button>
        <button
            onClick={onRestart}
            className={`w-full sm:w-auto flex items-center justify-center gap-2 px-8 py-3 text-sm font-semibold rounded-lg transition-colors ${isDark
                ? "bg-cyan-600 hover:bg-cyan-700 text-white"
                : "bg-cyan-500 hover:bg-cyan-600 text-white"
                }`}
        >
            Start New Calculation
        </button>
    </footer>
{
    saveMessage && (
        <p className="mt-2 text-center text-sm text-emerald-500">
            {saveMessage}
        </p>
    )
}
        </div >
    );
}
