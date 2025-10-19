"use client";

import { useUser } from "@clerk/nextjs";
import { useTheme } from "next-themes";
import { useEffect, useMemo, useState } from "react";
import { DynamicTariffForm } from "@/features/tariff-calculator/components/dynamic-tariff-form";
import { ShippingInfoFormComponent } from "@/features/tariff-calculator/components/shipping-info-form";
import { ShippingInfoForm } from "@/features/tariff-calculator/schema/calculator-schema";
import {
	CheckCircle,
	Calculator,
	Truck,
	FileText,
	Landmark,
	Ship,
	Shield,
	Scale,
} from "lucide-react";
import {
	CalculateCustomsResponse,
	ShippingInfoResponse,
	type CalculateTariffResponse,
	type InsuranceInfoResponse,
} from "@/lib/api-client";
import {
	mapFormsToCalculateCustomsRequest,
	mapFormsToCalculateTariffRequest,
	mapFormsToInsuranceInfoRequest,
	mapFormsToShippingInfoRequest,
} from "@/features/tariff-calculator/utils/mappers";
import {
	mapDynamicFormToSchemas,
	type DynamicTariffForm as DynamicFormData,
} from "@/features/tariff-calculator/utils/dynamic-form-mapper";
import { useAuthorizedApi } from "@/lib/use-authorized-api";
import type { CostBreakdownItem } from "@/features/tariff-calculator/components/cost-breakdown";
import { PageHeader } from "./_components/page-header";
import {
	ProgressSteps,
	type ProgressStep,
} from "./_components/progress-steps";
import { StatusPanel } from "./_components/status-panel";
import { ProductSummaryCard } from "./_components/product-summary-card";
import { ResultPanel } from "./_components/result-panel";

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

const COST_BREAKDOWN_SESSION_KEY = "tariffCalculator.costBreakdownOpen";

const formatPercent = (
	value: number | null | undefined,
	minimumFractionDigits = 2,
	maximumFractionDigits = 2,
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
	options?: Intl.NumberFormatOptions,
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

const MPF_MINIMUM = 32.71;
const MPF_MAXIMUM = 634.62;
const MPF_RATE = 0.003464;
const HMF_RATE = 0.00125;

const formatTitleCase = (value?: string | null) => {
	if (!value) return undefined;
	return value
		.replace(/_/g, " ")
		.toLowerCase()
		.replace(/\b\w/g, (char) => char.toUpperCase());
};

export default function IntegratedCalculatorPage() {
	const { isLoaded } = useUser();
	const { resolvedTheme } = useTheme();
	const [mounted, setMounted] = useState(false);
	const [currentStep, setCurrentStep] = useState(1);
	const [dynamicFormData, setDynamicFormData] =
		useState<DynamicFormData | null>(null);
	const [shippingData, setShippingData] = useState<ShippingInfoForm | null>(
		null,
	);
	const [loading, setLoading] = useState(false);
	const [error, setError] = useState<string | null>(null);
	const [fieldErrors, setFieldErrors] = useState<Record<string, string> | null>(
		null,
	);
	const [tariffResult, setTariffResult] =
		useState<CalculateTariffResponse | null>(null);
	const [customsResult, setCustomsResult] =
		useState<CalculateCustomsResponse | null>(null);
	const [shippingResult, setShippingResult] =
		useState<ShippingInfoResponse | null>(null);
	const [insuranceCost, setInsuranceCost] = useState<number | null>(null);
	const [insuranceDetails, setInsuranceDetails] =
		useState<InsuranceInfoResponse | null>(null);
	const [expandedCostIds, setExpandedCostIds] = useState<string[]>([]);
	const [isSaved, setIsSaved] = useState(false);
	const [saveMessage, setSaveMessage] = useState("");
	const authorizedApi = useAuthorizedApi();

	useEffect(() => {
		setMounted(true);
		if (typeof window === "undefined") return;

		try {
			const stored = sessionStorage.getItem(COST_BREAKDOWN_SESSION_KEY);
			if (stored) {
				const parsed = JSON.parse(stored);
				if (Array.isArray(parsed)) {
					setExpandedCostIds(parsed.filter((id) => typeof id === "string"));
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
				JSON.stringify(expandedCostIds),
			);
		} catch {
			// Ignore storage errors
		}
	}, [expandedCostIds]);

	const isDark = mounted ? resolvedTheme === "dark" : true;

	const isResultReady = () =>
		Boolean(tariffResult && customsResult && shippingResult);

	const handleDynamicFormSubmit = (data: DynamicFormData) => {
		setDynamicFormData(data);
		setCurrentStep(2);
		setIsSaved(false);
		setSaveMessage("");
	};

	const handleShippingInfoSubmit = async (data: ShippingInfoForm) => {
		setShippingData(data);
		setError(null);
		setTariffResult(null);
		setCustomsResult(null);
		setShippingResult(null);
		setInsuranceCost(null);
		setInsuranceDetails(null);
		setExpandedCostIds([]);
		setFieldErrors(null);

		if (!dynamicFormData) {
			setError("Please complete product information first.");
			return;
		}

		try {
			setLoading(true);

			const { productInfo, shippingInfo } =
				mapDynamicFormToSchemas(dynamicFormData);
			const finalShippingInfo = { ...shippingInfo, ...data };

			// Tariff
			const tariffPayload = mapFormsToCalculateTariffRequest(
				productInfo,
				finalShippingInfo,
			);
			const tariffResp = await authorizedApi.calculateTariff(tariffPayload);
			setTariffResult(tariffResp);

			// Customs
			const customsPayload = mapFormsToCalculateCustomsRequest(
				productInfo,
				finalShippingInfo,
			);
			const customsResp = await authorizedApi.getCustoms(customsPayload);
			setCustomsResult(customsResp);

			// Shipping
			const shippingPayload = mapFormsToShippingInfoRequest(
				productInfo,
				finalShippingInfo,
			);
			const shippingResp = await authorizedApi.getShippingInfo(shippingPayload);
			setShippingResult(shippingResp);

			// Insurance (optional)
			const insurancePayload = mapFormsToInsuranceInfoRequest(
				productInfo,
				finalShippingInfo,
			);
			try {
				const insuranceResp =
					await authorizedApi.getInsuranceInfo(insurancePayload);
				const inferredCost = toNumber(insuranceResp?.insuranceCost);
				if (inferredCost > 0) {
					setInsuranceCost(inferredCost);
					setInsuranceDetails(insuranceResp);
				}
			} catch {
				// Non-blocking
			}

			setCurrentStep(3);
		} catch (e: any) {
			const message = e?.message || "Failed to calculate tariff";
			setError(message);
			if (e?.fieldErrors) {
				setFieldErrors(e.fieldErrors);
			}
		} finally {
			setLoading(false);
		}
	};

	const handleBackToDynamicForm = () => {
		setCurrentStep(1);
	};

	const handleRestart = () => {
		setCurrentStep(1);
		setDynamicFormData(null);
		setShippingData(null);
		setCustomsResult(null);
		setTariffResult(null);
		setShippingResult(null);
		setInsuranceCost(null);
		setInsuranceDetails(null);
		setExpandedCostIds([]);
		setError(null);
		setFieldErrors(null);
		setIsSaved(false);
		setSaveMessage("");
	};

	// Calculate totals
	const freightNum = toNumber(shippingResult?.freightCost ?? 0);
	const insuranceNum = toNumber(insuranceCost ?? 0);
	const goodsValue = toNumber(tariffResult?.customsValue);
	const otherDutyKeys = [
		"section301Portion",
		"section232Portion",
		"safeguard201Portion",
		"antidumpingPortion",
		"countervailingPortion",
		"adCvdPortion",
	];
	const otherDutyLabels: Record<(typeof otherDutyKeys)[number], string> = {
		section301Portion: "Section 301",
		section232Portion: "Section 232",
		safeguard201Portion: "Safeguard 201",
		antidumpingPortion: "Antidumping",
		countervailingPortion: "Countervailing",
		adCvdPortion: "AD/CVD Combo",
	};
	const otherDutiesTotal = otherDutyKeys.reduce((sum, k) => {
		const v = (tariffResult as any)?.[k];
		return sum + toNumber(v);
	}, 0);

	const otherDutiesDataPoints = otherDutyKeys
		.map((key) => ({
			key,
			amount: toNumber((tariffResult as any)?.[key]),
		}))
		.filter((entry) => entry.amount > 0)
		.map((entry) => ({
			label: otherDutyLabels[entry.key] ?? entry.key,
			value: formatMoney(entry.amount),
		}));

	const grandTotal =
		goodsValue +
		toNumber(tariffResult?.totalDuty) +
		toNumber(customsResult?.total) +
		freightNum +
		insuranceNum;
	const isDutyFree =
		toNumber(tariffResult?.adValPortion) === 0 &&
		toNumber(tariffResult?.specificPortion) === 0 &&
		otherDutiesTotal === 0 &&
		toNumber(tariffResult?.totalDuty) === 0;
	const tradeRouteLabel =
		dynamicFormData && dynamicFormData.exportCountry && dynamicFormData.importCountry
			? `${dynamicFormData.exportCountry} → ${dynamicFormData.importCountry}`
			: "this route";

	const handleSaveCalculation = () => {
		if (!isResultReady() || !dynamicFormData) return;

		const calculationToSave = {
			id: new Date().toISOString(),
			productName: dynamicFormData.productName,
			tradeRoute: tradeRouteLabel,
			totalDuty: grandTotal,
			breakdown: {
				customsValue: goodsValue,
				adValorem: toNumber(tariffResult?.adValPortion),
				specific: toNumber(tariffResult?.specificPortion),
				mpf: toNumber(customsResult?.mpfPortion),
				hmf: toNumber(customsResult?.hmfPortion),
				otherDuties: otherDutiesTotal,
				freight: freightNum,
				insurance: insuranceNum,
			},
			timestamp: new Date().toLocaleString(),
		};

		try {
			const savedCalculations = JSON.parse(
				localStorage.getItem("tariffCalculations") || "[]",
			);
			savedCalculations.unshift(calculationToSave);
			localStorage.setItem(
				"tariffCalculations",
				JSON.stringify(savedCalculations),
			);
			setIsSaved(true);
			setSaveMessage("Calculation saved!");
			setTimeout(() => setSaveMessage(""), 3000);
		} catch (e) {
			setSaveMessage("Error saving calculation.");
			setTimeout(() => setSaveMessage(""), 3000);
		}
	};

	const steps = [
		{
			number: 1,
			title: "Product Classification",
			completed: dynamicFormData !== null,
			description: "HTS code, countries, value, quantities",
			icon: Calculator,
		},
		{
			number: 2,
			title: "Shipping Terms",
			completed: shippingData !== null,
			description: "Shipping method, incoterms",
			icon: Truck,
		},
		{
			number: 3,
			title: "Duty Calculation",
			completed: !!isResultReady(),
			description: "Import duty & fee breakdown",
			icon: CheckCircle,
		},
	] satisfies ProgressStep[];

	const breakdownItems = useMemo<CostBreakdownItem[]>(() => {
		if (!tariffResult || !customsResult || !shippingResult) {
			return [];
		}

		const items: CostBreakdownItem[] = [];

		// Import Duties - Ad Valorem
		const adValPortion = toNumber(tariffResult.adValPortion);
		const customsValue = toNumber(tariffResult.customsValue);
		if (adValPortion > 0 && customsValue > 0) {
			const adValRate =
				customsValue > 0 && Number.isFinite(adValPortion / customsValue)
					? adValPortion / customsValue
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
						{formatMoney(customsValue)}
					</div>
				),
				rateSource: (
					<div className="space-y-1">
						<div>Based on HTS {tariffResult.htsCode}</div>
						<div className="text-xs uppercase tracking-wide text-muted-foreground">
							Agreement: {tariffResult.agreement || "Standard"}
						</div>
					</div>
				),
				reference: (
					<div>
						Rate type {tariffResult.rateTypeCode || "N/A"}; US normal trade rate
					</div>
				),
				dataPoints: [
					{ label: "Customs Value", value: formatMoney(customsValue) },
					{
						label: "Ad Valorem Rate",
						value: formatPercent(adValRate ?? null, 2, 4) || "—",
					},
				],
			});
		}

		// Import Duties - Specific
		const specificDuty = toNumber(tariffResult.specificPortion);
		const quantity = toNumber((tariffResult as any)?.quantity);
		if (specificDuty > 0) {
			const perUnit = quantity > 0 ? specificDuty / quantity : undefined;
			items.push({
				id: "specific-duty",
				title: "Specific Duty",
				amountLabel: formatMoney(specificDuty),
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
							Rate type {tariffResult.rateTypeCode || "N/A"}
						</div>
					</div>
				),
				reference: <div>HTS {tariffResult.htsCode}; US normal trade rate</div>,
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
					<div>
						Sum of special duty programs applied to HTS {tariffResult.htsCode}
					</div>
				),
				rateSource: (
					<div className="space-y-1">
						<div>Derived from tariff measure special duty provisions</div>
						<div className="text-xs uppercase tracking-wide text-muted-foreground">
							Rate type {tariffResult.rateTypeCode || "N/A"}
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
		const mpfPortion = toNumber(customsResult.mpfPortion);
		const mpfBaseCalculated = customsValue * MPF_RATE;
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
						{mpfRateDisplay} × {formatMoney(customsValue)} ={" "}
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
						value: formatMoney(customsValue),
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
		const hmfPortion = toNumber(customsResult.hmfPortion);
		if (hmfPortion > 0) {
			const transportMode = formatTransportMode(shippingResult.transportMode);
			items.push({
				id: "hmf",
				title: "Harbor Maintenance Fee (HMF)",
				amountLabel: formatMoney(hmfPortion),
				icon: <Ship className="size-5" />,
				subtitle: "Applies to ocean freight",
				formula: (
					<div>
						{(formatPercent(HMF_RATE, 3, 3) || "0.125%") + " × "}
						{formatMoney(customsValue)}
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
		const freightCost = toNumber(shippingResult.freightCost);
		const shippingWeight = shippingData
			? toNumber(shippingData.weightKg)
			: undefined;
		const shippingVolume = shippingData
			? toNumber(
					(shippingData as any).volumeCubicMeters ??
						shippingData.volumeCubicMeters,
				)
			: undefined;
		const freightWeight =
			toNumber((shippingResult as any)?.weightKg) ||
			shippingWeight ||
			undefined;
		const freightVolume =
			toNumber((shippingResult as any)?.volumeCubicMeters) ||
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
						Base {formatMoney(shippingResult.baseRate)} + fuel{" "}
						{formatMoney(shippingResult.fuelSurcharge)}
					</div>
					{shippingResult.weightSurcharge ? (
						<div>
							+ weight surcharge {formatMoney(shippingResult.weightSurcharge)}
						</div>
					) : null}
					{shippingResult.specialHandlingSurcharge ? (
						<div>
							+ special handling{" "}
							{formatMoney(shippingResult.specialHandlingSurcharge)}
						</div>
					) : null}
				</div>
			),
			rateSource: (
				<div>
					{formatTransportMode(shippingResult.transportMode)} network over{" "}
					{formatNumber(shippingResult.distanceKm)} km
				</div>
			),
			reference: (
				<div>
					Internal freight rate tables;{" "}
					{formatNumber(shippingResult.estimatedTransitDays)} day transit
					estimate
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
			const basePremium =
				premiumRateDecimal != null
					? customsValue * premiumRateDecimal
					: undefined;
			const bufferAmount =
				basePremium != null ? insuranceNum - basePremium : undefined;
			const bufferPercent =
				basePremium && basePremium !== 0
					? bufferAmount! / basePremium
					: undefined;
			const riskLabel = formatTitleCase(insuranceDetails?.riskLevel);

			items.push({
				id: "insurance",
				title: "Freight Insurance",
				amountLabel: formatMoney(insuranceNum),
				icon: <Shield className="size-5" />,
				formula: (
					<div className="space-y-1">
						<div>
							{formatPercent(premiumRateDecimal ?? null, 2, 4) ||
								"Premium rate"}{" "}
							× {formatMoney(customsValue)}
							{basePremium != null ? ` = ${formatMoney(basePremium)}` : ""}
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
				reference: (
					<div>Coverage based on HTS {tariffResult.htsCode} risk profile</div>
				),
				dataPoints: [
					{ label: "Customs Value", value: formatMoney(customsValue) },
					{
						label: "Premium Rate",
						value: formatPercent(premiumRateDecimal ?? null, 2, 4) || "—",
					},
					{
						label: "Calculated Premium",
						value: basePremium != null ? formatMoney(basePremium) : "—",
					},
					{
						label: "Buffer",
						value:
							bufferAmount != null
								? `${formatMoney(bufferAmount)}${
										bufferPercent != null
											? ` (${formatPercent(bufferPercent, 2, 2)})`
											: ""
									}`
								: "—",
					},
				],
			});
		}

		return items;
	}, [
		customsResult,
		insuranceNum,
		otherDutiesDataPoints,
		otherDutiesTotal,
		shippingResult,
		tariffResult,
		insuranceDetails,
		shippingData,
	]);


	if (!isLoaded) {
		return (
			<div
				className={`flex items-center justify-center min-h-screen ${
					isDark ? "bg-gray-900" : "bg-white"
				}`}
			>
				<div className={isDark ? "text-white" : "text-gray-900"}>
					Loading...
				</div>
			</div>
		);
	}

	return (
		<div
			className={`min-h-screen transition-colors duration-300 ${
				isDark ? "bg-gray-900" : "bg-gray-50"
			} relative`}
		>
			{/* Subtle Background Pattern */}
			<div
				className="absolute inset-0 opacity-[0.02]"
				style={{
					backgroundImage: isDark
						? "radial-gradient(circle, #ffffff 0.5px, transparent 0.5px)"
						: "radial-gradient(circle, #000000 0.5px, transparent 0.5px)",
					backgroundSize: "30px 30px",
				}}
			/>

			<div className="container px-4 py-8 mx-auto max-w-6xl relative z-10">
				<PageHeader
					isDark={isDark}
					title="Smart Tariff Calculator"
					subtitle="Calculate import duties and fees for your international shipments with precision."
				/>

				<ProgressSteps
					isDark={isDark}
					currentStep={currentStep}
					steps={steps}
				/>

				{/* Form Content */}
				<div>
					{currentStep === 1 && (
						<DynamicTariffForm
							onSubmit={handleDynamicFormSubmit}
							initialData={dynamicFormData || {}}
						/>
					)}
					{currentStep === 2 && (
						<ShippingInfoFormComponent
							onSubmit={handleShippingInfoSubmit}
							onBack={handleBackToDynamicForm}
							initialData={shippingData || undefined}
						/>
					)}
				</div>

				<StatusPanel
					isDark={isDark}
					loading={loading}
					error={error}
					fieldErrors={fieldErrors}
				/>

				{dynamicFormData && currentStep >= 2 && (
					<ProductSummaryCard
						isDark={isDark}
						data={dynamicFormData}
						formatMoney={formatMoney}
					/>
				)}

				{isResultReady() && currentStep === 3 && tariffResult && (
					<ResultPanel
						isDark={isDark}
						isDutyFree={isDutyFree}
						tradeRouteLabel={tradeRouteLabel}
						tariffResult={tariffResult}
						grandTotal={grandTotal}
						breakdownItems={breakdownItems}
						expandedCostIds={expandedCostIds}
						onExpandedChange={setExpandedCostIds}
						isSaved={isSaved}
						saveMessage={saveMessage}
						onSave={handleSaveCalculation}
						onRestart={handleRestart}
					/>
				)}
			</div>
		</div>
	);
}
