"use client";

import { useUser } from "@clerk/nextjs";
import { useTheme } from "next-themes";
import { useEffect, useState } from "react";
import Link from "next/link";
import { DynamicTariffForm } from "@/features/tariff-calculator/components/dynamic-tariff-form";
import { ShippingInfoFormComponent } from "@/features/tariff-calculator/components/shipping-info-form";
import { ShippingInfoForm } from "@/features/tariff-calculator/schema/calculator-schema";
import {
  CheckCircle,
  ArrowRight,
  Calculator,
  Truck,
  FileText,
  Landmark,
  Package,
  Save,
  History,
  Ship,
  Shield,
  Scale,
} from "lucide-react";
import {
  CalculateCustomsResponse,
  ShippingInfoResponse,
  type CalculateTariffResponse,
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
import { NumberTicker } from "@/components/ui/number-ticker";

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
  if (typeof v === "number") return v;
  if (typeof v === "string") {
    const n = Number(v);
    return Number.isFinite(n) ? n : 0;
  }
  return 0;
};

export default function IntegratedCalculatorPage() {
  const { isLoaded } = useUser();
  const { resolvedTheme } = useTheme();
  const [mounted, setMounted] = useState(false);
  const [currentStep, setCurrentStep] = useState(1);
  const [dynamicFormData, setDynamicFormData] =
    useState<DynamicFormData | null>(null);
  const [shippingData, setShippingData] = useState<ShippingInfoForm | null>(
    null
  );
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [fieldErrors, setFieldErrors] = useState<Record<string, string> | null>(
    null
  );
  const [tariffResult, setTariffResult] =
    useState<CalculateTariffResponse | null>(null);
  const [customsResult, setCustomsResult] =
    useState<CalculateCustomsResponse | null>(null);
  const [shippingResult, setShippingResult] =
    useState<ShippingInfoResponse | null>(null);
  const [insuranceCost, setInsuranceCost] = useState<number | null>(null);
  const [isSaved, setIsSaved] = useState(false);
  const [saveMessage, setSaveMessage] = useState("");
  const authorizedApi = useAuthorizedApi();

  useEffect(() => {
    setMounted(true);
  }, []);

  const isDark = mounted ? resolvedTheme === "dark" : true;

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
        finalShippingInfo
      );
      const tariffResp = await authorizedApi.calculateTariff(tariffPayload);
      setTariffResult(tariffResp);

      // Customs
      const customsPayload = mapFormsToCalculateCustomsRequest(
        productInfo,
        finalShippingInfo
      );
      const customsResp = await authorizedApi.getCustoms(customsPayload);
      setCustomsResult(customsResp);

      // Shipping
      const shippingPayload = mapFormsToShippingInfoRequest(
        productInfo,
        finalShippingInfo
      );
      const shippingResp = await authorizedApi.getShippingInfo(shippingPayload);
      setShippingResult(shippingResp);

      // Insurance (optional)
      const insurancePayload = mapFormsToInsuranceInfoRequest(
        productInfo,
        finalShippingInfo
      );
      try {
        const insuranceResp: any = await authorizedApi.getInsuranceInfo(
          insurancePayload
        );
        const inferred =
          typeof insuranceResp.insuranceCost === "number"
            ? insuranceResp.insuranceCost
            : toNumber(
                insuranceResp?.premium ??
                  insuranceResp?.total ??
                  insuranceResp?.amount
              );
        if (inferred > 0) setInsuranceCost(inferred);
      } catch {
        // Non-blocking
      }

      // Risk
      const riskPayload = insurancePayload; // Reuse insurance payload for risk assessment
      console.log("Risk Assessment:", riskPayload);
      const riskResp = await authorizedApi.assessRisk(riskPayload);
      console.log("Risk Assessment:", riskResp);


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
    setError(null);
    setFieldErrors(null);
    setIsSaved(false);
    setSaveMessage("");
  };

  // Calculate totals
  const freightNum = toNumber(shippingResult?.freightCost ?? 0);
  const insuranceNum = toNumber(insuranceCost ?? 0);

  const otherDutyKeys = [
    "section301Portion",
    "section232Portion",
    "safeguard201Portion",
    "antidumpingPortion",
    "countervailingPortion",
    "adCvdPortion",
  ] as const;
  const otherDutiesTotal = otherDutyKeys.reduce((sum, k) => {
    const v = (tariffResult as any)?.[k];
    return sum + toNumber(v);
  }, 0);

  const grandTotal =
    toNumber(tariffResult?.totalDuty) +
    toNumber(customsResult?.total) +
    freightNum +
    insuranceNum;

  const handleSaveCalculation = () => {
    if (!isResultReady() || !dynamicFormData) return;

    const calculationToSave = {
      id: new Date().toISOString(),
      productName: dynamicFormData.productName,
      tradeRoute: `${dynamicFormData.exportCountry} → ${dynamicFormData.importCountry}`,
      totalDuty: grandTotal,
      breakdown: {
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
        localStorage.getItem("tariffCalculations") || "[]"
      );
      savedCalculations.unshift(calculationToSave);
      localStorage.setItem(
        "tariffCalculations",
        JSON.stringify(savedCalculations)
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
      icon: Calculator,
    },
    {
      number: 2,
      title: "Shipping Terms",
      completed: shippingData !== null,
      icon: Truck,
    },
    {
      number: 3,
      title: "Duty Calculation",
      completed: !!isResultReady(),
      icon: CheckCircle,
    },
  ];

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
        {/* Header */}
        <div className="flex justify-between items-center mb-8">
          <div className="text-left">
            <h1 className="mb-2 text-4xl font-bold text-cyan-500">
              Smart Tariff Calculator
            </h1>
            <p
              className={`text-lg max-w-2xl ${
                isDark ? "text-gray-400" : "text-gray-500"
              }`}
            >
              Calculate import duties and fees for your international shipments
              with precision.
            </p>
          </div>
          <Link
            href="/calculator/history"
            className={`flex items-center gap-2 px-4 py-2 text-sm font-semibold rounded-lg transition-colors ${
              isDark
                ? "bg-gray-700 hover:bg-gray-600"
                : "bg-gray-200 hover:bg-gray-300"
            }`}
          >
            <History className="w-4 h-4" />
            View History
          </Link>
        </div>

        {/* Progress Steps */}
        <div className="mb-8">
          <div className="flex items-center justify-center gap-4 flex-wrap">
            {steps.map((step, index) => (
              <div key={step.number} className="flex items-center gap-4">
                <div className="flex items-center gap-3">
                  <div
                    className={`w-12 h-12 rounded-full flex items-center justify-center text-sm font-semibold transition-all duration-300 ${
                      step.completed
                        ? "bg-emerald-500 text-white"
                        : currentStep === step.number
                        ? "bg-cyan-500 text-white"
                        : isDark
                        ? "bg-gray-600 text-gray-400"
                        : "bg-gray-200 text-gray-500"
                    }`}
                  >
                    {step.completed ? (
                      <CheckCircle className="w-6 h-6" />
                    ) : (
                      <step.icon className="w-6 h-6" />
                    )}
                  </div>
                  <div className="text-left">
                    <div
                      className={`text-sm font-semibold ${
                        step.completed || currentStep === step.number
                          ? "text-cyan-500"
                          : isDark
                          ? "text-gray-400"
                          : "text-gray-500"
                      }`}
                    >
                      {step.title}
                    </div>
                    <div
                      className={`text-xs mt-0.5 ${
                        isDark ? "text-gray-500" : "text-gray-400"
                      }`}
                    >
                      {step.number === 1 &&
                        "HTS code, countries, value, quantities"}
                      {step.number === 2 && "Shipping method, incoterms"}
                      {step.number === 3 && "Import duty & fee breakdown"}
                    </div>
                  </div>
                </div>
                {index < steps.length - 1 && (
                  <ArrowRight
                    className={`w-5 h-5 flex-shrink-0 ${
                      isDark ? "text-gray-600" : "text-gray-300"
                    }`}
                  />
                )}
              </div>
            ))}
          </div>
        </div>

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

        {/* Loading / Error */}
        {(loading || error || fieldErrors) && (
          <div
            className={`p-4 mt-6 rounded-xl border shadow-sm ${
              isDark
                ? "bg-gray-800 border-gray-600"
                : "bg-white border-gray-200"
            }`}
          >
            {loading && (
              <div
                className={`flex items-center gap-3 ${
                  isDark ? "text-white" : "text-gray-900"
                }`}
              >
                <div className="w-5 h-5 border-2 border-cyan-500 border-t-transparent rounded-full animate-spin" />
                Calculating tariff with optimal duty selection...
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
                <div
                  className={`font-semibold ${
                    isDark ? "text-red-300" : "text-red-700"
                  }`}
                >
                  Validation errors:
                </div>
                <ul
                  className={`mt-2 pl-4 ${
                    isDark ? "text-red-300" : "text-red-700"
                  }`}
                >
                  {Object.entries(fieldErrors).map(([field, msg]) => (
                    <li key={field} className="mb-1">
                      <strong>{field}</strong>: {msg}
                    </li>
                  ))}
                </ul>
              </div>
            )}
          </div>
        )}

        {/* Product Summary */}
        {dynamicFormData && currentStep >= 2 && (
          <div
            className={`p-6 mt-6 border rounded-xl ${
              isDark
                ? "bg-gray-800 border-gray-700"
                : "bg-white border-gray-200"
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
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4 text-sm">
              <div>
                <span
                  className={`font-medium ${
                    isDark ? "text-gray-400" : "text-gray-500"
                  }`}
                >
                  Product:
                </span>
                <div
                  className={`font-semibold ${
                    isDark ? "text-white" : "text-gray-900"
                  }`}
                >
                  {dynamicFormData.productName || "Not specified"}
                </div>
              </div>
              <div>
                <span
                  className={`font-medium ${
                    isDark ? "text-gray-400" : "text-gray-500"
                  }`}
                >
                  Trade Route:
                </span>
                <div
                  className={`font-semibold ${
                    isDark ? "text-white" : "text-gray-900"
                  }`}
                >
                  {dynamicFormData.exportCountry} →{" "}
                  {dynamicFormData.importCountry}
                </div>
              </div>
              <div>
                <span
                  className={`font-medium ${
                    isDark ? "text-gray-400" : "text-gray-500"
                  }`}
                >
                  HTS Code:
                </span>
                <div
                  className={`font-semibold ${
                    isDark ? "text-white" : "text-gray-900"
                  }`}
                >
                  {dynamicFormData.htsCode}
                </div>
              </div>
              <div>
                <span
                  className={`font-medium ${
                    isDark ? "text-gray-400" : "text-gray-500"
                  }`}
                >
                  Customs Value:
                </span>
                <div
                  className={`font-semibold ${
                    isDark ? "text-white" : "text-gray-900"
                  }`}
                >
                  {formatMoney(dynamicFormData.customsValue)}
                </div>
              </div>
              {dynamicFormData.quantity && (
                <div>
                  <span
                    className={`font-medium ${
                      isDark ? "text-gray-400" : "text-gray-500"
                    }`}
                  >
                    Quantity:
                  </span>
                  <div
                    className={`font-semibold ${
                      isDark ? "text-white" : "text-gray-900"
                    }`}
                  >
                    {dynamicFormData.quantity}{" "}
                    {dynamicFormData.quantity2
                      ? `+ ${dynamicFormData.quantity2}`
                      : ""}
                  </div>
                </div>
              )}
            </div>
          </div>
        )}

        {/* REDESIGNED Result Page */}
        {isResultReady() && currentStep === 3 && (
          <div
            className={`p-8 mt-8 border rounded-2xl shadow-lg transition-all duration-500 ${
              isDark
                ? "bg-gray-800 border-gray-700"
                : "bg-white border-gray-200"
            }`}
          >
            {/* Header */}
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
                <p
                  className={`mt-2 text-base ${
                    isDark ? "text-gray-400" : "text-gray-500"
                  }`}
                >
                  Here's your comprehensive import cost breakdown
                </p>
              </div>
            </div>

            {/* Split Layout: Total on Left, Breakdown on Right */}
            <div className="grid grid-cols-1 lg:grid-cols-5 gap-8 mb-8">
              {/* LEFT: Total Result (2 columns) */}
              <div className="lg:col-span-2">
                <div
                  className={`p-8 rounded-2xl text-center h-full flex flex-col justify-center ${
                    isDark
                      ? "bg-gradient-to-br from-emerald-900/20 to-cyan-900/20 border border-emerald-700/30"
                      : "bg-gradient-to-br from-emerald-50 to-cyan-50 border border-emerald-200"
                  }`}
                >
                  <p
                    className={`text-lg font-medium mb-3 ${
                      isDark ? "text-emerald-300" : "text-emerald-600"
                    }`}
                  >
                    Total Landing Cost
                  </p>
                  <div
                    className={`flex items-center justify-center font-bold ${
                      isDark ? "text-white" : "text-gray-900"
                    }`}
                  >
                    <span className="text-3xl mr-2">$</span>
                    <NumberTicker
                      value={grandTotal}
                      className="text-5xl md:text-6xl"
                      style={{ color: isDark ? "#ffffff" : "#111827" }}
                    />
                  </div>
                  <p
                    className={`text-sm mt-3 ${
                      isDark ? "text-gray-400" : "text-gray-500"
                    }`}
                  >
                    All duties, fees, and logistics included
                  </p>
                </div>
              </div>

              {/* RIGHT: Breakdown Details (3 columns) */}
              <div className="lg:col-span-3 space-y-6">
                {/* Tariff Section */}
                <div>
                  <h4
                    className={`text-lg font-semibold mb-3 flex items-center gap-2 ${
                      isDark ? "text-white" : "text-gray-800"
                    }`}
                  >
                    <Landmark
                      className={`w-5 h-5 ${
                        isDark ? "text-cyan-400" : "text-cyan-500"
                      }`}
                    />
                    Import Duties
                  </h4>
                  <div className="grid grid-cols-2 gap-4">
                    <div
                      className={`p-4 rounded-lg ${
                        isDark ? "bg-gray-700/30" : "bg-gray-50"
                      }`}
                    >
                      <div
                        className={`text-sm ${
                          isDark ? "text-gray-400" : "text-gray-500"
                        }`}
                      >
                        Ad Valorem
                      </div>
                      <div
                        className={`text-xl font-semibold ${
                          isDark ? "text-white" : "text-gray-900"
                        }`}
                      >
                        {formatMoney(tariffResult!.adValPortion)}
                      </div>
                    </div>
                    <div
                      className={`p-4 rounded-lg ${
                        isDark ? "bg-gray-700/30" : "bg-gray-50"
                      }`}
                    >
                      <div
                        className={`text-sm ${
                          isDark ? "text-gray-400" : "text-gray-500"
                        }`}
                      >
                        Specific
                      </div>
                      <div
                        className={`text-xl font-semibold ${
                          isDark ? "text-white" : "text-gray-900"
                        }`}
                      >
                        {formatMoney(tariffResult!.specificPortion)}
                      </div>
                    </div>
                  </div>
                </div>

                {/* Customs Fees Section */}
                <div>
                  <h4
                    className={`text-lg font-semibold mb-3 flex items-center gap-2 ${
                      isDark ? "text-white" : "text-gray-800"
                    }`}
                  >
                    <FileText
                      className={`w-5 h-5 ${
                        isDark ? "text-cyan-400" : "text-cyan-500"
                      }`}
                    />
                    Customs Fees
                  </h4>
                  <div className="grid grid-cols-2 gap-4">
                    <div
                      className={`p-4 rounded-lg ${
                        isDark ? "bg-gray-700/30" : "bg-gray-50"
                      }`}
                    >
                      <div
                        className={`text-sm ${
                          isDark ? "text-gray-400" : "text-gray-500"
                        }`}
                      >
                        MPF
                      </div>
                      <div
                        className={`text-xl font-semibold ${
                          isDark ? "text-white" : "text-gray-900"
                        }`}
                      >
                        {formatMoney(customsResult!.mpfPortion)}
                      </div>
                    </div>
                    {toNumber(customsResult?.hmfPortion) > 0 && (
                      <div
                        className={`p-4 rounded-lg ${
                          isDark ? "bg-gray-700/30" : "bg-gray-50"
                        }`}
                      >
                        <div
                          className={`text-sm ${
                            isDark ? "text-gray-400" : "text-gray-500"
                          }`}
                        >
                          HMF (Ocean)
                        </div>
                        <div
                          className={`text-xl font-semibold ${
                            isDark ? "text-white" : "text-gray-900"
                          }`}
                        >
                          {formatMoney(customsResult!.hmfPortion)}
                        </div>
                      </div>
                    )}
                  </div>
                </div>

                {/* Logistics Section */}
                <div>
                  <h4
                    className={`text-lg font-semibold mb-3 flex items-center gap-2 ${
                      isDark ? "text-white" : "text-gray-800"
                    }`}
                  >
                    <Truck
                      className={`w-5 h-5 ${
                        isDark ? "text-cyan-400" : "text-cyan-500"
                      }`}
                    />
                    Logistics
                  </h4>
                  <div className="grid grid-cols-2 gap-4">
                    <div
                      className={`p-4 rounded-lg ${
                        isDark ? "bg-gray-700/30" : "bg-gray-50"
                      }`}
                    >
                      <div
                        className={`text-sm ${
                          isDark ? "text-gray-400" : "text-gray-500"
                        }`}
                      >
                        Freight
                      </div>
                      <div
                        className={`text-xl font-semibold ${
                          isDark ? "text-white" : "text-gray-900"
                        }`}
                      >
                        {formatMoney(shippingResult!.freightCost)}
                      </div>
                    </div>
                    {insuranceNum > 0 && (
                      <div
                        className={`p-4 rounded-lg ${
                          isDark ? "bg-gray-700/30" : "bg-gray-50"
                        }`}
                      >
                        <div
                          className={`text-sm ${
                            isDark ? "text-gray-400" : "text-gray-500"
                          }`}
                        >
                          Freight Insurance
                        </div>
                        <div
                          className={`text-xl font-semibold ${
                            isDark ? "text-white" : "text-gray-900"
                          }`}
                        >
                          {formatMoney(insuranceNum)}
                        </div>
                      </div>
                    )}
                  </div>
                </div>

                {/* Other Duties (if applicable) */}
                {otherDutiesTotal > 0 && (
                  <div>
                    <h4
                      className={`text-lg font-semibold mb-3 flex items-center gap-2 ${
                        isDark ? "text-white" : "text-gray-800"
                      }`}
                    >
                      <Scale
                        className={`w-5 h-5 ${
                          isDark ? "text-cyan-400" : "text-cyan-500"
                        }`}
                      />
                      Additional Duties
                    </h4>
                    <div
                      className={`p-4 rounded-lg ${
                        isDark ? "bg-gray-700/30" : "bg-gray-50"
                      }`}
                    >
                      <div
                        className={`text-sm ${
                          isDark ? "text-gray-400" : "text-gray-500"
                        }`}
                      >
                        Section 301/232 & AD/CVD
                      </div>
                      <div
                        className={`text-xl font-semibold ${
                          isDark ? "text-white" : "text-gray-900"
                        }`}
                      >
                        {formatMoney(otherDutiesTotal)}
                      </div>
                    </div>
                  </div>
                )}
              </div>
            </div>

            {/* Action Buttons */}
            <div className="flex flex-col sm:flex-row items-center justify-center gap-4 pt-6 border-t border-dashed">
              <button
                onClick={handleSaveCalculation}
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
                onClick={handleRestart}
                className={`w-full sm:w-auto flex items-center justify-center gap-2 px-8 py-3 text-sm font-semibold rounded-lg transition-colors ${
                  isDark
                    ? "bg-cyan-600 hover:bg-cyan-700 text-white"
                    : "bg-cyan-500 hover:bg-cyan-600 text-white"
                }`}
              >
                <History className="w-4 h-4" />
                Start New Calculation
              </button>
            </div>
            {saveMessage && (
              <p className="text-center text-sm text-emerald-500 mt-4">
                {saveMessage}
              </p>
            )}
          </div>
        )}
      </div>
    </div>
  );
}
