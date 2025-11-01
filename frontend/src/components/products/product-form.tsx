"use client";

import React, { useState, useEffect, useId, useRef } from "react";
import { useTheme } from "next-themes";
import { useRouter } from "next/navigation";
import { useDebounce } from "@uidotdev/usehooks";
import type {
  Product,
  CreateProductRequest,
  UpdateProductRequest,
} from "@/lib/api-client";
import {
  useCreateProductMutation,
  useUpdateProductMutation,
  useHtsCodeLookupQuery,
  useCountriesQuery,
} from "@/lib/api-hooks";
import { CountrySelect } from "@/components/ui/country-select";
import { HtsAutocomplete } from "@/features/tariff-calculator/components/hts-autocomplete";
import {
  Package,
  Hash,
  DollarSign,
  Weight,
  Box,
  FileText,
  MapPin,
  CheckCircle,
  AlertCircle,
  ArrowLeft,
} from "lucide-react";
import Link from "next/link";

interface ProductFormProps {
  product?: Product;
  mode: "create" | "edit";
}

export function ProductForm({ product, mode }: ProductFormProps) {
  const router = useRouter();
  const [formData, setFormData] = useState({
    name: "",
    htsCode: "",
    importCountryIso3: "",
    exportCountryIso3: "",
    weightKg: "",
    volumeCubicMeters: "",
    goodsValue: "",
    notes: "",
  });

  // Theme support
  const { resolvedTheme } = useTheme();
  const [isClient, setIsClient] = useState(false);

  // Track previous import country to clear HTS when it changes
  const previousImportCountry = useRef<string | null>(null);

  useEffect(() => {
    setIsClient(true);
  }, []);

  const isDark = isClient ? resolvedTheme === "dark" : true;

  // Generate unique IDs for form elements
  const nameId = useId();
  const htsCodeId = useId();
  const weightId = useId();
  const volumeId = useId();
  const valueId = useId();
  const notesId = useId();

  // HTS code lookup to get database ID
  const debouncedHtsCode = useDebounce(formData.htsCode, 300);
  const {
    data: htsCodeData,
    isLoading: htsLoading,
    error: htsError,
  } = useHtsCodeLookupQuery(
    debouncedHtsCode || "",
    formData.importCountryId || "USA" // Default to USA if no import country selected
  );

  // Mutation hooks
  const createMutation = useCreateProductMutation({
    onSuccess: () => {
      // Navigate back to products page
      // The mutation already invalidates the cache, so the list will refresh
      router.push("/products");
      router.refresh(); // Force a refresh to ensure latest data
    },
    onError: (error) => {
      console.error("Failed to create product:", error);
      alert("Failed to create product");
    },
  });

  const updateMutation = useUpdateProductMutation({
    onSuccess: () => {
      // Navigate back to products page
      // The mutation already invalidates the cache, so the list will refresh
      router.push("/products");
      router.refresh(); // Force a refresh to ensure latest data
    },
    onError: (error) => {
      console.error("Failed to update product:", error);
      alert("Failed to update product");
    },
  });

  // Load data when component mounts or product changes
  useEffect(() => {
    if (product && mode === "edit") {
      setFormData({
        name: product.name || "",
        htsCode: product.htsCode.htsCode,
        importCountryId: product.importCountryIso3 || "",
        exportCountryId: product.exportCountryIso3 || "",
        weightKg: product.weightKg?.toString() || "",
        volumeCubicMeters: product.volumeCubicMeters?.toString() || "",
        goodsValue: product.goodsValue?.toString() || "",
        notes: product.notes || "",
      });
      // Initialize the previous country ref
      previousImportCountry.current = product.importCountryIso3 || "";
    }
  }, [product, mode]);

  // Clear HTS code when import country changes (to prevent stale suggestions)
  useEffect(() => {
    if (!formData.importCountryId) {
      return;
    }

    if (
      previousImportCountry.current &&
      previousImportCountry.current !== formData.importCountryId
    ) {
      // Clear HTS code when country actually changes
      setFormData((prev) => ({
        ...prev,
        htsCode: "",
      }));
    }

    previousImportCountry.current = formData.importCountryId;
  }, [formData.importCountryId]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();

    // Validate that we have the HTS code ID from lookup
    if (!htsCodeData?.id) {
      alert("Please enter a valid HTS code and wait for it to be looked up");
      return;
    }

    if (mode === "edit" && product?.id) {
      // Update existing product - all fields optional
      const updateData: UpdateProductRequest = {
        htsCodeId: htsCodeData.id,
        name: formData.name || undefined,
        importCountryIso3: formData.importCountryIso3 || null,
        exportCountryIso3: formData.exportCountryIso3 || null,
        weightKg: formData.weightKg ? parseFloat(formData.weightKg) : undefined,
        volumeCubicMeters: formData.volumeCubicMeters
          ? parseFloat(formData.volumeCubicMeters)
          : undefined,
        goodsValue: formData.goodsValue
          ? parseFloat(formData.goodsValue)
          : undefined,
        notes: formData.notes || undefined,
      };
      
      updateMutation.mutate({
        id: product.id,
        data: updateData,
      });
    } else {
      // Create new product - htsCodeId is required
      const createData: CreateProductRequest = {
        htsCodeId: htsCodeData.id,
        name: formData.name || undefined,
        importCountryIso3: formData.importCountryIso3 || null, 
        exportCountryIso3: formData.exportCountryIso3 || null,
        weightKg: formData.weightKg ? parseFloat(formData.weightKg) : undefined,
        volumeCubicMeters: formData.volumeCubicMeters
          ? parseFloat(formData.volumeCubicMeters)
          : undefined,
        goodsValue: formData.goodsValue
          ? parseFloat(formData.goodsValue)
          : undefined,
        notes: formData.notes || undefined,
      };
      createMutation.mutate(createData);
    }
  };

  const handleInputChange = (field: string, value: string) => {
    setFormData((prev) => ({
      ...prev,
      [field]: value,
    }));

    // Clear HTS code when import country changes
    if (field === "importCountryId") {
      setFormData((prev) => ({
        ...prev,
        htsCode: "",
        [field]: value,
      }));
    }
  };

  const canSubmit =
    htsCodeData?.id && !createMutation.isPending && !updateMutation.isPending;

  return (
    <div
      className={`min-h-screen transition-all duration-300 ${
        isDark ? "bg-gray-900" : "bg-white"
      }`}
    >
      {/* Header */}
      <div
        className={`border-b transition-colors ${
          isDark ? "border-gray-700 bg-gray-800" : "border-gray-200 bg-white"
        }`}
      >
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex items-center justify-between h-16">
            <div className="flex items-center space-x-4">
              <Link
                href="/products"
                className={`p-2 rounded-lg transition-colors hover:bg-opacity-80 ${
                  isDark
                    ? "text-gray-300 hover:bg-gray-700"
                    : "text-gray-600 hover:bg-gray-100"
                }`}
              >
                <ArrowLeft className="w-5 h-5" />
              </Link>
              <div>
                <h1
                  className={`text-2xl font-bold ${
                    isDark ? "text-white" : "text-gray-900"
                  }`}
                >
                  {mode === "edit" ? "Edit Product" : "Add New Product"}
                </h1>
                <p
                  className={`text-sm ${
                    isDark ? "text-gray-400" : "text-gray-500"
                  }`}
                >
                  {mode === "edit"
                    ? "Update product details"
                    : "Save product details for quick calculator access"}
                </p>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <form onSubmit={handleSubmit} className="space-y-6">
            {/* Product Identification */}
            <div
              className={`rounded-lg p-6 border ${
                isDark
                  ? "bg-gray-800 border-gray-700"
                  : "bg-white border-gray-200"
              }`}
            >
              <h3
                className={`text-base font-semibold mb-4 flex items-center gap-2 ${
                  isDark ? "text-white" : "text-gray-900"
                }`}
              >
                <Package className="w-4 h-4 text-cyan-500" />
                Product Identification
              </h3>

              <div className="space-y-4">
                {/* Import Country */}
                <div>
                  <CountrySelect
                    value={formData.importCountryId}
                    onChange={(value) =>
                      handleInputChange("importCountryId", value)
                    }
                    label="Import Country (Destination)"
                    placeholder="Select destination country..."
                    countries="import-only"
                  />
                  <div
                    className={`text-xs mt-1 ${
                      isDark ? "text-gray-400" : "text-gray-500"
                    }`}
                  >
                    Optional - Determines which HTS codes are available
                    (defaults to USA)
                  </div>
                </div>

                {/* Product Name */}
                <div>
                  <label
                    htmlFor={nameId}
                    className={`block text-sm font-medium mb-2 ${
                      isDark ? "text-gray-300" : "text-gray-700"
                    }`}
                  >
                    Product Name
                  </label>
                  <input
                    type="text"
                    id={nameId}
                    value={formData.name}
                    onChange={(e) => handleInputChange("name", e.target.value)}
                    placeholder="e.g., Electronic Components, Steel Products"
                    className={`block w-full px-3 py-2 border rounded-md shadow-sm focus:outline-none focus:ring-cyan-500 focus:border-cyan-500 transition-colors ${
                      isDark
                        ? "bg-gray-700 border-gray-600 text-white placeholder-gray-400"
                        : "bg-white border-gray-300 text-gray-900 placeholder-gray-500"
                    }`}
                  />
                  <div
                    className={`text-xs mt-1 ${
                      isDark ? "text-gray-400" : "text-gray-500"
                    }`}
                  >
                    Optional - Used for AI-powered HTS code suggestions
                  </div>
                </div>

                {/* HTS Code */}
                <div>
                  <label
                    htmlFor={htsCodeId}
                    className={`block text-sm font-medium mb-2 ${
                      isDark ? "text-gray-300" : "text-gray-700"
                    }`}
                  >
                    HTS Code *
                    {!formData.name && (
                      <span className="text-xs font-normal ml-2 text-amber-500">
                        - Enter product name first for AI suggestions
                      </span>
                    )}
                  </label>
                  <HtsAutocomplete
                    value={formData.htsCode}
                    onChange={(value) => handleInputChange("htsCode", value)}
                    productName={formData.name}
                    destinationCountry={formData.importCountryId || "USA"}
                    placeholder={
                      !formData.name
                        ? "Type HTS code directly or add product name for suggestions..."
                        : "Type to search HTS codes or enter directly..."
                    }
                  />

                  {/* Helper text for HTS code input */}
                  {!htsLoading &&
                    !htsCodeData &&
                    !htsError &&
                    formData.htsCode &&
                    formData.htsCode.length < 7 && (
                      <div
                        className={`mt-2 p-3 rounded border ${
                          isDark
                            ? "bg-blue-900 border-blue-700"
                            : "bg-blue-50 border-blue-400"
                        }`}
                      >
                        <div
                          className={`text-xs ${
                            isDark ? "text-blue-200" : "text-blue-700"
                          }`}
                        >
                          💡 HTS codes are typically 6-10 digits. Enter at least
                          7 digits for validation.
                        </div>
                      </div>
                    )}

                  {htsLoading && (
                    <div
                      className={`flex items-center gap-2 mt-2 text-xs ${
                        isDark ? "text-gray-400" : "text-gray-500"
                      }`}
                    >
                      <div className="w-3.5 h-3.5 border-2 border-current border-t-transparent rounded-full animate-spin" />
                      Validating HTS code against database...
                    </div>
                  )}

                  {htsError && (
                    <div
                      className={`mt-2 p-3 rounded border ${
                        isDark
                          ? "bg-red-900 border-red-700"
                          : "bg-red-50 border-red-400"
                      }`}
                    >
                      <div className="flex items-center gap-2">
                        <AlertCircle className="w-4 h-4 text-red-500" />
                        <div
                          className={`text-xs font-medium ${
                            isDark ? "text-red-200" : "text-red-700"
                          }`}
                        >
                          HTS Code Not Found
                        </div>
                      </div>
                      <div
                        className={`text-sm mt-1 ${
                          isDark ? "text-red-100" : "text-red-800"
                        }`}
                      >
                        No HTS code &ldquo;{formData.htsCode}&rdquo; found for{" "}
                        {formData.importCountryId || "USA"}. Please verify the
                        code or use AI suggestions by entering a product name.
                      </div>
                    </div>
                  )}

                  {htsCodeData && (
                    <div
                      className={`mt-2 p-3 rounded border ${
                        isDark
                          ? "bg-emerald-900 border-emerald-700"
                          : "bg-emerald-50 border-emerald-400"
                      }`}
                    >
                      <div className="flex items-center gap-2">
                        <CheckCircle className="w-4 h-4 text-emerald-500" />
                        <div
                          className={`text-xs font-medium ${
                            isDark ? "text-emerald-200" : "text-emerald-700"
                          }`}
                        >
                          ✓ Valid HTS Code
                        </div>
                      </div>
                      <div
                        className={`text-sm mt-1 ${
                          isDark ? "text-emerald-100" : "text-emerald-800"
                        }`}
                      >
                        {htsCodeData.htsCode} - {htsCodeData.briefDescription}
                      </div>
                    </div>
                  )}
                </div>

                {/* Export Country */}
                <div>
                  <CountrySelect
                    value={formData.exportCountryId}
                    onChange={(value) =>
                      handleInputChange("exportCountryId", value)
                    }
                    label="Export Country (Origin)"
                    placeholder="Select origin country..."
                    countries="all"
                  />
                  <div
                    className={`text-xs mt-1 ${
                      isDark ? "text-gray-400" : "text-gray-500"
                    }`}
                  >
                    Optional - Where the product will be exported from
                  </div>
                </div>
              </div>
            </div>

            {/* Product Specifications */}
            <div
              className={`rounded-lg p-6 border ${
                isDark
                  ? "bg-gray-800 border-gray-700"
                  : "bg-white border-gray-200"
              }`}
            >
              <h3
                className={`text-base font-semibold mb-4 flex items-center gap-2 ${
                  isDark ? "text-white" : "text-gray-900"
                }`}
              >
                <Hash className="w-4 h-4 text-cyan-500" />
                Product Specifications
              </h3>

              <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                {/* Weight */}
                <div>
                  <label
                    htmlFor={weightId}
                    className={`block text-sm font-medium mb-2 ${
                      isDark ? "text-gray-300" : "text-gray-700"
                    }`}
                  >
                    Weight (kg)
                  </label>
                  <div className="relative">
                    <Weight
                      className={`absolute left-3 top-1/2 transform -translate-y-1/2 w-4 h-4 pointer-events-none ${
                        isDark ? "text-gray-400" : "text-gray-500"
                      }`}
                    />
                    <input
                      type="number"
                      id={weightId}
                      step="0.01"
                      min="0"
                      value={formData.weightKg}
                      onChange={(e) =>
                        handleInputChange("weightKg", e.target.value)
                      }
                      className={`block w-full pl-10 pr-3 py-2 border rounded-md shadow-sm focus:outline-none focus:ring-cyan-500 focus:border-cyan-500 transition-colors ${
                        isDark
                          ? "bg-gray-700 border-gray-600 text-white placeholder-gray-400"
                          : "bg-white border-gray-300 text-gray-900 placeholder-gray-500"
                      }`}
                      placeholder="0.00"
                    />
                  </div>
                </div>

                {/* Volume */}
                <div>
                  <label
                    htmlFor={volumeId}
                    className={`block text-sm font-medium mb-2 ${
                      isDark ? "text-gray-300" : "text-gray-700"
                    }`}
                  >
                    Volume (m³)
                  </label>
                  <div className="relative">
                    <Box
                      className={`absolute left-3 top-1/2 transform -translate-y-1/2 w-4 h-4 pointer-events-none ${
                        isDark ? "text-gray-400" : "text-gray-500"
                      }`}
                    />
                    <input
                      type="number"
                      id={volumeId}
                      step="0.01"
                      min="0"
                      value={formData.volumeCubicMeters}
                      onChange={(e) =>
                        handleInputChange("volumeCubicMeters", e.target.value)
                      }
                      className={`block w-full pl-10 pr-3 py-2 border rounded-md shadow-sm focus:outline-none focus:ring-cyan-500 focus:border-cyan-500 transition-colors ${
                        isDark
                          ? "bg-gray-700 border-gray-600 text-white placeholder-gray-400"
                          : "bg-white border-gray-300 text-gray-900 placeholder-gray-500"
                      }`}
                      placeholder="0.00"
                    />
                  </div>
                </div>

                {/* Goods Value */}
                <div>
                  <label
                    htmlFor={valueId}
                    className={`block text-sm font-medium mb-2 ${
                      isDark ? "text-gray-300" : "text-gray-700"
                    }`}
                  >
                    Goods Value (USD)
                  </label>
                  <div className="relative">
                    <DollarSign
                      className={`absolute left-3 top-1/2 transform -translate-y-1/2 w-4 h-4 pointer-events-none ${
                        isDark ? "text-gray-400" : "text-gray-500"
                      }`}
                    />
                    <input
                      type="number"
                      id={valueId}
                      step="0.01"
                      min="0"
                      value={formData.goodsValue}
                      onChange={(e) =>
                        handleInputChange("goodsValue", e.target.value)
                      }
                      className={`block w-full pl-10 pr-3 py-2 border rounded-md shadow-sm focus:outline-none focus:ring-cyan-500 focus:border-cyan-500 transition-colors ${
                        isDark
                          ? "bg-gray-700 border-gray-600 text-white placeholder-gray-400"
                          : "bg-white border-gray-300 text-gray-900 placeholder-gray-500"
                      }`}
                      placeholder="0.00"
                    />
                  </div>
                </div>
              </div>

              <div
                className={`text-xs mt-3 ${
                  isDark ? "text-gray-400" : "text-gray-500"
                }`}
              >
                All specifications are optional and can be updated later
              </div>
            </div>

            {/* Additional Notes */}
            <div
              className={`rounded-lg p-6 border ${
                isDark
                  ? "bg-gray-800 border-gray-700"
                  : "bg-white border-gray-200"
              }`}
            >
              <h3
                className={`text-base font-semibold mb-4 flex items-center gap-2 ${
                  isDark ? "text-white" : "text-gray-900"
                }`}
              >
                <FileText className="w-4 h-4 text-cyan-500" />
                Additional Notes
              </h3>

              <div>
                <label
                  htmlFor={notesId}
                  className={`block text-sm font-medium mb-2 ${
                    isDark ? "text-gray-300" : "text-gray-700"
                  }`}
                >
                  Notes
                </label>
                <textarea
                  id={notesId}
                  rows={4}
                  value={formData.notes}
                  onChange={(e) => handleInputChange("notes", e.target.value)}
                  placeholder="Add any additional notes or descriptions about this product..."
                  className={`block w-full px-3 py-2 border rounded-md shadow-sm focus:outline-none focus:ring-cyan-500 focus:border-cyan-500 transition-colors ${
                    isDark
                      ? "bg-gray-700 border-gray-600 text-white placeholder-gray-400"
                      : "bg-white border-gray-300 text-gray-900 placeholder-gray-500"
                  }`}
                />
              </div>
            </div>

            {/* Form Actions */}
            <div className="flex justify-end gap-3 pt-6">
              <Link
                href="/products"
                className={`px-4 py-2 text-sm font-medium border rounded-md focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-cyan-500 transition-colors ${
                  isDark
                    ? "bg-gray-700 text-white border-gray-600 hover:bg-gray-600"
                    : "bg-white text-gray-700 border-gray-300 hover:bg-gray-50"
                }`}
              >
                Cancel
              </Link>
              <button
                type="submit"
                disabled={!canSubmit}
                className={`px-4 py-2 text-sm font-medium text-white border border-transparent rounded-md focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-cyan-500 transition-colors flex items-center gap-2 ${
                  canSubmit
                    ? "bg-cyan-600 hover:bg-cyan-700 cursor-pointer"
                    : "bg-gray-500 cursor-not-allowed"
                }`}
              >
                {createMutation.isPending || updateMutation.isPending ? (
                  <>
                    <div className="w-4 h-4 border-2 border-current border-t-transparent rounded-full animate-spin" />
                    Saving...
                  </>
                ) : !htsCodeData?.id ? (
                  <>
                    <AlertCircle className="w-4 h-4" />
                    Enter valid HTS code
                  </>
                ) : (
                  <>
                    <CheckCircle className="w-4 h-4" />
                    {mode === "edit" ? "Update Product" : "Create Product"}
                  </>
                )}
              </button>
            </div>
          </form>
      </div>
    </div>
  );
}
