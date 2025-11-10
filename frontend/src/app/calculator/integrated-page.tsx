"use client";

import { useUser } from "@clerk/nextjs";
import { useTheme } from "next-themes";
import { useEffect, useMemo, useRef, useState } from "react";
import { DynamicTariffForm } from "@/features/tariff-calculator/components/dynamic-tariff-form";
import type { ShippingInfoForm } from "@/features/tariff-calculator/schema/calculator-schema";
import {
    mapFormsToCalculateCustomsRequest,
    mapFormsToCalculateTariffRequest,
    mapFormsToInsuranceInfoRequest,
    mapFormsToShippingInfoRequest,
    mapFormsToRiskAssessRequest,
} from "@/features/tariff-calculator/utils/mappers";
import {
    mapDynamicFormToSchemas,
    type DynamicTariffForm as DynamicFormData,
} from "@/features/tariff-calculator/utils/dynamic-form-mapper";
import { useAuthorizedApi } from "@/lib/use-authorized-api";
import { useSaveCalculationMutation } from "@/lib/api-hooks";
import { PageHeader } from "./_components/page-header";
import { ProgressSteps, type ProgressStep } from "./_components/progress-steps";
import { StatusPanel } from "./_components/status-panel";
import { ProductSummaryCard } from "./_components/product-summary-card";
import { ScenarioPlanner } from "./_components/scenario-planner";
import { ScenarioComparisonPanel } from "./_components/scenario-comparison-panel";
import { SaveCalculationDialog } from "./_components/save-calculation-dialog";
import type { CostBreakdownItem } from "@/features/tariff-calculator/components/cost-breakdown";
import {
    createScenarioId,
    type ScenarioMetrics,
    type ScenarioPlannerSubmission,
    type ScenarioPresentation,
    type ScenarioState,
    type SharedShippingData,
} from "./_components/scenario-types";
import {
    CalculateCustomsResponse,
    ShippingInfoResponse,
    type CalculateTariffResponse,
    type InsuranceInfoResponse,
    type CheapestRouteDiscoveryRequest,
    type CheapestRouteDiscoveryResponse,
    type DiscoveryScenarioResult,
    type RiskAssessResponse,
} from "@/lib/api-client";
import { normalizeAgreementName } from "@/lib/agreement-normalizer";
import {
    Calculator,
    CheckCircle,
    FileText,
    Landmark,
    Scale,
    Ship,
    Shield,
    Truck,
} from "lucide-react";

// Money formatter
const formatMoney = (n: number | string | null | undefined) => {
    const num =
        typeof n === "string"
            ? Number(n)
            : typeof n === "number"
                ? n
                : n == null
                    ? 0
                    : Number(n);
    return num.toLocaleString(undefined, { style: "currency", currency: "USD" });
};

// Safe number helper
const toNumber = (v: unknown): number => {
    if (typeof v === "number" && Number.isFinite(v)) return v;
    if (typeof v === "string" && v.trim().length > 0) {
        const n = Number(v.replace(/,/g, ""));
        return Number.isFinite(n) ? n : 0;
    }
    return 0;
};

const COST_BREAKDOWN_SESSION_KEY = "tariffCalculator.scenarioCostBreakdownOpen";

const formatPercent = (
    value: number | null | undefined,
    minimumFractionDigits = 2,
    maximumFractionDigits = 2
) => {
    if (typeof value !== "number" || !Number.isFinite(value)) {
        return null;
    }

    return new Intl.NumberFormat(undefined, {
        style: "percent",
        minimumFractionDigits,
        maximumFractionDigits,
    }).format(value);
};

const formatNumber = (
    value: number | null | undefined,
    options?: Intl.NumberFormatOptions
) => {
    if (typeof value !== "number" || !Number.isFinite(value)) {
        return "—";
    }
    return new Intl.NumberFormat(undefined, {
        maximumFractionDigits: 2,
        ...options,
    }).format(value);
};

const formatTransportMode = (mode?: string | null) => {
    if (!mode) return "—";
    return mode.charAt(0).toUpperCase() + mode.slice(1);
};

const formatTitleCase = (value?: string | null) => {
    if (!value) return undefined;
    return value
        .replace(/_/g, " ")
        .toLowerCase()
        .replace(/\b\w/g, (char) => char.toUpperCase());
};

const MPF_MINIMUM = 32.71;
const MPF_MAXIMUM = 634.62;
const MPF_RATE = 0.003464;
const HMF_RATE = 0.00125;
const SCENARIO_PLANNER_FORM_ID = "scenario-planner-form";

const extractSharedShippingData = (
    shippingInfo: ShippingInfoForm
): SharedShippingData => ({
    volumeCubicMeters: shippingInfo.volumeCubicMeters,
    weightKg: shippingInfo.weightKg,
    isHazardous: shippingInfo.isHazardous,
    isRefrigerated: shippingInfo.isRefrigerated,
    isFragile: shippingInfo.isFragile,
});

type ScenarioComputationResult = {
    tariff: CalculateTariffResponse;
    customs: CalculateCustomsResponse;
    shipping: ShippingInfoResponse;
    insuranceDetails: InsuranceInfoResponse | null;
    insuranceCost: number | null;
};

const buildScenarioMetrics = (
    result: ScenarioComputationResult,
    shared: SharedShippingData | null | undefined
): ScenarioMetrics => {
    const { tariff, customs, shipping, insuranceDetails, insuranceCost } = result;

    const freightCost = toNumber(shipping.freightCost);
    const insuranceNum = toNumber(insuranceCost ?? 0);
    const goodsValue = toNumber(tariff.customsValue);
    const totalDuty = toNumber(tariff.totalDuty);
    const customsFees = toNumber(customs.total);

    const otherDutyKeys = [
        "section301Portion",
        "section232Portion",
        "safeguard201Portion",
        "antidumpingPortion",
        "countervailingPortion",
        "adCvdPortion",
    ] as const;

    const otherDutyLabels: Record<(typeof otherDutyKeys)[number], string> = {
        section301Portion: "Section 301",
        section232Portion: "Section 232",
        safeguard201Portion: "Safeguard 201",
        antidumpingPortion: "Antidumping",
        countervailingPortion: "Countervailing",
        adCvdPortion: "AD/CVD Combo",
    };

    const otherDutiesTotal = otherDutyKeys.reduce((sum, key) => {
        const value = (tariff as Record<string, unknown>)[key];
        return sum + toNumber(value);
    }, 0);

    const otherDutiesDataPoints = otherDutyKeys
        .map((key) => ({
            key,
            amount: toNumber((tariff as Record<string, unknown>)[key]),
        }))
        .filter((entry) => entry.amount > 0)
        .map((entry) => ({
            label: otherDutyLabels[entry.key] ?? entry.key,
            value: formatMoney(entry.amount),
        }));

    const grandTotal =
        goodsValue + totalDuty + customsFees + freightCost + insuranceNum;

    const isDutyFree =
        toNumber(tariff.adValPortion) === 0 &&
        toNumber(tariff.specificPortion) === 0 &&
        otherDutiesTotal === 0 &&
        totalDuty === 0;

    const items: CostBreakdownItem[] = [];

    // Import Duties - Ad Valorem
    const adValPortion = toNumber(tariff.adValPortion);
    if (adValPortion > 0 && goodsValue > 0) {
        const adValRate =
            goodsValue > 0 && Number.isFinite(adValPortion / goodsValue)
                ? adValPortion / goodsValue
                : undefined;
        items.push({
            id: "ad-valorem",
            title: "Ad Valorem Duty",
            amountLabel: formatMoney(adValPortion),
            icon: <Landmark className="size-5" />,
            subtitle: "Value-based duty",
            formula: (
                <div>
                    {(formatPercent(adValRate ?? null, 2, 4) || "Ad valorem rate") +
                        " × "}
                    {formatMoney(goodsValue)}
                </div>
            ),
            rateSource: (
                <div className="space-y-1">
                    <div>Based on HTS {tariff.htsCode}</div>
                    <div className="text-xs uppercase tracking-wide text-muted-foreground">
                        Agreement: {tariff.agreement || "Standard"}
                    </div>
                </div>
            ),
            reference: (
                <div>
                    Rate type {tariff.rateTypeCode || "N/A"}; US normal trade rate
                </div>
            ),
            dataPoints: [
                { label: "Customs Value", value: formatMoney(goodsValue) },
                {
                    label: "Ad Valorem Rate",
                    value: formatPercent(adValRate ?? null, 2, 4) || "—",
                },
            ],
        });
    }

    // Import Duties - Specific
    const specificPortion = toNumber(tariff.specificPortion);
    const quantity = toNumber((tariff as Record<string, unknown>)?.quantity);
    if (specificPortion > 0) {
        const perUnit = quantity > 0 ? specificPortion / quantity : undefined;
        items.push({
            id: "specific-duty",
            title: "Specific Duty",
            amountLabel: formatMoney(specificPortion),
            icon: <Scale className="size-5" />,
            subtitle: "Quantity-based duty",
            formula: (
                <div>
                    {(perUnit != null ? formatMoney(perUnit) : "Specific rate") + " × "}
                    {quantity > 0 ? `${formatNumber(quantity)} units` : "quantity"}
                </div>
            ),
            rateSource: (
                <div className="space-y-1">
                    <div>Specific rate from tariff measure</div>
                    <div className="text-xs uppercase tracking-wide text-muted-foreground">
                        Rate type {tariff.rateTypeCode || "N/A"}
                    </div>
                </div>
            ),
            reference: <div>HTS {tariff.htsCode}; US normal trade rate</div>,
            dataPoints:
                quantity > 0
                    ? [
                        { label: "Quantity", value: `${formatNumber(quantity)} units` },
                        {
                            label: "Per Unit Rate",
                            value: perUnit != null ? formatMoney(perUnit) : "—",
                        },
                    ]
                    : undefined,
        });
    }

    // Additional Duties
    if (otherDutiesTotal > 0) {
        items.push({
            id: "other-duties",
            title: "Additional Duties",
            amountLabel: formatMoney(otherDutiesTotal),
            icon: <Scale className="size-5" />,
            subtitle: "Section 301/232, AD/CVD",
            formula: (
                <div>Sum of special duty programs applied to HTS {tariff.htsCode}</div>
            ),
            rateSource: (
                <div className="space-y-1">
                    <div>Derived from tariff measure special duty provisions</div>
                    <div className="text-xs uppercase tracking-wide text-muted-foreground">
                        Rate type {tariff.rateTypeCode || "N/A"}
                    </div>
                </div>
            ),
            reference: <div>US trade remedy schedules (Sec. 301/232, AD/CVD)</div>,
            dataPoints:
                otherDutiesDataPoints.length > 0
                    ? otherDutiesDataPoints.map((entry) => ({
                        label: entry.label,
                        value: entry.value,
                    }))
                    : undefined,
        });
    }

    // MPF
    const mpfPortion = toNumber(customs.mpfPortion);
    const mpfBaseCalculated = goodsValue * MPF_RATE;
    const mpfIsMin = Math.abs(mpfPortion - MPF_MINIMUM) < 0.01;
    const mpfIsMax = Math.abs(mpfPortion - MPF_MAXIMUM) < 0.01;
    if (mpfPortion > 0) {
        const mpfRateDisplay = formatPercent(MPF_RATE, 4, 4) || "0.3464%";
        items.push({
            id: "mpf",
            title: "Merchandise Processing Fee (MPF)",
            amountLabel: formatMoney(mpfPortion),
            icon: <FileText className="size-5" />,
            formula: (
                <div>
                    {mpfRateDisplay} × {formatMoney(goodsValue)} ={" "}
                    {formatMoney(mpfBaseCalculated)}
                    {mpfIsMin || mpfIsMax ? " → statutory cap" : ""}
                </div>
            ),
            rateSource: (
                <div>
                    Statutory rate 0.3464% (min ${MPF_MINIMUM.toFixed(2)}, max $
                    {MPF_MAXIMUM.toFixed(2)})
                </div>
            ),
            reference: <div>19 CFR §24.23 (c)(1); US Customs MPF</div>,
            dataPoints: [
                {
                    label: "Rate",
                    value: mpfRateDisplay,
                },
                {
                    label: "Base",
                    value: formatMoney(goodsValue),
                },
                {
                    label: "Calculated",
                    value: formatMoney(mpfBaseCalculated),
                },
                {
                    label: "Cap Applied",
                    value: mpfIsMin
                        ? `Minimum $${MPF_MINIMUM.toFixed(2)}`
                        : mpfIsMax
                            ? `Maximum $${MPF_MAXIMUM.toFixed(2)}`
                            : "No",
                },
            ],
        });
    }

    // HMF
    const hmfPortion = toNumber(customs.hmfPortion);
    if (hmfPortion > 0) {
        const transportMode = formatTransportMode(shipping.transportMode);
        items.push({
            id: "hmf",
            title: "Harbor Maintenance Fee (HMF)",
            amountLabel: formatMoney(hmfPortion),
            icon: <Ship className="size-5" />,
            subtitle: "Applies to ocean freight",
            formula: (
                <div>
                    {(formatPercent(HMF_RATE, 3, 3) || "0.125%") + " × "}
                    {formatMoney(goodsValue)}
                </div>
            ),
            rateSource: (
                <div>Harbor Maintenance Tax rate for {transportMode} shipments</div>
            ),
            reference: <div>26 U.S.C. §4461; Harbor Maintenance Tax</div>,
            dataPoints: [{ label: "Transport Mode", value: transportMode }],
        });
    }

    // Freight
    const shippingWeight = shared ? toNumber(shared.weightKg) : undefined;
    const shippingVolume = shared
        ? toNumber(shared.volumeCubicMeters)
        : undefined;
    const freightWeight =
        toNumber((shipping as Record<string, unknown>)?.weightKg) ||
        shippingWeight ||
        undefined;
    const freightVolume =
        toNumber((shipping as Record<string, unknown>)?.volumeCubicMeters) ||
        shippingVolume ||
        undefined;

    items.push({
        id: "freight",
        title: "Freight",
        amountLabel: formatMoney(freightCost),
        icon: <Truck className="size-5" />,
        formula: (
            <div className="space-y-1">
                <div>
                    Base {formatMoney(shipping.baseRate)} + fuel{" "}
                    {formatMoney(shipping.fuelSurcharge)}
                </div>
                {shipping.weightSurcharge ? (
                    <div>+ weight surcharge {formatMoney(shipping.weightSurcharge)}</div>
                ) : null}
                {shipping.specialHandlingSurcharge ? (
                    <div>
                        + special handling {formatMoney(shipping.specialHandlingSurcharge)}
                    </div>
                ) : null}
            </div>
        ),
        rateSource: (
            <div>
                {formatTransportMode(shipping.transportMode)} network over{" "}
                {formatNumber(shipping.distanceKm)} km
            </div>
        ),
        reference: (
            <div>
                Internal freight rate tables;{" "}
                {formatNumber(shipping.estimatedTransitDays)} day transit estimate
            </div>
        ),
        dataPoints: [
            {
                label: "Weight",
                value:
                    freightWeight && freightWeight > 0
                        ? `${formatNumber(freightWeight)} kg`
                        : "—",
            },
            {
                label: "Volume",
                value:
                    freightVolume && freightVolume > 0
                        ? `${formatNumber(freightVolume)} m³`
                        : "—",
            },
        ],
    });

    // Insurance
    if (insuranceNum > 0) {
        const premiumRatePercent = toNumber(insuranceDetails?.insuranceRate);
        const premiumRateDecimal =
            premiumRatePercent > 0 ? premiumRatePercent / 100 : undefined;
        const insuranceCost = toNumber(insuranceDetails?.insuranceCost) | 0;
        const bufferAmount = toNumber(insuranceDetails?.insuredValue) | 0;
        const bufferPercent =
            insuranceCost && insuranceCost !== 0
                ? bufferAmount! / toNumber(insuranceDetails?.customsValue!)
                : undefined;
        const riskLabel = formatTitleCase(insuranceDetails?.riskClass);

        items.push({
            id: "insurance",
            title: "Freight Insurance",
            amountLabel: formatMoney(insuranceNum),
            icon: <Shield className="size-5" />,
            formula: (
                <div className="space-y-1">
                    <div>
                        {formatPercent(premiumRateDecimal ?? null, 2, 4) || "Premium rate"}{" "}
                        × {formatMoney(goodsValue)}
                        {insuranceCost != null ? ` = ${formatMoney(insuranceCost)}` : ""}
                    </div>
                    {bufferAmount != null && Math.abs(bufferAmount) > 0.01 ? (
                        <div>+ Buffer {formatMoney(bufferAmount)}</div>
                    ) : null}
                </div>
            ),
            rateSource: (
                <div className="space-y-1">
                    <div>Insurance provider premium response</div>
                    {riskLabel ? (
                        <div className="text-xs uppercase tracking-wide text-muted-foreground">
                            Risk Level: {riskLabel}
                        </div>
                    ) : null}
                </div>
            ),
            reference: <div>Coverage based on HTS {tariff.htsCode} risk profile</div>,
            dataPoints: [
                { label: "Customs Value", value: formatMoney(goodsValue) },
                {
                    label: "Premium Rate",
                    value: formatPercent(premiumRateDecimal ?? null, 2, 4) || "—",
                },
                {
                    label: "Calculated Premium",
                    value: insuranceCost != null ? formatMoney(insuranceCost) : "—",
                },
                {
                    label: "Buffer",
                    value:
                        bufferAmount != null
                            ? `${formatMoney(bufferAmount)}${bufferPercent != null
                                ? ` (${formatPercent(bufferPercent, 2, 2)})`
                                : ""
                            }`
                            : "—",
                },
            ],
        });
    }

    return {
        breakdownItems: items,
        grandTotal,
        isDutyFree,
        goodsValue,
        freightCost,
        insuranceCost: insuranceNum,
        customsFees,
        totalDuty,
        adValPortion,
        specificPortion,
        mpfPortion,
        hmfPortion,
        otherDutiesTotal,
    };
};

const extractErrorMessage = (error: unknown): string => {
    if (typeof error === "string") return error;
    if (
        error &&
        typeof error === "object" &&
        "message" in error &&
        typeof (error as { message?: unknown }).message === "string"
    ) {
        return (error as { message: string }).message;
    }
    return "Unexpected error occurred while calculating scenarios.";
};

const getScenarioRouteLabel = (
    exportCountry: string,
    importCountry?: string
) => {
    const destination = importCountry || "destination";
    const originLabel =
        exportCountry && exportCountry.trim().length > 0
            ? exportCountry
            : "Select origin";
    return `${originLabel} → ${destination}`;
};

export default function IntegratedCalculatorPage() {
    const { isLoaded } = useUser();
    const { resolvedTheme } = useTheme();
    const [isClient, setIsClient] = useState(false);
    const [currentStep, setCurrentStep] = useState(1);
    const [dynamicFormData, setDynamicFormData] =
        useState<DynamicFormData | null>(null);
    const [sharedShippingData, setSharedShippingData] =
        useState<SharedShippingData | null>(null);
    const [scenarios, setScenarios] = useState<ScenarioState[]>([]);
    const [scenarioExpandedMap, setScenarioExpandedMap] = useState<
        Record<string, string[]>
    >({});
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);
    const [fieldErrors, setFieldErrors] = useState<Record<string, string> | null>(
        null
    );
    const [isSaved, setIsSaved] = useState(false);
    const [saveMessage, setSaveMessage] = useState("");
    const [showSaveDialog, setShowSaveDialog] = useState(false);
    const [isDiscovering, setIsDiscovering] = useState(false);
    const [discoveryMeta, setDiscoveryMeta] = useState<{
        completed: number;
        total: number;
        truncated: boolean;
    } | null>(null);
    const [discoveryStages, setDiscoveryStages] = useState<
        Array<{ step: number; total: number; message: string }>
    >([]);
    const [discoveryStageMessage, setDiscoveryStageMessage] = useState<
        string | null
    >(null);
    const placeholderScenarioIdsRef = useRef<string[]>([]);
    const authorizedApi = useAuthorizedApi();
    const saveCalculationMutation = useSaveCalculationMutation();

    useEffect(() => {
        setIsClient(true);
    }, []);

    // Compute isDark for props (not for className to avoid hydration issues)
    const isDark = resolvedTheme === "dark";

    useEffect(() => {
        if (typeof window === "undefined") return;

        try {
            const stored = window.sessionStorage.getItem(COST_BREAKDOWN_SESSION_KEY);
            if (stored) {
                const parsed = JSON.parse(stored);
                if (parsed && typeof parsed === "object") {
                    setDynamicFormData(parsed.dynamicFormData ?? null);
                    setScenarioExpandedMap(parsed);
                }
            }
        } catch {
            // Ignore storage errors
        }
    }, []);

    useEffect(() => {
        if (typeof window === "undefined") return;
        try {
            sessionStorage.setItem(
                COST_BREAKDOWN_SESSION_KEY,
                JSON.stringify(scenarioExpandedMap)
            );
        } catch {
            // Ignore storage errors
        }
    }, [scenarioExpandedMap]);

    const scenarioPresentations: ScenarioPresentation[] = useMemo(() => {
        return scenarios.map((scenario) => {
            const metrics = scenario.result
                ? buildScenarioMetrics(scenario.result, sharedShippingData)
                : undefined;
            return {
                scenario,
                tradeRouteLabel: getScenarioRouteLabel(
                    scenario.exportCountry,
                    dynamicFormData?.importCountry
                ),
                metrics,
            };
        });
    }, [scenarios, sharedShippingData, dynamicFormData]);

    const bestScenarioId = useMemo(() => {
        let bestId: string | null = null;
        let bestTotal = Number.POSITIVE_INFINITY;
        for (const entry of scenarioPresentations) {
            if (!entry.metrics) continue;
            if (entry.metrics.grandTotal < bestTotal) {
                bestTotal = entry.metrics.grandTotal;
                bestId = entry.scenario.scenarioId;
            }
        }
        return bestId;
    }, [scenarioPresentations]);

    const hasReadyScenario = scenarioPresentations.some(
        (entry) => entry.scenario.status === "ready" && entry.metrics
    );

    const aggregatedLoading =
        loading || scenarios.some((scenario) => scenario.status === "loading");

    const plannerDefaults = useMemo(
        () =>
            scenarios.map(({ scenarioId, name, exportCountry, shippingMethod }) => ({
                scenarioId,
                name,
                exportCountry,
                shippingMethod,
            })),
        [scenarios]
    );

    const steps = [
        {
            number: 1,
            title: "Product Classification",
            completed: dynamicFormData !== null,
            description: "HTS code, countries, values, quantities",
            icon: Calculator,
        },
        {
            number: 2,
            title: "Scenario Planning",
            completed: scenarios.length > 0 && currentStep > 2,
            description: "Fix shipment inputs & add variations",
            icon: Truck,
        },
        {
            number: 3,
            title: "Compare Results",
            completed: hasReadyScenario,
            description: "Duty, fees & logistics side-by-side",
            icon: CheckCircle,
        },
    ] satisfies ProgressStep[];

    const displayError =
        error ||
        (scenarios.length > 0 &&
            scenarios.every((scenario) => scenario.status === "error")
            ? "All scenarios failed to calculate. Adjust the inputs and try again."
            : null);

    const handleDynamicFormSubmit = (data: DynamicFormData) => {
        setDynamicFormData(data);
        setCurrentStep(2);
        setIsSaved(false);
        setSaveMessage("");
        setError(null);
        setFieldErrors(null);

        const { shippingInfo } = mapDynamicFormToSchemas(data);
        const initialShared = extractSharedShippingData(shippingInfo);
        setSharedShippingData(initialShared);

        const scenarioId = createScenarioId();
        const initialScenario: ScenarioState = {
            scenarioId,
            name: "Scenario 1",
            exportCountry: data.exportCountry ?? "",
            shippingMethod: shippingInfo.shippingMethod,
            status: "idle",
            autoMeta: { source: "manual" },
        };
        setScenarios([initialScenario]);
        setScenarioExpandedMap({ [scenarioId]: [] });

        window.scrollTo({ top: 0, behavior: 'smooth' });
    };

    const handleBackToDynamicForm = () => {
        setCurrentStep(1);
        window.scrollTo({ top: 0, behavior: 'smooth' });
    };

    const handleScenarioExpandedChange = (scenarioId: string, ids: string[]) => {
        setScenarioExpandedMap((prev) => ({
            ...prev,
            [scenarioId]: ids,
        }));
    };

    const handleDiscoverCheapestRoute = async (
        submission: ScenarioPlannerSubmission
    ) => {
        if (!dynamicFormData) {
            setError("Please complete product information first.");
            return;
        }

        const importIso3 = dynamicFormData.importCountry?.trim();
        const htsCode = dynamicFormData.htsCode?.trim();
        if (!importIso3 || !htsCode) {
            setError("Import country and HTS code are required for discovery.");
            return;
        }

        setSharedShippingData(submission.shared);
        setFieldErrors(null);
        setError(null);
        setIsSaved(false);
        setSaveMessage("");
        setDiscoveryMeta(null);
        setDiscoveryStages([]);
        setDiscoveryStageMessage(null);
        setCurrentStep(3);
        setLoading(true);
        setIsDiscovering(true);
        window.scrollTo({ top: 0, behavior: 'smooth' });
        setScenarios([]);
        setScenarioExpandedMap({});

        const customsValue = Math.max(toNumber(dynamicFormData.customsValue), 0);

        // Extract Q1 and Q2 separately - don't fallback from Q1 to Q2
        const quantity1 = toNumber((dynamicFormData as any).quantity ?? 1);
        const quantity2 = toNumber((dynamicFormData as any).quantity2 ?? 0);

        // Use quantity1 with default value of 1
        const quantity = Math.max(quantity1, 1);
        const quantity2Raw = quantity2 > 0 ? quantity2 : 0;
        const weight = Math.max(toNumber(submission.shared.weightKg), 0.01);
        const volume = Math.max(
            toNumber(submission.shared.volumeCubicMeters),
            0.001
        );
        const shippingModes = Array.from(
            new Set(
                submission.scenarios
                    .map((scenario) => scenario.shippingMethod?.toLowerCase())
                    .filter(
                        (mode): mode is ShippingInfoForm["shippingMethod"] =>
                            mode === "sea" || mode === "air" || mode === "land"
                    )
            )
        );

        const shippingModesForDiscovery =
            shippingModes.length > 1 ? shippingModes : undefined;

        const payload: CheapestRouteDiscoveryRequest = {
            importIso3,
            htsCode,
            customsValue: customsValue > 0 ? customsValue : 1,
            quantity,
            quantity2: quantity2Raw > 0 ? quantity2Raw : undefined,
            weightKg: weight,
            volumeCubicMeters: volume,
            isHazardous: submission.shared.isHazardous === "yes",
            isRefrigerated: submission.shared.isRefrigerated === "yes",
            isFragile: submission.shared.isFragile === "yes",
            shippingModes: shippingModesForDiscovery,
            maxEvaluations: shippingModesForDiscovery
                ? Math.max(5, shippingModesForDiscovery.length * 2)
                : undefined,
        };

        const normalizeShippingResponse = (
            freight: ShippingInfoResponse & Record<string, unknown>
        ): ShippingInfoResponse => {
            const rawMode = (freight.transportMode as string)?.toLowerCase() || "sea";
            const normalizedMode: ShippingInfoForm["shippingMethod"] =
                rawMode === "air" || rawMode === "land" || rawMode === "sea"
                    ? rawMode
                    : "sea";
            const normalized = {
                transportMode: normalizedMode,
                freightCost: toNumber(freight.freightCost),
                currency: (freight.currency as string) ?? "USD",
                estimatedTransitDays: Number(freight.estimatedTransitDays ?? 0),
                distanceKm: Number(
                    freight.distanceKm ??
                    (freight as Record<string, number>).distanceKm ??
                    0
                ),
                co2EmissionsKg: toNumber(freight.co2EmissionsKg ?? 0),
                exportIso3:
                    (freight as Record<string, string>).exportIso3 ??
                    (freight as Record<string, string>).exportCountry ??
                    "",
                importIso3:
                    (freight as Record<string, string>).importIso3 ??
                    (freight as Record<string, string>).importCountry ??
                    "",
                baseRate: toNumber(freight.baseRate),
                weightSurcharge: toNumber(freight.weightSurcharge),
                specialHandlingSurcharge: toNumber(freight.specialHandlingSurcharge),
                fuelSurcharge: toNumber(freight.fuelSurcharge),
            };
            return normalized;
        };

        const buildScenarioState = (
            scenario: DiscoveryScenarioResult,
            index: number,
            overrideId?: string,
            overrideName?: string
        ): ScenarioState => {
            const scenarioId = overrideId ?? createScenarioId();
            const rawMode = (scenario.transportMode ?? "sea").toLowerCase();
            const transportMode: ShippingInfoForm["shippingMethod"] =
                rawMode === "air" || rawMode === "land" || rawMode === "sea"
                    ? rawMode
                    : "sea";
            const shipping = normalizeShippingResponse(
                (scenario.freight ?? {}) as ShippingInfoResponse &
                Record<string, unknown>
            );
            const insuranceCost =
                scenario.insuranceCost != null
                    ? toNumber(scenario.insuranceCost)
                    : toNumber(scenario.insurance?.insuranceCost ?? 0);
            const resolvedName =
                overrideName && overrideName.trim().length > 0
                    ? overrideName
                    : `Auto ${index + 1}: ${scenario.exportIso3
                    } • ${transportMode.toUpperCase()}`;
            return {
                scenarioId,
                name: resolvedName,
                exportCountry: scenario.exportIso3,
                shippingMethod: transportMode,
                status: "ready",
                autoMeta: {
                    heuristicScore: scenario.heuristicScore,
                    distanceKm: scenario.distanceKm,
                    source: "auto",
                    isBest: scenario.bestOption,
                },
                result: {
                    tariff: scenario.tariff,
                    customs: scenario.customs,
                    shipping,
                    insuranceDetails: scenario.insurance ?? null,
                    insuranceCost,
                },
            };
        };

        const finalizeDiscoveryResponse = (
            discoveryResponse: CheapestRouteDiscoveryResponse
        ) => {
            const mappedScenarios = discoveryResponse.scenarios.map(
                (scenario, index) => buildScenarioState(scenario, index)
            );

            if (mappedScenarios.length === 0) {
                setError("Discovery did not return any viable scenarios.");
                setScenarios([]);
                setScenarioExpandedMap({});
            } else {
                setError(null);
                setScenarios(mappedScenarios);
                setScenarioExpandedMap(
                    mappedScenarios.reduce<Record<string, string[]>>((acc, scenario) => {
                        acc[scenario.scenarioId] = [];
                        return acc;
                    }, {})
                );
            }

            setDiscoveryMeta({
                completed: discoveryResponse.evaluatedScenarios,
                total: discoveryResponse.evaluatedScenarios,
                truncated: discoveryResponse.truncated,
            });
            setDiscoveryStageMessage("Evaluations complete.");
            placeholderScenarioIdsRef.current = [];
        };

        let completionHandled = false;
        placeholderScenarioIdsRef.current = [];

        try {
            const discoveryResponse = await authorizedApi.discoverCheapestRouteStream(
                payload,
                {
                    onPreparing: (event) => {
                        placeholderScenarioIdsRef.current = [];
                        setDiscoveryMeta({ completed: 0, total: 0, truncated: false });
                        setDiscoveryStages([]);
                        setDiscoveryStageMessage(event.message ?? "Preparing discovery...");
                    },
                    onStage: (event) => {
                        if (event.message) {
                            setDiscoveryStageMessage(event.message);
                        }
                        setDiscoveryStages((prev) => {
                            const step = event.completed ?? prev.length + 1;
                            const total = event.total ?? Math.max(step, prev.length + 1);
                            const filtered = prev.filter(
                                (entry) => !(entry.step === step && entry.total === total)
                            );
                            return [
                                ...filtered,
                                {
                                    step,
                                    total,
                                    message: event.message ?? "",
                                },
                            ];
                        });
                    },
                    onStarted: (event) => {
                        const placeholderIds = Array.from({ length: event.total }, () =>
                            createScenarioId()
                        );
                        placeholderScenarioIdsRef.current = placeholderIds;
                        setScenarios(
                            placeholderIds.map((id, index) => ({
                                scenarioId: id,
                                name: `Evaluating candidate ${index + 1}`,
                                exportCountry: "",
                                shippingMethod: "sea",
                                status: "loading",
                                autoMeta: { source: "auto", isBest: false },
                            }))
                        );
                        setScenarioExpandedMap(
                            placeholderIds.reduce<Record<string, string[]>>((acc, id) => {
                                acc[id] = [];
                                return acc;
                            }, {})
                        );
                        setDiscoveryMeta({
                            completed: 0,
                            total: event.total,
                            truncated:
                                event.totalCandidates != null
                                    ? event.totalCandidates > event.total
                                    : false,
                        });
                        setDiscoveryStageMessage(
                            `Evaluating top ${event.total} shortlisted candidates...`
                        );
                    },
                    onScenarioEvaluated: (event) => {
                        setError(null);
                        setScenarios((prev) => {
                            const next = [...prev];
                            const placeholderIds = placeholderScenarioIdsRef.current;
                            const suggestedIndex = Math.max(0, event.completed - 1);
                            const targetIndex =
                                suggestedIndex < next.length
                                    ? suggestedIndex
                                    : next.findIndex((scenario) => scenario.status === "loading");
                            const resolvedIndex =
                                targetIndex >= 0 ? targetIndex : next.length - 1;
                            const existing = next[resolvedIndex];
                            const overrideId =
                                existing?.scenarioId ?? placeholderIds[resolvedIndex];
                            const scenarioState = buildScenarioState(
                                event.scenario,
                                resolvedIndex,
                                overrideId,
                                existing?.name
                            );
                            scenarioState.autoMeta = {
                                ...(scenarioState.autoMeta ?? {}),
                                source: "auto",
                                isBest: false,
                            };
                            next[resolvedIndex] = scenarioState;
                            return next;
                        });
                        setDiscoveryMeta((prev) => ({
                            completed: event.completed,
                            total:
                                prev?.total ??
                                event.total ??
                                Math.max(event.completed, prev?.completed ?? 0),
                            truncated: prev?.truncated ?? false,
                        }));
                        setDiscoveryStageMessage(
                            `Evaluated candidate ${event.completed} of ${event.total}`
                        );
                    },
                    onScenarioFailed: (event) => {
                        setScenarios((prev) => {
                            const next = [...prev];
                            const placeholderIds = placeholderScenarioIdsRef.current;
                            const normalizedMode = (
                                event.transportMode ?? "sea"
                            ).toLowerCase();
                            const shippingMethod: ShippingInfoForm["shippingMethod"] =
                                normalizedMode === "air" || normalizedMode === "land"
                                    ? (normalizedMode as ShippingInfoForm["shippingMethod"])
                                    : "sea";
                            const suggestedIndex = Math.max(0, event.completed - 1);
                            const targetIndex =
                                suggestedIndex < next.length
                                    ? suggestedIndex
                                    : next.findIndex((scenario) => scenario.status === "loading");
                            const resolvedIndex =
                                targetIndex >= 0 ? targetIndex : next.length - 1;
                            const existing = next[resolvedIndex];
                            const scenarioId =
                                existing?.scenarioId ??
                                placeholderIds[resolvedIndex] ??
                                createScenarioId();
                            const scenarioNamePrefix =
                                existing?.name?.split(":")[0] ?? `Auto ${resolvedIndex + 1}`;
                            const scenarioExport = event.exportIso3?.toUpperCase() ?? "?";
                            const scenarioState: ScenarioState = {
                                scenarioId,
                                name: `${scenarioNamePrefix}: ${scenarioExport} • ${shippingMethod.toUpperCase()}`,
                                exportCountry: event.exportIso3 ?? "",
                                shippingMethod,
                                status: "error",
                                error:
                                    event.message && event.message.length > 0
                                        ? event.message
                                        : "Scenario evaluation failed.",
                                autoMeta: {
                                    source: "auto",
                                    isBest: false,
                                },
                            };
                            next[resolvedIndex] = scenarioState;
                            return next;
                        });
                        setDiscoveryMeta((prev) => ({
                            completed: event.completed,
                            total:
                                prev?.total ??
                                event.total ??
                                Math.max(event.completed, prev?.completed ?? 0),
                            truncated: prev?.truncated ?? false,
                        }));
                        setDiscoveryStageMessage(
                            `Candidate ${event.completed} of ${event.total} failed${event.exportIso3 ? ` (${event.exportIso3.toUpperCase()})` : ""
                            }`
                        );
                    },
                    onCompleted: (event) => {
                        completionHandled = true;
                        finalizeDiscoveryResponse(event.finalResponse);
                    },
                    onErrorEvent: (event) => {
                        if (event.message) {
                            setError(event.message);
                        }
                    },
                }
            );

            if (!completionHandled) {
                finalizeDiscoveryResponse(discoveryResponse);
            }
        } catch (err) {
            const message = extractErrorMessage(err);
            setError(message);
            if (submission.scenarios.length > 0) {
                setScenarios(
                    submission.scenarios.map((scenario) => ({
                        ...scenario,
                        status: "error" as const,
                        error: message,
                        autoMeta: { source: "manual" },
                    }))
                );
            }
            setDiscoveryMeta(null);
            setDiscoveryStages([]);
            setDiscoveryStageMessage(null);
            placeholderScenarioIdsRef.current = [];
        } finally {
            setLoading(false);
            setIsDiscovering(false);
        }
    };

    const handleScenarioPlanningSubmit = async ({
        shared,
        scenarios: scenarioInputs,
    }: ScenarioPlannerSubmission) => {
        if (!dynamicFormData) {
            setError("Please complete product information first.");
            return;
        }

        if (!scenarioInputs.length) {
            setError("Add at least one scenario to compare.");
            return;
        }

        setSharedShippingData(shared);
        setFieldErrors(null);
        setError(null);
        setIsSaved(false);
        setSaveMessage("");
        setIsDiscovering(false);
        setDiscoveryMeta(null);
        setDiscoveryStages([]);
        setDiscoveryStageMessage(null);
        setCurrentStep(3);
        setLoading(true);
        window.scrollTo({ top: 0, behavior: 'smooth' });

        const normalizedScenarios: ScenarioState[] = scenarioInputs.map(
            (input, index) => ({
                scenarioId: input.scenarioId,
                name: input.name || `Scenario ${index + 1}`,
                exportCountry: input.exportCountry,
                shippingMethod: input.shippingMethod,
                status: "loading",
                autoMeta: { source: "manual" },
            })
        );

        setScenarios(normalizedScenarios);
        setScenarioExpandedMap((prev) => {
            const next: Record<string, string[]> = {};
            for (const input of scenarioInputs) {
                next[input.scenarioId] = prev[input.scenarioId] ?? [];
            }
            return next;
        });

        try {
            const { productInfo: baseProductInfo } =
                mapDynamicFormToSchemas(dynamicFormData);

            const scenarioPromises = scenarioInputs.map(async (input) => {
                try {
                    const productInfo = {
                        ...baseProductInfo,
                        originCountry: input.exportCountry,
                    };

                    const shippingInfo: ShippingInfoForm = {
                        shippingMethod: input.shippingMethod,
                        volumeCubicMeters: shared.volumeCubicMeters,
                        weightKg: shared.weightKg,
                        isHazardous: shared.isHazardous,
                        isRefrigerated: shared.isRefrigerated,
                        isFragile: shared.isFragile,
                    };

                    const riskPayload = mapFormsToRiskAssessRequest(
                        productInfo,
                        shippingInfo
                    );

                    // First get risk assessment
                    const riskResp = await authorizedApi.assessRisk(riskPayload);

                    const tariffPayload = mapFormsToCalculateTariffRequest(
                        productInfo,
                        shippingInfo
                    );
                    const customsPayload = mapFormsToCalculateCustomsRequest(
                        productInfo,
                        shippingInfo
                    );
                    const shippingPayload = mapFormsToShippingInfoRequest(
                        productInfo,
                        shippingInfo,
                        riskResp?.riskClass
                    );
                    const insurancePayload = mapFormsToInsuranceInfoRequest(
                        productInfo,
                        shippingInfo,
                        riskResp?.riskClass
                    );

                    const [tariffResp, customsResp, shippingResp] = await Promise.all([
                        authorizedApi.calculateTariff(tariffPayload),
                        authorizedApi.getCustoms(customsPayload),
                        authorizedApi.getShippingInfo(shippingPayload),
                    ]);

                    let insuranceDetails: InsuranceInfoResponse | null = null;
                    let insuranceCost: number | null = null;

                    try {
                        const insuranceResp = await authorizedApi.getInsuranceInfo(
                            insurancePayload
                        );
                        if (insuranceResp) {
                            const inferred = toNumber(insuranceResp.insuranceCost);
                            if (inferred > 0) {
                                insuranceCost = inferred;
                                insuranceDetails = insuranceResp;
                            }
                        }
                    } catch {
                        // Optional insurance call should not block the scenario
                    }

                    return {
                        scenarioId: input.scenarioId,
                        result: {
                            tariff: tariffResp,
                            customs: customsResp,
                            shipping: shippingResp,
                            insuranceDetails,
                            insuranceCost,
                            riskAssessment: riskResp,
                        },
                    };
                } catch (err) {
                    throw { scenarioId: input.scenarioId, error: err };
                }
            });

            const settledResults = await Promise.allSettled(scenarioPromises);

            const updatedScenarios = normalizedScenarios.map((scenario, index) => {
                const settled = settledResults[index];
                if (settled.status === "fulfilled") {
                    return {
                        ...scenario,
                        status: "ready" as const,
                        result: settled.value.result,
                        error: undefined,
                    };
                }

                const failure = settled.reason as {
                    scenarioId: string;
                    error: unknown;
                };
                return {
                    ...scenario,
                    status: "error" as const,
                    error: extractErrorMessage(failure?.error ?? failure),
                    result: undefined,
                };
            });

            setScenarios(updatedScenarios);

            const successCount = updatedScenarios.filter(
                (scenario) => scenario.status === "ready"
            ).length;

            if (successCount === 0) {
                setError(
                    "All scenarios failed to calculate. Adjust the inputs and try again."
                );
            } else {
                setError(null);
            }
        } catch (err) {
            setError(extractErrorMessage(err));
        } finally {
            setLoading(false);
        }
    };

    const handleSaveCalculation = () => {
        if (!dynamicFormData) return;

        const readyScenarios = scenarioPresentations.filter(
            (entry) => entry.scenario.status === "ready" && entry.metrics
        );

        if (!readyScenarios.length) return;

        // Open the dialog to get calculation name and notes
        setShowSaveDialog(true);
    };

    const handleSaveWithDetails = async (data: {
        calculationName: string;
        notes: string;
    }) => {
        if (!dynamicFormData) return;

        const readyScenarios = scenarioPresentations.filter(
            (entry) => entry.scenario.status === "ready" && entry.metrics
        );

        if (!readyScenarios.length) return;

        const bestScenario =
            readyScenarios.find(
                (entry) => entry.scenario.scenarioId === bestScenarioId
            ) ?? readyScenarios[0];

        const bestMetrics = bestScenario.metrics!;

        // Build the request payload matching SaveCalculationRequest interface
        const saveRequest = {
            calculationName: data.calculationName,
            notes: data.notes || null,
            productName: dynamicFormData.productName || null,
            htsCode: dynamicFormData.htsCode,
            importCountryIso3: "USA", // Default to USA for now, can be made configurable
            inputParams: {
                quantity: Math.max(toNumber(dynamicFormData.quantity), 1),
                goodsValue: toNumber(bestMetrics.goodsValue),
                weightKg: toNumber(sharedShippingData?.weightKg),
                volumeCubicMeters: toNumber(sharedShippingData?.volumeCubicMeters),
                isHazardous: sharedShippingData?.isHazardous === "yes",
                isRefrigerated: sharedShippingData?.isRefrigerated === "yes",
                isFragile: sharedShippingData?.isFragile === "yes",
            },
            scenarios: readyScenarios.map((entry) => ({
                externalId: entry.scenario.scenarioId,
                scenarioName: entry.scenario.name,
                exportCountryIso3: entry.scenario.exportCountry,
                shippingMethod: entry.scenario.shippingMethod,
                grandTotal: entry.metrics!.grandTotal,
                breakdown: {
                    goodsValue: entry.metrics!.goodsValue,
                    adValorem: entry.metrics!.adValPortion,
                    specificDuty: entry.metrics!.specificPortion,
                    otherDuties: entry.metrics!.otherDutiesTotal,
                    mpf: entry.metrics!.mpfPortion,
                    hmf: entry.metrics!.hmfPortion,
                    freightCost: entry.metrics!.freightCost,
                    insuranceCost: entry.metrics!.insuranceCost || 0,
                },
            })),
            bestScenarioExternalId: bestScenario.scenario.scenarioId,
        };

        // Call the backend API
        await saveCalculationMutation.mutateAsync(saveRequest);

        // Show success message
        setIsSaved(true);
        setSaveMessage("Calculation saved successfully!");
        setTimeout(() => setSaveMessage(""), 3000);
    };

    const handleRestart = () => {
        setCurrentStep(1);
        setDynamicFormData(null);
        setSharedShippingData(null);
        setScenarios([]);
        setScenarioExpandedMap({});
        setError(null);
        setFieldErrors(null);
        setIsSaved(false);
        setSaveMessage("");
        setShowSaveDialog(false);
        setIsDiscovering(false);
        setDiscoveryMeta(null);
        setDiscoveryStages([]);
        setDiscoveryStageMessage(null);
        window.scrollTo({ top: 0, behavior: 'smooth' });
    };

    if (!isLoaded) {
        return (
            <div className="flex items-center justify-center min-h-screen bg-white dark:bg-gray-900">
                <div className="text-gray-900 dark:text-white">
                    Loading...
                </div>
            </div>
        );
    }

    return (
        <div className="min-h-screen transition-colors duration-300 bg-gray-50 dark:bg-gray-900 relative">
            {/* Subtle Background Pattern */}
            <div
                className="absolute inset-0 opacity-[0.02] dark:opacity-[0.02]"
                style={{
                    backgroundImage: "radial-gradient(circle, #000000 0.5px, transparent 0.5px)",
                    backgroundSize: "30px 30px",
                }}
            />
            <div
                className="absolute inset-0 opacity-[0.02] dark:opacity-[0.02] hidden dark:block"
                style={{
                    backgroundImage: "radial-gradient(circle, #ffffff 0.5px, transparent 0.5px)",
                    backgroundSize: "30px 30px",
                }}
            />

            <div className="container px-4 py-8 mx-auto max-w-6xl relative z-10">
                <PageHeader
                    isDark={isDark}
                    title="Tariff Calculator"
                    subtitle="Calculate import duties and fees for your international shipments with precision."
                />

                <ProgressSteps
                    isDark={isDark}
                    currentStep={currentStep}
                    steps={steps}
                />

                <div>
                    {currentStep === 1 && (
                        <DynamicTariffForm
                            onSubmit={handleDynamicFormSubmit}
                            initialData={dynamicFormData || {}}
                        />
                    )}

                    {currentStep === 2 && (
                        <ScenarioPlanner
                            isDark={isDark}
                            defaultSharedData={sharedShippingData}
                            defaultScenarios={plannerDefaults}
                            defaultExportCountry={dynamicFormData?.exportCountry}
                            submitting={aggregatedLoading}
                            onSubmit={handleScenarioPlanningSubmit}
                            formId={SCENARIO_PLANNER_FORM_ID}
                            onDiscover={handleDiscoverCheapestRoute}
                            discovering={isDiscovering}
                        />
                    )}
                </div>

                <StatusPanel
                    isDark={isDark}
                    loading={aggregatedLoading}
                    error={displayError}
                    fieldErrors={fieldErrors}
                    progressMessage={discoveryStageMessage ?? undefined}
                />

                {dynamicFormData && currentStep >= 2 && (
                    <ProductSummaryCard
                        isDark={isDark}
                        data={dynamicFormData}
                        formatMoney={formatMoney}
                        actions={
                            currentStep === 2 ? (
                                <>
                                    <button
                                        type="button"
                                        onClick={handleBackToDynamicForm}
                                        className="px-6 py-3 text-sm font-medium rounded-lg border transition-all duration-300 min-w-[140px] hover:border-cyan-500 hover:text-cyan-500 bg-transparent text-gray-600 dark:text-gray-300 border-gray-300 dark:border-gray-600"
                                    >
                                        Back to Product Info
                                    </button>
                                    <button
                                        type="submit"
                                        form={SCENARIO_PLANNER_FORM_ID}
                                        disabled={aggregatedLoading}
                                        className={`px-6 py-3 text-sm font-medium rounded-lg border-none transition-all min-w-[160px] text-white ${aggregatedLoading
                                            ? "bg-gray-500 cursor-not-allowed"
                                            : "bg-cyan-500 hover:bg-cyan-600 cursor-pointer"
                                            }`}
                                    >
                                        {isDiscovering
                                            ? "Discovering..."
                                            : aggregatedLoading
                                                ? "Calculating..."
                                                : "Calculate"}
                                    </button>
                                </>
                            ) : null
                        }
                    />
                )}

                {currentStep === 3 && scenarios.length > 0 && (
                    <ScenarioComparisonPanel
                        isDark={isDark}
                        presentations={scenarioPresentations}
                        sharedShippingData={sharedShippingData}
                        expandedMap={scenarioExpandedMap}
                        onExpandedChange={handleScenarioExpandedChange}
                        onRestart={handleRestart}
                        onSave={handleSaveCalculation}
                        isSaved={isSaved}
                        saveMessage={saveMessage}
                        bestScenarioId={bestScenarioId}
                        discovering={isDiscovering}
                        discoverySummary={discoveryMeta}
                        stageSteps={discoveryStages}
                        importIso3={dynamicFormData?.importCountry}
                    />
                )}

                {/* Save Calculation Dialog */}
                <SaveCalculationDialog
                    open={showSaveDialog}
                    onOpenChange={setShowSaveDialog}
                    onSave={handleSaveWithDetails}
                    isDark={isDark}
                />
            </div>
        </div>
    );
}

