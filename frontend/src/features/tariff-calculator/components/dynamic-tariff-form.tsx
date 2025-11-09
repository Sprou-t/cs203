"use client";

import { useForm, useWatch } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { useState, useEffect, useCallback, useRef, useMemo } from "react";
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
    BadgeCheck,
} from "lucide-react";
import { HtsAutocomplete } from "./hts-autocomplete";
import { CountrySelect } from "@/components/ui/country-select";
import { ProductSelector } from "./product-selector";
import { useHtsDetailsQuery } from "@/lib/api-hooks";
import { HtsDetailsRequest, RateTypeDetails, Product } from "@/lib/api-client";
import { mapProductToFormData } from "../utils/product-mapper";
import { z } from "zod";
import InteractiveGlobe from "./interactive-globe-wrapper";
import { COUNTRY_COORDINATES } from "@/lib/country-coordinates";
import { normalizeAgreementName } from "@/lib/agreement-normalizer";

const YEAR_OPTIONS = Array.from({ length: 2025 - 1989 + 1 }, (_, idx) => (2025 - idx).toString());

// Enhanced schema for dynamic form
const dynamicTariffSchema = z.object({
    // Core required fields
    importCountry: z.string().min(1, "Import country is required"),
    exportCountry: z.string().optional(),
    htsCode: z.string().min(1, "HTS code is required"),
    customsValue: z.string().optional(), // Made optional - conditionally validated
    tariffYear: z
        .string()
        .optional()
        .refine((value) => !value || /^\d{4}$/.test(value), {
            message: "Select a valid year",
        }),

    // Dynamic quantity fields (optional, shown based on HTS requirements)
    quantity: z
        .string()
        .regex(/^[\d,.]*$/, "Enter a valid number")
        .optional(),
    quantity2: z
        .string()
        .regex(/^[\d,.]*$/, "Enter a valid number")
        .optional(),

    // Optional fields for better HTS suggestions (with length limits for performance)
    productName: z
        .string()
        .max(50, "Product name too long (max 50 characters)")
        .optional(),
    productDescription: z
        .string()
        .max(200, "Product description too long (max 200 characters)")
        .optional(),
    volumeCubicMeters: z.string().optional(),
    weightKg: z.string().optional(),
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
    const [isClient, setIsClient] = useState(false);
    useEffect(() => {
        setIsClient(true);
    }, []);
    const isDark = isClient ? resolvedTheme === "dark" : true;
    const [selectedHts, setSelectedHts] = useState<HtsCodeDetails | null>(null);
    const [availableTariffMeasures, setAvailableTariffMeasures] = useState<
        RateTypeDetails[]
    >([]);
    const [selectedTariffMeasure, setSelectedTariffMeasure] =
        useState<RateTypeDetails | null>(null);
    const [quantityReqs, setQuantityReqs] = useState<QuantityRequirement>(() => ({
        ...DEFAULT_QUANTITY_REQUIREMENTS,
    }));
    const [selectedProduct, setSelectedProduct] = useState<Product | null>(null);
    const [availableYears, setAvailableYears] = useState<string[]>([]);
    const [isYearMenuOpen, setIsYearMenuOpen] = useState(false);

    const {
        register,
        handleSubmit,
        formState: { errors, isSubmitting },
        setValue,
        watch,
        setError,
        clearErrors,
        control,
        reset,
    } = useForm<DynamicTariffForm>({
        resolver: zodResolver(dynamicTariffSchema),
        defaultValues: {
            ...initialData,
            tariffYear: initialData?.tariffYear ?? "",
        },
    });
    const watchedValues = useWatch({ control });
    const htsCode = watchedValues.htsCode || "";
    const importCountry = watchedValues.importCountry || "";
    const exportCountry = watchedValues.exportCountry || "";
    const selectedYear = watchedValues.tariffYear || "";
    const defaultTariffYearValue = initialData?.tariffYear ?? "";
    const resetTariffYearToDefault = useCallback(() => {
        setValue("tariffYear", defaultTariffYearValue, { shouldDirty: false });
    }, [defaultTariffYearValue, setValue]);

    const previousProductName = useRef<string | null>(null);
    const isProductAutoFilled = useRef(false);

    // Clear HTS code when product name changes after auto-fill
    // This allows fresh HTS suggestions when user edits the product name
    useEffect(() => {
        const currentProductName = watchedValues.productName || "";

        // If we have a selected product and user starts editing the name
        if (selectedProduct && isProductAutoFilled.current) {
            if (
                previousProductName.current !== null &&
                previousProductName.current !== currentProductName
            ) {
                // User is manually editing - clear the saved product selection and HTS
                setSelectedProduct(null);
                setValue("htsCode", "");
                setSelectedHts(null);
                isProductAutoFilled.current = false;
            }
        }

        previousProductName.current = currentProductName;
    }, [watchedValues.productName, selectedProduct, setValue]);

    const htsDetailsEnabled = Boolean(
        htsCode && htsCode.length >= 7 && importCountry,
    );

    // Note: When exportCountry is empty, we fallback to importCountry for the API call,
    // but the useEffect below will detect the empty exportCountry and use conservative
    // quantity logic based on HTS codes instead of specific tariff measures
    const htsDetailsRequest: HtsDetailsRequest = {
        htsCode,
        importCountryCode: importCountry,
        exportCountryCode: exportCountry || importCountry,
        year: selectedYear ? Number(selectedYear) : undefined,
    };

    const htsDetailsQuery = useHtsDetailsQuery(htsDetailsRequest, {
        enabled: htsDetailsEnabled,
        queryKey: [
            "hts-details",
            htsCode,
            importCountry,
            exportCountry || importCountry,
        ],
    });

    const isLoadingHts = htsDetailsQuery.isFetching;

    useEffect(() => {
        if (!importCountry && isYearMenuOpen) {
            setIsYearMenuOpen(false);
        }
    }, [importCountry, isYearMenuOpen]);

    useEffect(() => {
        if (!isYearMenuOpen) {
            return;
        }
        const handler = (event: MouseEvent) => {
            const target = event.target as HTMLElement;
            if (!target.closest("[data-year-dropdown]")) {
                setIsYearMenuOpen(false);
            }
        };
        document.addEventListener("mousedown", handler);
        return () => {
            document.removeEventListener("mousedown", handler);
        };
    }, [isYearMenuOpen]);

    // Helper to format quantity unit codes for display
    const formatQuantityUnit = (code: string | null | undefined): string => {
        if (!code) return "units";
        const upperCode = code.toUpperCase().trim();
        // "NO" means "number" - make it more user-friendly
        if (upperCode === "NO") return "units";
        // "NA" means "not available" - use generic label
        if (upperCode === "NA") return "units";
        // Most other codes are self-explanatory (KG, L, M, etc.)
        return code;
    };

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

    const handleYearSelect = useCallback((year: string) => {
        setValue("tariffYear", year, { shouldDirty: true });
        setSelectedTariffMeasure(null);
        setAvailableTariffMeasures([]);
        setQuantityReqs({ ...DEFAULT_QUANTITY_REQUIREMENTS });
        setIsYearMenuOpen(false);
    }, [setValue]);

    // Handle saved product selection
    const handleProductSelect = useCallback((product: Product | null) => {
        setSelectedProduct(product);

        if (product) {
            // Map product data to form and reset the form with it
            const formData = mapProductToFormData(product);
            const preservedImportCountry =
                watchedValues.importCountry && watchedValues.importCountry.trim().length > 0
                    ? watchedValues.importCountry
                    : formData.importCountry || "";
            const preservedTariffYear =
                watchedValues.tariffYear && watchedValues.tariffYear.trim().length > 0
                    ? watchedValues.tariffYear
                    : defaultTariffYearValue;
            const nextProductName =
                formData.productName && formData.productName.trim().length > 0
                    ? formData.productName
                    : watchedValues.productName || "";
            const mergedFormData = {
                ...formData,
                importCountry: preservedImportCountry,
                tariffYear: preservedTariffYear,
                productName: nextProductName,
            };
            reset(mergedFormData);
            setValue("productName", nextProductName, { shouldDirty: false });
            setValue("volumeCubicMeters", formData.volumeCubicMeters ?? "", { shouldDirty: false });
            setValue("weightKg", formData.weightKg ?? "", { shouldDirty: false });
            setValue("tariffYear", preservedTariffYear, { shouldDirty: false });

            // Mark as auto-filled and store the initial name
            isProductAutoFilled.current = true;
            previousProductName.current = nextProductName;

            // Clear selected HTS to allow fresh lookup if user edits
            setSelectedHts(null);
        } else {
            // Clear the form when product is deselected
            reset({});
            setSelectedHts(null);
            isProductAutoFilled.current = false;
            previousProductName.current = null;
        }
    }, [reset, setSelectedHts, setValue, watchedValues.importCountry]);

    // Handle tariff measure selection change
    const handleTariffMeasureChange = useCallback(
        (tariffMeasure: RateTypeDetails) => {
            setSelectedTariffMeasure(tariffMeasure);

            // Update quantity requirements based on the selected tariff measure
            setQuantityReqs({
                needsQuantity1: tariffMeasure.needsQuantity1,
                needsQuantity2: tariffMeasure.needsQuantity2,
                needsCustomsValue: tariffMeasure.needsCustomsValue,
                quantity1Label: `Primary Quantity${selectedHts?.quantity1Code ? ` (${formatQuantityUnit(selectedHts.quantity1Code)})` : ""}`,
                quantity2Label: `Secondary Quantity${selectedHts?.quantity2Code ? ` (${formatQuantityUnit(selectedHts.quantity2Code)})` : ""}`,
                quantity1Unit: formatQuantityUnit(selectedHts?.quantity1Code),
                quantity2Unit: formatQuantityUnit(selectedHts?.quantity2Code),
                rateTypeInfo: getRateTypeDescription(tariffMeasure.rateTypeCode),
            });
        },
        [selectedHts, getRateTypeDescription],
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
                quantity1Label: `Primary Quantity${hts.quantity1Code ? ` (${formatQuantityUnit(hts.quantity1Code)})` : ""}`,
                quantity2Label: `Secondary Quantity${hts.quantity2Code ? ` (${formatQuantityUnit(hts.quantity2Code)})` : ""}`,
                quantity1Unit: formatQuantityUnit(hts.quantity1Code),
                quantity2Unit: formatQuantityUnit(hts.quantity2Code),
                rateTypeInfo:
                    "Unable to determine rate type - API unavailable. Please check your inputs.",
            };
        },
        [],
    );

    const determineQuantityRequirements = useCallback(
        (hts: HtsCodeDetails | null, selectedTariff: RateTypeDetails | null): QuantityRequirement => {
            if (!hts || !selectedTariff) {
                return {
                    ...DEFAULT_QUANTITY_REQUIREMENTS,
                    needsCustomsValue: true,
                    quantity1Label: "Primary Quantity",
                    quantity2Label: "Secondary Quantity",
                    quantity1Unit: "units",
                    quantity2Unit: "units",
                    rateTypeInfo: "Provide shipment details",
                }
            }

            const quantity1Unit = formatQuantityUnit(hts.quantity1Code)
            const quantity2Unit = formatQuantityUnit(hts.quantity2Code)

            return {
                needsQuantity1: selectedTariff.needsQuantity1,
                needsQuantity2: selectedTariff.needsQuantity2,
                needsCustomsValue: selectedTariff.needsCustomsValue,
                quantity1Label: `Primary Quantity${hts.quantity1Code ? ` (${quantity1Unit})` : ""}`,
                quantity2Label: `Secondary Quantity${hts.quantity2Code ? ` (${quantity2Unit})` : ""}`,
                quantity1Unit,
                quantity2Unit,
                rateTypeInfo: getRateTypeDescription(selectedTariff.rateTypeCode),
            }
        }, [getRateTypeDescription])

    const handleFormSubmit = (data: DynamicTariffForm) => {
        clearErrors()

        if (quantityReqs.needsCustomsValue && (!data.customsValue || data.customsValue.trim() === "")) {
            setError("customsValue", {
                type: "manual",
                message: "Customs value is required for duty and MPF calculation",
            })
            return
        }

        if (quantityReqs.needsQuantity1 && (!data.quantity || data.quantity.trim() === "")) {
            setError("quantity", {
                type: "manual",
                message: `${quantityReqs.quantity1Label} is required`,
            })
            return
        }

        if (quantityReqs.needsQuantity2 && (!data.quantity2 || data.quantity2.trim() === "")) {
            setError("quantity2", {
                type: "manual",
                message: `${quantityReqs.quantity2Label} is required`,
            })
            return
        }

        onSubmit(data)
    }

    useEffect(() => {
        if (!htsDetailsEnabled) {
            setSelectedHts(null);
            setAvailableTariffMeasures([]);
            setSelectedTariffMeasure(null);
            setQuantityReqs({ ...DEFAULT_QUANTITY_REQUIREMENTS });
            setAvailableYears([]);
            resetTariffYearToDefault();
            setIsYearMenuOpen(false);
        }
    }, [htsDetailsEnabled, resetTariffYearToDefault]);

    useEffect(() => {
        const details = htsDetailsQuery.data;
        if (!details) {
            return;
        }

        console.log("htsDetailsQuery", details);

        const yearsFromResponse = (details.availableYears ?? []).map((year) => year.toString());
        const mergedYears = yearsFromResponse.length
            ? Array.from(new Set([...yearsFromResponse, ...YEAR_OPTIONS])).sort((a, b) => Number(b) - Number(a))
            : YEAR_OPTIONS;
        setAvailableYears(mergedYears);

        const responseSelectedYear = details.selectedYear ??
            (yearsFromResponse.length ? Number(yearsFromResponse[0]) : undefined);

        if (selectedYear && !mergedYears.includes(selectedYear)) {
            setValue("tariffYear", "", { shouldDirty: false });
        }

        const normalizedHts = {
            htsCode: details.htsCode,
            description: details.briefDescription,
            quantity1Code: details.quantity1Code,
            quantity2Code: details.quantity2Code,
            countryCode: importCountry,
        };
        setSelectedHts(normalizedHts);

        // Helper to check if quantity code exists (NULL/empty means no quantity needed)
        // Note: "NO" is a valid unit code meaning "number", not a skip indicator
        const hasQuantityCode = (code: string | null | undefined): boolean => {
            return !!code && code.trim() !== "";
        };

        // NEW LOGIC: If no export country selected, be conservative for multi-scenario planning
        if (!exportCountry || exportCountry.trim() === "") {
            // Show quantity fields if HTS has quantity codes defined (including "NO" = number)
            const needsQ1 = hasQuantityCode(details.quantity1Code);
            const needsQ2 = hasQuantityCode(details.quantity2Code);

            setAvailableTariffMeasures([]);
            setSelectedTariffMeasure(null);
            setQuantityReqs({
                needsQuantity1: needsQ1,
                needsQuantity2: needsQ2,
                needsCustomsValue: true, // Always need customs value
                quantity1Label: `Primary Quantity${details.quantity1Code ? ` (${formatQuantityUnit(details.quantity1Code)})` : ""}`,
                quantity2Label: `Secondary Quantity${details.quantity2Code ? ` (${formatQuantityUnit(details.quantity2Code)})` : ""}`,
                quantity1Unit: formatQuantityUnit(details.quantity1Code),
                quantity2Unit: formatQuantityUnit(details.quantity2Code),
                rateTypeInfo:
                    needsQ1 || needsQ2
                        ? "Different export countries may require different quantities. Providing all measurements ensures accurate calculations when comparing multiple trade routes."
                        : "Customs value is required for duty and fee calculations across all trade routes.",
            });
            return;
        }

        // Existing logic for when export country IS specified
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
                quantity1Label: `Primary Quantity${details.quantity1Code ? ` (${formatQuantityUnit(details.quantity1Code)})` : ""}`,
                quantity2Label: `Secondary Quantity${details.quantity2Code ? ` (${formatQuantityUnit(details.quantity2Code)})` : ""}`,
                quantity1Unit: formatQuantityUnit(details.quantity1Code),
                quantity2Unit: formatQuantityUnit(details.quantity2Code),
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
    }, [
        htsDetailsQuery.data,
        importCountry,
        exportCountry,
        getRateTypeDescription,
        selectedYear,
        setValue,
    ]);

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
        setValue("importCountry", "USA");
        setValue("customsValue", "4000");
        setValue("quantity", "200");

        // Set HTS code after a small delay to trigger animation
        setTimeout(() => {
            setValue("htsCode", "8071910");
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

    const htsLabel = selectedHts
        ? `${selectedHts.htsCode} - ${selectedHts.description}`
        : htsCode
            ? `${htsCode} - Classification unavailable`
            : "Select an HTS code";

    const isFallbackQuantity = selectedTariffMeasure === null || !selectedTariffMeasure.rateTypeCode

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
                <input type="hidden" {...register("volumeCubicMeters")} />
                <input type="hidden" {...register("weightKg")} />
                {/* Product Selector - Quick Start */}
                <ProductSelector
                    selectedProduct={selectedProduct}
                    onSelect={handleProductSelect}
                />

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

                    {/* Interactive Globe Section */}
                    <div className="mb-6">
                        <h3 className={`text-lg font-semibold mb-3 ${isDark ? "text-gray-200" : "text-gray-800"}`}>
                            Select Country Visually
                        </h3>
                        <InteractiveGlobe
                            onCountrySelect={(countryCode) => {
                                setValue("importCountry", countryCode);
                            }}
                            selectedCountry={importCountry}
                            availableCountries={COUNTRY_COORDINATES}
                            mode="import"
                            exportCountry={exportCountry}
                            onExportCountrySelect={(countryCode) => {
                                setValue("exportCountry", countryCode);
                            }}
                        />
                    </div>

                    {/* Import Country */}
                    <div className="mb-6">
                        <CountrySelect
                            value={watchedValues.importCountry || ""}
                            onChange={(value) => {
                                setValue("importCountry", value);
                                if (watchedValues.exportCountry === value) {
                                    setValue("exportCountry", "");
                                }
                            }}
                            label="Import Country (To) *"
                            placeholder="Select destination..."
                            error={errors.importCountry?.message}
                            countries="import-only"
                        />
                    </div>

                    {/* Export Country */}
                    <div className="mb-6">
                        <CountrySelect
                            value={watchedValues.exportCountry || ""}
                            onChange={(value) => setValue("exportCountry", value)}
                            label="Export Country (From)"
                            placeholder="Select origin (optional)..."
                            error={errors.exportCountry?.message}
                            countries="all"
                            className={!importCountry ? "opacity-50" : ""}
                            disabled={!importCountry}
                            excludeValues={importCountry ? [importCountry] : undefined}
                        />
                    </div>

                    {/* Tariff Year */}
                    <div className="mt-6 mb-3" data-year-dropdown>
                        <label className={labelClasses}>
                            Tariff Year
                            {!importCountry && (
                                <span className="text-xs font-normal ml-2 text-amber-500">
                                    - Select import country first
                                </span>
                            )}
                        </label>
                        <div className="relative">
                            <button
                                type="button"
                                disabled={!importCountry}
                                onClick={() => {
                                    if (!importCountry) return;
                                    setIsYearMenuOpen((prev) => !prev);
                                }}
                                className={`w-full p-3 rounded-lg border text-sm transition-all duration-300 outline-none box-border flex items-center justify-between gap-2 focus:border-cyan-500 ${isDark
                                        ? "bg-gray-800 border-gray-600 text-white"
                                        : "bg-white border-gray-300 text-gray-900"
                                    } ${!importCountry ? "cursor-not-allowed opacity-50" : "cursor-pointer"}`}
                            >
                                <span className={`${selectedYear ? "text-inherit" : isDark ? "text-gray-400" : "text-gray-500"}`}>
                                    {selectedYear || "Select tariff year..."}
                                </span>
                                <ChevronDown className="w-4 h-4" />
                            </button>
                            {isYearMenuOpen && (
                                <ul
                                    className={`absolute z-30 mt-2 w-full max-h-48 overflow-y-auto rounded-lg border shadow-lg py-1 ${isDark
                                            ? "bg-gray-900 border-gray-700"
                                            : "bg-white border-gray-200"
                                        }`}
                                >
                                    {(availableYears.length > 0 ? availableYears : YEAR_OPTIONS).map((year) => {
                                        const isActive = year === selectedYear;
                                        return (
                                            <li key={year}>
                                                <button
                                                    type="button"
                                                    onClick={() => handleYearSelect(year)}
                                                    className={`w-full text-left px-3 py-2 text-sm transition-colors ${isActive
                                                            ? isDark
                                                                ? "bg-cyan-700 text-white"
                                                                : "bg-cyan-100 text-cyan-800"
                                                            : isDark
                                                                ? "text-gray-200 hover:bg-gray-800"
                                                                : "text-gray-700 hover:bg-gray-100"
                                                        }`}
                                                >
                                                    {year}
                                                </button>
                                            </li>
                                        );
                                    })}
                                </ul>
                            )}
                        </div>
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
                            {selectedProduct && (
                                <span className="text-xs font-normal ml-2 text-cyan-500">
                                    - From saved product (edit to get new suggestions)
                                </span>
                            )}
                        </label>
                        <input
                            {...register("productName")}
                            maxLength={50}
                            disabled={!importCountry}
                            className={`${inputClasses} ${errors.productName ? "border-red-500" : ""
                                } ${!importCountry ? "opacity-50 cursor-not-allowed" : ""} ${selectedProduct ? "border-cyan-500" : ""
                                }`}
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
                            {selectedProduct ? (
                                "✏️ Edit the product name to trigger new HTS code suggestions"
                            ) : (
                                "💡 Enter your product name to see matching HTS codes"
                            )}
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
                            <div className="text-sm font-semibold mb-2">
                                Selected Classification:
                            </div>
                            <div className="text-sm text-cyan-500 mb-3">
                                {htsLabel}
                            </div>

                            {selectedTariffMeasure && selectedTariffMeasure.agreementName && (() => {
                                const safeAgreement = normalizeAgreementName({
                                    agreement: selectedTariffMeasure.agreementName,
                                    importCountry: watchedValues.importCountry,
                                });

                                return safeAgreement ? (
                                    <div
                                        className={`inline-flex items-center gap-2 px-3 py-2 rounded-md text-xs font-medium mb-3 border ${isDark
                                                ? "bg-cyan-950/60 border-cyan-700 text-cyan-200"
                                                : "bg-cyan-50 border-cyan-200 text-cyan-700"
                                            }`}
                                    >
                                        <BadgeCheck className="w-3.5 h-3.5" />
                                        <span>{safeAgreement}</span>
                                    </div>
                                ) : null;
                            })()}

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
                                                defaultValue="0"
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
