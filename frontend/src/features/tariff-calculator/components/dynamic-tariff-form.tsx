"use client";

import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { useState, useEffect, useMemo, useCallback } from "react";
import { useTheme } from "next-themes";
import {
    Package,
    DollarSign,
    MapPin,
    Hash,
    Info,
    CheckCircle,
    AlertCircle,
    Scale,
    ArrowRight,
    ChevronDown,
} from "lucide-react";
import { HtsAutocomplete } from "./hts-autocomplete";
import { CountrySelect } from "@/components/ui/country-select";
import { useHtsDetailsQuery } from "@/lib/api-hooks";
import { HtsDetailsRequest, RateTypeDetails } from "@/lib/api-client";
import { z } from "zod";

// Enhanced schema for dynamic form
const dynamicTariffSchema = z.object({
    // Core required fields
    importCountry: z.string().min(1, "Import country is required"),
    exportCountry: z.string().min(1, "Export country is required"),
    htsCode: z.string().min(1, "HTS code is required"),
    customsValue: z.string().optional(), // Made optional - conditionally validated

    // Dynamic quantity fields (optional, shown based on HTS requirements)
    quantity: z.string().optional(),
    quantity2: z.string().optional(),

    // Optional fields for better HTS suggestions (with length limits for performance)
    productName: z
        .string()
        .max(50, "Product name too long (max 50 characters)")
        .optional(),
    productDescription: z
        .string()
        .max(200, "Product description too long (max 200 characters)")
        .optional(),
});

type DynamicTariffForm = z.infer<typeof dynamicTariffSchema>;

interface HtsCodeDetails {
    htsCode: string;
    description: string;
    quantity1Code?: string;
    quantity2Code?: string;
    countryCode: string;
}

// Backend API Response interfaces
interface QuantityRequirement {
    needsQuantity1: boolean;
    needsQuantity2: boolean;
    needsCustomsValue: boolean;
    quantity1Label: string;
    quantity2Label: string;
    quantity1Unit: string;
    quantity2Unit: string;
    rateTypeInfo?: string;
}

interface DynamicTariffFormProps {
    onSubmit: (data: DynamicTariffForm) => void;
    initialData?: Partial<DynamicTariffForm>;
}

const DEFAULT_QUANTITY_REQUIREMENTS: QuantityRequirement = {
    needsQuantity1: false,
    needsQuantity2: false,
    needsCustomsValue: true,
    quantity1Label: "Primary Quantity",
    quantity2Label: "Secondary Quantity",
    quantity1Unit: "units",
    quantity2Unit: "units",
};

export function DynamicTariffForm({
    onSubmit,
    initialData,
}: DynamicTariffFormProps) {
    const { resolvedTheme } = useTheme();
    const [mounted, setMounted] = useState(false);
    const [selectedHts, setSelectedHts] = useState<HtsCodeDetails | null>(null);
    const [availableTariffMeasures, setAvailableTariffMeasures] = useState<RateTypeDetails[]>([]);
    const [selectedTariffMeasure, setSelectedTariffMeasure] = useState<RateTypeDetails | null>(null);
    const [quantityReqs, setQuantityReqs] = useState<QuantityRequirement>(() => ({
        ...DEFAULT_QUANTITY_REQUIREMENTS,
    }));

    useEffect(() => {
        setMounted(true);
    }, []);

    const isDark = mounted ? resolvedTheme === "dark" : true;

    const {
        register,
        handleSubmit,
        formState: { errors, isSubmitting },
        setValue,
        watch,
        setError,
        clearErrors,
    } = useForm<DynamicTariffForm>({
        resolver: zodResolver(dynamicTariffSchema),
        defaultValues: initialData,
    });

    // Custom submit handler with conditional validation
    const handleFormSubmit = (data: DynamicTariffForm) => {
        // Clear any previous errors
        clearErrors();

        // Validate customs value if needed
        if (
            quantityReqs.needsCustomsValue &&
            (!data.customsValue || data.customsValue.trim() === "")
        ) {
            setError("customsValue", {
                type: "manual",
                message: "Customs value is required for duty and MPF calculation",
            });
            return;
        }

        // Validate quantity fields if needed
        if (
            quantityReqs.needsQuantity1 &&
            (!data.quantity || data.quantity.trim() === "")
        ) {
            setError("quantity", {
                type: "manual",
                message: `${quantityReqs.quantity1Label} is required`,
            });
            return;
        }

        if (
            quantityReqs.needsQuantity2 &&
            (!data.quantity2 || data.quantity2.trim() === "")
        ) {
            setError("quantity2", {
                type: "manual",
                message: `${quantityReqs.quantity2Label} is required`,
            });
            return;
        }

        // Submit the form
        onSubmit(data);
    };

    const watchedValues = watch();
    const htsCode = watchedValues.htsCode || "";
    const importCountry = watchedValues.importCountry || "";
    const exportCountry = watchedValues.exportCountry || "";

    // Clear dependent fields when import country changes
    useEffect(() => {
        if (watchedValues.importCountry) {
            // Clear product name and HTS code when country changes
            // This prevents stale suggestions from the wrong country
            setValue("productName", "");
            setValue("htsCode", "");
            setSelectedHts(null);
        }
    }, [watchedValues.importCountry, setValue]);

    const htsDetailsEnabled = Boolean(
        htsCode && htsCode.length >= 7 && importCountry && exportCountry,
    );

    const htsDetailsRequest: HtsDetailsRequest = useMemo(
        () => ({
            htsCode,
            importCountryCode: importCountry,
            exportCountryCode: exportCountry,
        }),
        [htsCode, importCountry, exportCountry],
    );

    const htsDetailsQuery = useHtsDetailsQuery(htsDetailsRequest, {
        enabled: htsDetailsEnabled,
        queryKey: ["hts-details", htsCode, importCountry, exportCountry],
    });

    const isLoadingHts = htsDetailsQuery.isFetching;

    // Helper function to get rate type description
    const getRateTypeDescription = useCallback((rateTypeCode: string): string => {
        rateTypeCode = parseInt(rateTypeCode, 10).toString();
        switch (rateTypeCode) {
            case "0":
                return "Duty-free product - no duty charged, MPF still applies";
            case "1":
                return "Duty calculated based on weight, plus MPF based on value";
            case "2":
                return "Duty calculated based on quantity, plus MPF based on value";
            case "3":
                return "Duty calculated on both measurements, plus MPF based on value";
            case "4":
                return "Duty calculated on both weight and value (compound rate)";
            case "5":
                return "Duty calculated on both quantity and value (compound rate)";
            case "6":
                return "Complex duty calculation using all measurements and value";
            case "7":
                return "Duty calculated as percentage of customs value (ad valorem)";
            default:
                return "something went wrong";
        }
    }, []);

    // Handle tariff measure selection change
    const handleTariffMeasureChange = useCallback(
        (tariffMeasure: RateTypeDetails) => {
            setSelectedTariffMeasure(tariffMeasure);

            // Update quantity requirements based on the selected tariff measure
            setQuantityReqs({
                needsQuantity1: tariffMeasure.needsQuantity1,
                needsQuantity2: tariffMeasure.needsQuantity2,
                needsCustomsValue: tariffMeasure.needsCustomsValue,
                quantity1Label: `Primary Quantity${selectedHts?.quantity1Code ? ` (${selectedHts.quantity1Code})` : ""}`,
                quantity2Label: `Secondary Quantity${selectedHts?.quantity2Code ? ` (${selectedHts.quantity2Code})` : ""}`,
                quantity1Unit: selectedHts?.quantity1Code || "units",
                quantity2Unit: selectedHts?.quantity2Code || "units",
                rateTypeInfo: getRateTypeDescription(tariffMeasure.rateTypeCode),
            });
        },
        [selectedHts, getRateTypeDescription]
    );

    // Fallback function for when API is unavailable - MINIMAL hardcoding
    const determineQuantityRequirementsFallback = useCallback(
        (hts: HtsCodeDetails): QuantityRequirement => {
            // When API fails, show conservative form requiring all possible inputs
            // This ensures users can always input data, even without backend connectivity
            const hasQ1 = !!hts.quantity1Code;
            const hasQ2 = !!hts.quantity2Code;

            return {
                needsQuantity1: hasQ1, // Show quantity1 field if HTS has a quantity1 code
                needsQuantity2: hasQ2, // Show quantity2 field if HTS has a quantity2 code
                needsCustomsValue: true, // Always show customs value as fallback
                quantity1Label: `Primary Quantity${hts.quantity1Code ? ` (${hts.quantity1Code})` : ""}`,
                quantity2Label: `Secondary Quantity${hts.quantity2Code ? ` (${hts.quantity2Code})` : ""}`,
                quantity1Unit: hts.quantity1Code || "units",
                quantity2Unit: hts.quantity2Code || "units",
                rateTypeInfo:
                    "Unable to determine rate type - API unavailable. Please check your inputs.",
            };
        },
        [],
    );

    useEffect(() => {
        if (!htsDetailsEnabled) {
            setSelectedHts(null);
            setAvailableTariffMeasures([]);
            setSelectedTariffMeasure(null);
            setQuantityReqs({ ...DEFAULT_QUANTITY_REQUIREMENTS });
        }
    }, [htsDetailsEnabled]);

    useEffect(() => {
        const details = htsDetailsQuery.data;
        if (!details) {
            return;
        }

        console.log("htsDetailsQuery", details);

        const normalizedHts = {
            htsCode: details.htsCode,
            description: details.briefDescription,
            quantity1Code: details.quantity1Code,
            quantity2Code: details.quantity2Code,
            countryCode: importCountry,
        };
        setSelectedHts(normalizedHts);

        if (details.availableRateTypes && details.availableRateTypes.length > 0) {
            // Set available tariff measures (already sorted by creation date from backend)
            setAvailableTariffMeasures(details.availableRateTypes);

            // Default to the first one (latest created)
            const defaultTariffMeasure = details.availableRateTypes[0];
            setSelectedTariffMeasure(defaultTariffMeasure);

            // Set quantity requirements based on the default selection
            setQuantityReqs({
                needsQuantity1: defaultTariffMeasure.needsQuantity1,
                needsQuantity2: defaultTariffMeasure.needsQuantity2,
                needsCustomsValue: defaultTariffMeasure.needsCustomsValue,
                quantity1Label: `Primary Quantity${details.quantity1Code ? ` (${details.quantity1Code})` : ""}`,
                quantity2Label: `Secondary Quantity${details.quantity2Code ? ` (${details.quantity2Code})` : ""}`,
                quantity1Unit: details.quantity1Code || "units",
                quantity2Unit: details.quantity2Code || "units",
                rateTypeInfo: getRateTypeDescription(defaultTariffMeasure.rateTypeCode),
            });
        } else {
            // No rate types found - allow customs value input for MPF calculation
            setAvailableTariffMeasures([]);
            setSelectedTariffMeasure(null);
            setQuantityReqs({
                needsQuantity1: false,
                needsQuantity2: false,
                needsCustomsValue: true, // Still need customs value for MPF calculation
                quantity1Label: "Primary Quantity",
                quantity2Label: "Secondary Quantity",
                quantity1Unit: "units",
                quantity2Unit: "units",
                rateTypeInfo:
                    "No tariff applied for this HTS code and trade route. Customs value is still required for MPF (Merchandise Processing Fee) calculation.",
            });
        }
    }, [htsDetailsQuery.data, importCountry, getRateTypeDescription]);

    useEffect(() => {
        if (htsDetailsQuery.isError && htsDetailsEnabled) {
            console.error("Failed to fetch HTS details:", htsDetailsQuery.error);
            const fallback = {
                htsCode,
                description: `Product classification for ${htsCode}`,
                quantity1Code: "KG",
                countryCode: importCountry,
            };
            setSelectedHts(fallback);

            // Use fallback function but override to ensure customs value is always shown
            const fallbackReqs = determineQuantityRequirementsFallback(fallback);
            setQuantityReqs({
                ...fallbackReqs,
                needsCustomsValue: true, // Always show customs value for MPF calculation
                rateTypeInfo:
                    "Unable to determine rate type - API unavailable. Please check your inputs. Customs value is still required for MPF calculation.",
            });
        }
    }, [
        htsDetailsQuery.isError,
        htsDetailsQuery.error,
        htsDetailsEnabled,
        htsCode,
        importCountry,
        determineQuantityRequirementsFallback,
    ]);

    const fillTestData = () => {
        // Clear HTS first to reset state
        setValue("htsCode", "");
        setSelectedHts(null);

        // Fill other fields first
        setValue("productName", "Coffee, not roasted, not decaffeinated");
        setValue("productDescription", "High quality arabica coffee beans");
        setValue("exportCountry", "BRA");
        setValue("importCountry", "USA");
        setValue("customsValue", "25000");

        // Set HTS code after a small delay to trigger animation
        setTimeout(() => {
            setValue("htsCode", "9011100");
        }, 500);
    };

    // Common styles
    const inputClasses = `w-full p-3 rounded-lg border text-sm transition-all duration-300 outline-none box-border focus:border-cyan-500 ${isDark
        ? "bg-gray-800 border-gray-600 text-white"
        : "bg-white border-gray-300 text-gray-900"
        }`;

    const labelClasses = `block text-sm font-medium mb-2 ${isDark ? "text-gray-200" : "text-gray-700"
        }`;

    const errorClasses = "text-red-500 text-xs mt-1";

    return (
        <div
            className={`rounded-lg border p-6 max-w-full box-border ${isDark ? "bg-gray-800 border-gray-600" : "bg-white border-gray-200"
                }`}
        >
            {/* Header */}
            <div className="flex items-center justify-between gap-3 mb-6 flex-wrap">
                <div className="flex items-center gap-3">
                    <div className="w-10 h-10 bg-cyan-500 rounded-lg flex items-center justify-center flex-shrink-0">
                        <Package className="w-5 h-5 text-white" />
                    </div>
                    <div>
                        <h2
                            className={`text-xl font-semibold m-0 ${isDark ? "text-white" : "text-gray-900"
                                }`}
                        >
                            Tariff Calculator
                        </h2>
                        <p
                            className={`text-sm m-0 ${isDark ? "text-gray-400" : "text-gray-500"
                                }`}
                        >
                            Smart form adapts based on your product classification
                        </p>
                    </div>
                </div>

                <button
                    type="button"
                    onClick={fillTestData}
                    className={`px-4 py-3 text-sm font-medium rounded-lg border cursor-pointer transition-all duration-300 flex-shrink-0 hover:opacity-80 ${isDark
                        ? "bg-gray-600 text-gray-200 border-gray-500"
                        : "bg-gray-100 text-gray-700 border-gray-300"
                        }`}
                >
                    Fill Test Data
                </button>
            </div>

            <form onSubmit={handleSubmit(handleFormSubmit)}>
                {/* Core Fields Section */}
                <div
                    className={`rounded-lg p-6 mb-6 border ${isDark
                        ? "bg-gray-900 border-gray-600"
                        : "bg-gray-50 border-gray-200"
                        }`}
                >
                    <h3
                        className={`text-base font-semibold mb-4 flex items-center gap-2 ${isDark ? "text-white" : "text-gray-900"
                            }`}
                    >
                        <MapPin className="w-4 h-4 text-cyan-500" />
                        Trade Route & Product
                    </h3>

                    {/* Countries Row */}
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-4 mb-6">
                        <CountrySelect
                            value={watchedValues.exportCountry || ""}
                            onChange={(value) => setValue("exportCountry", value)}
                            label="Export Country (From) *"
                            placeholder="Select origin..."
                            error={errors.exportCountry?.message}
                            countries="all"
                        />

                        <CountrySelect
                            value={watchedValues.importCountry || ""}
                            onChange={(value) => setValue("importCountry", value)}
                            label="Import Country (To) *"
                            placeholder="Select destination..."
                            error={errors.importCountry?.message}
                            countries="import-only"
                        />
                    </div>

                    {/* Product Name (Optional) */}
                    <div className="mb-6">
                        <label className={labelClasses}>
                            Product Name (Optional - helps with HTS suggestions)
                            {!importCountry && (
                                <span className="text-xs font-normal ml-2 text-amber-500">
                                    - Select import country first
                                </span>
                            )}
                        </label>
                        <input
                            {...register("productName")}
                            maxLength={50}
                            disabled={!importCountry}
                            className={`${inputClasses} ${errors.productName ? "border-red-500" : ""
                                } ${!importCountry ? "opacity-50 cursor-not-allowed" : ""}`}
                            placeholder={
                                !importCountry
                                    ? "Select import country first..."
                                    : "e.g., Wireless Bluetooth Headphones (max 50 chars)"
                            }
                        />
                        <div
                            className={`text-xs mt-1 ${isDark ? "text-gray-400" : "text-gray-500"
                                }`}
                        >
                            💡 Enter your product name to see matching HTS codes
                        </div>
                    </div>

                    {/* HTS Code */}
                    <div>
                        <label className={labelClasses}>
                            HTS Code *
                            {!importCountry && (
                                <span className="text-xs font-normal ml-2 text-amber-500">
                                    - Select import country first
                                </span>
                            )}
                        </label>
                        <HtsAutocomplete
                            value={htsCode}
                            onChange={(value) => setValue("htsCode", value)}
                            productName={watchedValues.productName || ""}
                            productDescription={watchedValues.productDescription || ""}
                            destinationCountry={importCountry}
                            placeholder={
                                !importCountry
                                    ? "Select import country first..."
                                    : "Enter HTS code or let us suggest based on your product..."
                            }
                            disabled={!importCountry}
                            error={errors.htsCode?.message}
                        />
                        {errors.htsCode && (
                            <p className={errorClasses}>{errors.htsCode.message}</p>
                        )}

                        {isLoadingHts && (
                            <div
                                className={`flex items-center gap-2 mt-2 text-xs ${isDark ? "text-gray-400" : "text-gray-500"
                                    }`}
                            >
                                <div className="w-3.5 h-3.5 border-2 border-current border-t-transparent rounded-full animate-spin" />
                                Loading product details...
                            </div>
                        )}
                    </div>

                    {/* Tariff Measure Selection Dropdown */}
                    {availableTariffMeasures.length > 1 && (
                        <div className="mt-6 mb-6">
                            <label className={labelClasses}>
                                Tariff Measure Selection
                                <span
                                    className={`text-xs font-normal ml-2 ${isDark ? "text-gray-400" : "text-gray-500"
                                        }`}
                                >
                                    - Choose between available tariff measures
                                </span>
                            </label>
                            <div className="relative">
                                <select
                                    value={selectedTariffMeasure?.tariffMeasureId || ""}
                                    onChange={(e) => {
                                        const selectedId = parseInt(e.target.value);
                                        const selected = availableTariffMeasures.find(
                                            (tm) => tm.tariffMeasureId === selectedId
                                        );
                                        if (selected) {
                                            handleTariffMeasureChange(selected);
                                        }
                                    }}
                                    className={`w-full p-3 rounded-lg border text-sm transition-all duration-300 outline-none box-border focus:border-cyan-500 appearance-none pr-10 ${isDark
                                        ? "bg-gray-800 border-gray-600 text-white"
                                        : "bg-white border-gray-300 text-gray-900"
                                        }`}
                                >
                                    {availableTariffMeasures.map((measure) => {
                                        const rateDesc = getRateTypeDescription(measure.rateTypeCode);
                                        const rateInfo = measure.adValRate
                                            ? `${measure.adValRate}%`
                                            : measure.specificRate
                                                ? `$${measure.specificRate}/unit`
                                                : measure.otherRate
                                                    ? `$${measure.otherRate}`
                                                    : "Rate varies";

                                        return (
                                            <option
                                                key={measure.tariffMeasureId}
                                                value={measure.tariffMeasureId}
                                            >
                                                {measure.agreementName} - {rateInfo} ({rateDesc.split(" -")[0]})
                                                {measure.createdBy && ` - Created by ${measure.createdBy}`}
                                            </option>
                                        );
                                    })}
                                </select>
                                <ChevronDown
                                    className={`absolute right-3 top-1/2 transform -translate-y-1/2 w-4 h-4 pointer-events-none ${isDark ? "text-gray-400" : "text-gray-500"
                                        }`}
                                />
                            </div>
                            <div
                                className={`text-xs mt-2 flex items-center gap-1.5 ${isDark ? "text-gray-400" : "text-gray-500"
                                    }`}
                            >
                                <Info className="w-3 h-3 flex-shrink-0" />
                                Multiple tariff measures available - latest created is selected by default
                            </div>
                        </div>
                    )}
                </div>

                {/* Dynamic Quantity Section - Shows only when HTS is selected */}
                {selectedHts && (
                    <div
                        key={selectedHts.htsCode} // Force re-render for animation
                        className={`rounded-lg p-6 mb-6 border animate-[slideDown_0.5s_ease-out] origin-top ${isDark
                            ? "bg-gray-900 border-gray-600"
                            : "bg-gray-50 border-gray-200"
                            }`}
                    >
                        <h3
                            className={`text-base font-semibold mb-2 flex items-center gap-2 ${isDark ? "text-white" : "text-gray-900"
                                }`}
                        >
                            <Scale className="w-4 h-4 text-cyan-500" />
                            Product Measurements
                        </h3>

                        {/* HTS Info */}
                        <div
                            className={`rounded-md p-3 mb-4 border ${isDark
                                ? "bg-gray-800 border-gray-600"
                                : "bg-white border-gray-200"
                                }`}
                        >
                            <div
                                className={`text-xs mb-1 ${isDark ? "text-gray-400" : "text-gray-500"
                                    }`}
                            >
                                Selected Classification:
                            </div>
                            <div
                                className={`text-sm font-semibold ${isDark ? "text-white" : "text-gray-900"
                                    }`}
                            >
                                {selectedHts.htsCode} - {selectedHts.description}
                            </div>

                            {quantityReqs.rateTypeInfo && (
                                <div
                                    className={`flex items-center gap-1.5 mt-2 p-2 rounded border ${isDark
                                        ? "bg-emerald-900 border-emerald-700"
                                        : "bg-emerald-50 border-emerald-400"
                                        }`}
                                >
                                    <Info className="w-3.5 h-3.5 text-emerald-500 flex-shrink-0" />
                                    <span
                                        className={`text-xs ${isDark ? "text-emerald-200" : "text-emerald-700"
                                            }`}
                                    >
                                        {quantityReqs.rateTypeInfo}
                                    </span>
                                </div>
                            )}
                        </div>

                        {/* Quantity Fields */}
                        {quantityReqs.needsQuantity1 || quantityReqs.needsQuantity2 ? (
                            <div
                                className={`grid gap-4 mb-6 ${quantityReqs.needsQuantity1 && quantityReqs.needsQuantity2
                                    ? "grid-cols-1 md:grid-cols-2"
                                    : "grid-cols-1"
                                    }`}
                            >
                                {quantityReqs.needsQuantity1 && (
                                    <div>
                                        <label className={labelClasses}>
                                            {quantityReqs.quantity1Label} *
                                        </label>
                                        <div className="relative">
                                            <Hash
                                                className={`absolute left-3 top-1/2 transform -translate-y-1/2 w-4 h-4 pointer-events-none ${isDark ? "text-gray-400" : "text-gray-500"
                                                    }`}
                                            />
                                            <input
                                                {...register("quantity")}
                                                type="number"
                                                step="0.01"
                                                min="0"
                                                className={`${inputClasses} pl-10 pr-12 ${errors.quantity ? "border-red-500" : ""
                                                    }`}
                                                placeholder="0.00"
                                            />
                                            <div
                                                className={`absolute right-3 top-1/2 transform -translate-y-1/2 text-xs font-semibold px-2 py-1 rounded ${isDark
                                                    ? "text-gray-400 bg-gray-600"
                                                    : "text-gray-500 bg-gray-100"
                                                    }`}
                                            >
                                                {quantityReqs.quantity1Unit}
                                            </div>
                                        </div>
                                        {errors.quantity && (
                                            <p className={errorClasses}>{errors.quantity.message}</p>
                                        )}
                                    </div>
                                )}

                                {quantityReqs.needsQuantity2 && (
                                    <div>
                                        <label className={labelClasses}>
                                            {quantityReqs.quantity2Label} *
                                        </label>
                                        <div className="relative">
                                            <Hash
                                                className={`absolute left-3 top-1/2 transform -translate-y-1/2 w-4 h-4 pointer-events-none ${isDark ? "text-gray-400" : "text-gray-500"
                                                    }`}
                                            />
                                            <input
                                                {...register("quantity2")}
                                                type="number"
                                                step="0.01"
                                                min="0"
                                                className={`${inputClasses} pl-10 pr-12 ${errors.quantity2 ? "border-red-500" : ""
                                                    }`}
                                                placeholder="0.00"
                                            />
                                            <div
                                                className={`absolute right-3 top-1/2 transform -translate-y-1/2 text-xs font-semibold px-2 py-1 rounded ${isDark
                                                    ? "text-gray-400 bg-gray-600"
                                                    : "text-gray-500 bg-gray-100"
                                                    }`}
                                            >
                                                {quantityReqs.quantity2Unit}
                                            </div>
                                        </div>
                                        {errors.quantity2 && (
                                            <p className={errorClasses}>{errors.quantity2.message}</p>
                                        )}
                                    </div>
                                )}
                            </div>
                        ) : quantityReqs.rateTypeInfo &&
                            quantityReqs.rateTypeInfo.includes("No rate types found") ? (
                            // Don't show the "No additional measurements needed" message when no rate types are found
                            <div className="mb-6" />
                        ) : (
                            <div
                                className={`flex items-center gap-2 p-4 rounded-md border mb-6 ${isDark
                                    ? "bg-gray-800 border-gray-600"
                                    : "bg-white border-gray-200"
                                    }`}
                            >
                                <CheckCircle className="w-5 h-5 text-emerald-500" />
                                <span
                                    className={`text-sm ${isDark ? "text-gray-300" : "text-gray-600"
                                        }`}
                                >
                                    No additional measurements needed for this product - duty
                                    calculated as percentage of value
                                </span>
                            </div>
                        )}

                        {/* Customs Value - Now in dynamic section */}
                        {quantityReqs.needsCustomsValue && (
                            <div className="mb-4">
                                <label className={labelClasses}>
                                    Customs Value (USD) *
                                    <span
                                        className={`text-xs font-normal ml-2 ${isDark ? "text-gray-400" : "text-gray-500"
                                            }`}
                                    >
                                        - Transaction value for duty & MPF calculation
                                    </span>
                                </label>
                                <div className="relative">
                                    <DollarSign
                                        className={`absolute left-3 top-1/2 transform -translate-y-1/2 w-4 h-4 pointer-events-none ${isDark ? "text-gray-400" : "text-gray-500"
                                            }`}
                                    />
                                    <input
                                        {...register("customsValue")}
                                        type="number"
                                        step="0.01"
                                        min="0"
                                        className={`${inputClasses} pl-10 ${errors.customsValue ? "border-red-500" : ""
                                            }`}
                                        placeholder="e.g., 25000.00"
                                    />
                                </div>
                                {errors.customsValue && (
                                    <p className={errorClasses}>{errors.customsValue.message}</p>
                                )}

                                {/* Helper text */}
                                <div
                                    className={`text-xs mt-2 flex items-center gap-1.5 ${isDark ? "text-gray-400" : "text-gray-500"
                                        }`}
                                >
                                    <Info className="w-3 h-3 flex-shrink-0" />
                                    Include the price paid plus shipping/insurance costs to the
                                    border
                                </div>
                            </div>
                        )}
                    </div>
                )}

                {/* Submit Button */}
                <button
                    type="submit"
                    disabled={isSubmitting || !selectedHts}
                    className={`w-full py-3.5 px-6 rounded-lg border-none text-sm font-semibold text-white transition-all duration-300 box-border flex items-center justify-center gap-2 ${isSubmitting || !selectedHts
                        ? "bg-gray-500 cursor-not-allowed"
                        : "bg-cyan-500 cursor-pointer hover:bg-cyan-600"
                        }`}
                >
                    {isSubmitting ? (
                        <>
                            <div className="w-4 h-4 border-2 border-current border-t-transparent rounded-full animate-spin" />
                            Calculating Tariff...
                        </>
                    ) : !selectedHts ? (
                        <>
                            <AlertCircle className="w-4 h-4" />
                            Select HTS Code to Continue
                        </>
                    ) : (
                        <>
                            <ArrowRight className="w-4 h-4" />
                            Continue to Shipping Details
                        </>
                    )}
                </button>
            </form>

            {/* CSS Animations */}
            <style jsx>{`
        @keyframes spin {
          to { transform: rotate(360deg); }
        }
        @keyframes slideDown {
          0% {
            opacity: 0;
            transform: translateY(-20px) scaleY(0.8);
            max-height: 0;
            overflow: hidden;
          }
          50% {
            opacity: 0.5;
            transform: translateY(-10px) scaleY(0.9);
          }
          100% {
            opacity: 1;
            transform: translateY(0) scaleY(1);
            max-height: 1000px;
          }
        }
        
        /* Ensure animation always triggers */
        div[style*="slideDown"] {
          animation-fill-mode: both;
          animation-timing-function: cubic-bezier(0.34, 1.56, 0.64, 1);
        }
      `}</style>
        </div>
    );
}
