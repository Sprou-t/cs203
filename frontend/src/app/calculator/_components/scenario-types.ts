"use client";

import type { ShippingInfoForm } from "@/features/tariff-calculator/schema/calculator-schema";
import type {
	CalculateCustomsResponse,
	ShippingInfoResponse,
	CalculateTariffResponse,
	InsuranceInfoResponse,
	RiskAssessResponse,
} from "@/lib/api-client";
import type { CostBreakdownItem } from "@/features/tariff-calculator/components/cost-breakdown";

export type SharedShippingData = Omit<ShippingInfoForm, "shippingMethod">;

export type ScenarioFormValue = {
	scenarioId: string;
	name: string;
	exportCountry: string;
	shippingMethod: ShippingInfoForm["shippingMethod"];
};

export type ScenarioPlannerSubmission = {
	shared: SharedShippingData;
	scenarios: ScenarioFormValue[];
};

export type ScenarioComputationResult = {
	tariff: CalculateTariffResponse;
	customs: CalculateCustomsResponse;
	shipping: ShippingInfoResponse;
	insuranceDetails: InsuranceInfoResponse | null;
	insuranceCost: number | null;
	risk: RiskAssessResponse | null;
};

export type ScenarioStatus = "idle" | "loading" | "ready" | "error";

export type ScenarioState = ScenarioFormValue & {
	status: ScenarioStatus;
	error?: string;
	result?: ScenarioComputationResult;
	autoMeta?: {
		heuristicScore?: number;
		distanceKm?: number;
		source?: "auto" | "manual";
		isBest?: boolean;
	};
};

export type ScenarioMetrics = {
	breakdownItems: CostBreakdownItem[];
	grandTotal: number;
	isDutyFree: boolean;
	goodsValue: number;
	freightCost: number;
	insuranceCost: number;
	customsFees: number;
	totalDuty: number;
	adValPortion: number;
	specificPortion: number;
	mpfPortion: number;
	hmfPortion: number;
	otherDutiesTotal: number;
};

export type ScenarioPresentation = {
	scenario: ScenarioState;
	tradeRouteLabel: string;
	metrics?: ScenarioMetrics;
};

export const createScenarioId = (): string => {
	if (typeof globalThis !== "undefined") {
		const globalCrypto = (globalThis as { crypto?: Pick<Crypto, "randomUUID"> })
			.crypto;
		if (globalCrypto && typeof globalCrypto.randomUUID === "function") {
			return globalCrypto.randomUUID();
		}
	}
	return `scenario-${Math.random().toString(36).slice(2, 10)}`;
};
