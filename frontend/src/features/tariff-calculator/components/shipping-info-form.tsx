"use client";

import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import {
  ShippingInfoForm,
  shippingInfoSchema,
} from "../schema/calculator-schema";
import { Globe, Truck, Plane, Ship } from "lucide-react";
import { useTheme } from "next-themes";
import { useEffect, useState, useMemo } from "react";
import { set } from "zod";

interface ShippingInfoFormProps {
  onSubmit: (data: ShippingInfoForm) => void;
  onBack: () => void;
  initialData?: Partial<ShippingInfoForm>;
}

export function ShippingInfoFormComponent({
  onSubmit,
  onBack,
  initialData,
}: ShippingInfoFormProps) {
  const { resolvedTheme } = useTheme();
  const [isClient, setIsClient] = useState(false);

  useEffect(() => {
    setIsClient(true);
  }, []);

  const isDark = isClient ? resolvedTheme === "dark" : true;

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
    setValue,
    watch,
  } = useForm<ShippingInfoForm>({
    resolver: zodResolver(shippingInfoSchema),
    defaultValues: initialData || { shippingMethod: "sea" },
  });

  const selectedShippingMethod = useMemo(() => watch("shippingMethod"), [watch]);

  const shippingMethods = [
    {
      value: "sea",
      label: "Sea Freight",
      icon: Ship,
      description: "Economical for large shipments",
    },
    {
      value: "air",
      label: "Air Freight",
      icon: Plane,
      description: "Fast delivery option",
    },
    {
      value: "land",
      label: "Land Transport",
      icon: Truck,
      description: "For neighboring countries",
    },
    // { value: 'express', label: 'Express Courier', icon: Plane, description: 'Door-to-door service' },
  ];

  const incoterms = [
    {
      value: "EXW",
      label: "Ex Works (EXW)",
      description: "Buyer picks up at seller premises",
    },
    {
      value: "FCA",
      label: "Free Carrier (FCA)",
      description: "Seller delivers to carrier",
    },
    {
      value: "CPT",
      label: "Carriage Paid To (CPT)",
      description: "Seller pays transport to destination",
    },
    {
      value: "CIP",
      label: "Carriage and Insurance Paid (CIP)",
      description: "Seller pays transport + insurance",
    },
    {
      value: "DAP",
      label: "Delivered at Place (DAP)",
      description: "Seller delivers to destination",
    },
    {
      value: "DPU",
      label: "Delivered at Place Unloaded (DPU)",
      description: "Seller delivers and unloads",
    },
    {
      value: "DDP",
      label: "Delivered Duty Paid (DDP)",
      description: "Seller pays all costs including duties",
    },
    {
      value: "FAS",
      label: "Free Alongside Ship (FAS)",
      description: "Seller delivers alongside ship",
    },
    {
      value: "FOB",
      label: "Free on Board (FOB)",
      description: "Seller loads goods on ship",
    },
    {
      value: "CFR",
      label: "Cost and Freight (CFR)",
      description: "Seller pays cost and freight",
    },
    {
      value: "CIF",
      label: "Cost, Insurance and Freight (CIF)",
      description: "Seller pays cost, insurance, freight",
    },
  ];

  // Common Tailwind classes
  const selectClasses = `w-full px-3 py-3 pr-10 text-sm rounded-lg border transition-all duration-300 outline-none appearance-none focus:border-cyan-500 ${
    isDark
      ? "bg-gray-800 border-gray-600 text-white"
      : "bg-white border-gray-300 text-gray-900"
  }`;

  const labelClasses = `block text-sm font-medium mb-2 ${
    isDark ? "text-gray-200" : "text-gray-700"
  }`;

  const errorClasses = "text-red-500 text-xs mt-1";

  const fillShippingTestData = () => {
    setValue("shippingMethod", "sea");
    // setValue('incoterms', 'CIF')
    setValue("weightKg", "120");
    setValue("volumeCubicMeters", "2.5");
    setValue("isHazardous", "no");
    setValue("isRefrigerated", "no");
    setValue("isFragile", "no");
  };

  const getErrorBorder = (hasError: boolean) =>
    hasError ? "border-red-500" : "";

  return (
    <div
      className={`rounded-lg border p-6 max-w-full ${
        isDark ? "bg-gray-800 border-gray-600" : "bg-white border-gray-200"
      }`}
    >
      <div className="flex items-center justify-between gap-3 mb-6 flex-wrap">
        <div className="flex items-center gap-3">
          <div className="w-10 h-10 bg-cyan-500 rounded-lg flex items-center justify-center flex-shrink-0">
            <Globe className="w-5 h-5 text-white" />
          </div>
          <div>
            <h2
              className={`text-xl font-semibold m-0 ${
                isDark ? "text-white" : "text-gray-900"
              }`}
            >
              Shipping Information
            </h2>
            <p
              className={`text-sm m-0 ${
                isDark ? "text-gray-400" : "text-gray-500"
              }`}
            >
              Select shipping method and terms
            </p>
          </div>
        </div>

        <button
          type="button"
          onClick={fillShippingTestData}
          className={`px-4 py-3 text-sm font-medium rounded-lg border transition-all duration-300 flex-shrink-0 hover:opacity-80 ${
            isDark
              ? "bg-gray-600 text-gray-200 border-gray-500"
              : "bg-gray-100 text-gray-700 border-gray-300"
          }`}
        >
          Fill Test Data
        </button>
      </div>

      <form
        onSubmit={handleSubmit((data) => {
          console.log("📝 Shipping form submitted with data:", data);
          onSubmit(data);
        })}
      >
        {/* Shipping Method */}
        <div className="mb-6">
          <label className={labelClasses}>Shipping Method *</label>
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-3">
            {shippingMethods.map((method) => {
              const IconComponent = method.icon;
              const isSelected = selectedShippingMethod === method.value;

              return (
                <label
                  key={method.value}
                  className={`flex items-start gap-3 p-4 rounded-lg border cursor-pointer transition-all duration-300 hover:border-cyan-500 ${
                    isSelected
                      ? "border-cyan-500 bg-cyan-500/10"
                      : isDark
                      ? "border-gray-600 hover:bg-cyan-500/5"
                      : "border-gray-200 hover:bg-cyan-500/5"
                  }`}
                >
                  <input
                    {...register("shippingMethod")}
                    type="radio"
                    value={method.value}
                    className="hidden"
                  />
                  <div
                    className={`w-8 h-8 rounded-lg flex items-center justify-center flex-shrink-0 ${
                      isSelected
                        ? "bg-cyan-500"
                        : isDark
                        ? "bg-gray-600"
                        : "bg-gray-100"
                    }`}
                  >
                    <IconComponent
                      className={`w-4 h-4 ${
                        isSelected
                          ? "text-white"
                          : isDark
                          ? "text-gray-400"
                          : "text-gray-500"
                      }`}
                    />
                  </div>
                  <div className="flex-1">
                    <p
                      className={`text-sm font-medium mb-0.5 ${
                        isDark ? "text-white" : "text-gray-900"
                      }`}
                    >
                      {method.label}
                    </p>
                    <p
                      className={`text-xs m-0 ${
                        isDark ? "text-gray-400" : "text-gray-500"
                      }`}
                    >
                      {method.description}
                    </p>
                  </div>
                </label>
              );
            })}
          </div>
          {errors.shippingMethod && (
            <p className={errorClasses}>{errors.shippingMethod.message}</p>
          )}
        </div>

        {/* Weight and Volume */}
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4 mb-6">
          {/* Weight */}
          <div>
            <label className={labelClasses}>Weight (kg) *</label>
            <div className={`relative ${getErrorBorder(!!errors.weightKg)}`}>
              <input
                type="number"
                step="0.01"
                min="0"
                {...register("weightKg")}
                placeholder="Enter weight in kg"
                className={`${selectClasses}`}
              />
              <div
                className={`absolute right-3 top-1/2 transform -translate-y-1/2 text-xs font-semibold px-2 py-1 rounded ${
                  isDark
                    ? "text-gray-400 bg-gray-600"
                    : "text-gray-500 bg-gray-100"
                }`}
              >
                kg
              </div>
            </div>
            {errors.weightKg && (
              <p className={errorClasses}>{errors.weightKg.message}</p>
            )}
          </div>

          {/* Volume */}
          <div>
            <label className={labelClasses}>Volume (cubic meters) *</label>
            <div
              className={`relative ${getErrorBorder(
                !!errors.volumeCubicMeters
              )}`}
            >
              <input
                type="number"
                step="0.01"
                min="0"
                {...register("volumeCubicMeters")}
                placeholder="Enter volume in m³"
                className={`${selectClasses}`}
              />
              <div
                className={`absolute right-3 top-1/2 transform -translate-y-1/2 text-xs font-semibold px-2 py-1 rounded ${
                  isDark
                    ? "text-gray-400 bg-gray-600"
                    : "text-gray-500 bg-gray-100"
                }`}
              >
                m³
              </div>
            </div>
            {errors.volumeCubicMeters && (
              <p className={errorClasses}>{errors.volumeCubicMeters.message}</p>
            )}
          </div>
        </div>

        {/* Special handling requirements */}
        <div
          className={`p-5 rounded-lg mb-6 ${
            isDark ? "bg-gray-700" : "bg-gray-50"
          }`}
        >
          <h3
            className={`text-base font-medium mb-3 ${
              isDark ? "text-white" : "text-gray-900"
            }`}
          >
            Special Handling Requirements
          </h3>

          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
            {/* Hazardous */}
            <div>
              <label
                className={`block text-sm mb-2 ${
                  isDark ? "text-gray-300" : "text-gray-700"
                }`}
              >
                Is the shipment hazardous?
              </label>
              <div className="flex gap-4">
                <label
                  className={`flex items-center gap-2 cursor-pointer ${
                    isDark ? "text-gray-300" : "text-gray-700"
                  }`}
                >
                  <input
                    type="radio"
                    value="yes"
                    {...register("isHazardous")}
                    className={`w-4 h-4 ${
                      isDark ? "text-cyan-500" : "text-cyan-600"
                    }`}
                  />
                  <span>Yes</span>
                </label>
                <label
                  className={`flex items-center gap-2 cursor-pointer ${
                    isDark ? "text-gray-300" : "text-gray-700"
                  }`}
                >
                  <input
                    type="radio"
                    value="no"
                    {...register("isHazardous")}
                    className={`w-4 h-4 ${
                      isDark ? "text-cyan-500" : "text-cyan-600"
                    }`}
                  />
                  <span>No</span>
                </label>
              </div>
              {errors.isHazardous && (
                <p className={errorClasses}>{errors.isHazardous.message}</p>
              )}
            </div>

            {/* Refrigerated */}
            <div>
              <label
                className={`block text-sm mb-2 ${
                  isDark ? "text-gray-300" : "text-gray-700"
                }`}
              >
                Requires refrigeration?
              </label>
              <div className="flex gap-4">
                <label
                  className={`flex items-center gap-2 cursor-pointer ${
                    isDark ? "text-gray-300" : "text-gray-700"
                  }`}
                >
                  <input
                    type="radio"
                    value="yes"
                    {...register("isRefrigerated")}
                    className={`w-4 h-4 ${
                      isDark ? "text-cyan-500" : "text-cyan-600"
                    }`}
                  />
                  <span>Yes</span>
                </label>
                <label
                  className={`flex items-center gap-2 cursor-pointer ${
                    isDark ? "text-gray-300" : "text-gray-700"
                  }`}
                >
                  <input
                    type="radio"
                    value="no"
                    {...register("isRefrigerated")}
                    className={`w-4 h-4 ${
                      isDark ? "text-cyan-500" : "text-cyan-600"
                    }`}
                  />
                  <span>No</span>
                </label>
              </div>
              {errors.isRefrigerated && (
                <p className={errorClasses}>{errors.isRefrigerated.message}</p>
              )}
            </div>

            {/* Fragile */}
            <div>
              <label
                className={`block text-sm mb-2 ${
                  isDark ? "text-gray-300" : "text-gray-700"
                }`}
              >
                Is the shipment fragile?
              </label>
              <div className="flex gap-4">
                <label
                  className={`flex items-center gap-2 cursor-pointer ${
                    isDark ? "text-gray-300" : "text-gray-700"
                  }`}
                >
                  <input
                    type="radio"
                    value="yes"
                    {...register("isFragile")}
                    className={`w-4 h-4 ${
                      isDark ? "text-cyan-500" : "text-cyan-600"
                    }`}
                  />
                  <span>Yes</span>
                </label>
                <label
                  className={`flex items-center gap-2 cursor-pointer ${
                    isDark ? "text-gray-300" : "text-gray-700"
                  }`}
                >
                  <input
                    type="radio"
                    value="no"
                    {...register("isFragile")}
                    className={`w-4 h-4 ${
                      isDark ? "text-cyan-500" : "text-cyan-600"
                    }`}
                  />
                  <span>No</span>
                </label>
              </div>
              {errors.isFragile && (
                <p className={errorClasses}>{errors.isFragile.message}</p>
              )}
            </div>
          </div>
        </div>

        {/* Incoterms
        <div className="mb-6">
          <label className={labelClasses}>Incoterms *</label>
          <select
            {...register('incoterms')}
            className={`${selectClasses} ${getErrorBorder(!!errors.incoterms)}`}
          >
            <option value="">Select Incoterms</option>
            {incoterms.map((term) => (
              <option key={term.value} value={term.value}>
                {term.label}
              </option>
            ))}
          </select>
          {errors.incoterms && <p className={errorClasses}>{errors.incoterms.message}</p>}
          <p
            className={`text-xs mt-1 m-0 ${
              isDark ? 'text-gray-400' : 'text-gray-500'
            }`}
          >
            {incoterms.find(term => term.value === watch('incoterms'))?.description || 'Select an Incoterm to see description'}
          </p>
        </div> */}

        {/* Action Buttons */}
        <div className="flex gap-4 justify-between mt-8 flex-wrap">
          <button
            type="button"
            onClick={onBack}
            className={`px-6 py-3 text-sm font-medium rounded-lg border transition-all duration-300 min-w-[140px] hover:border-cyan-500 hover:text-cyan-500 ${
              isDark
                ? "bg-transparent text-gray-400 border-gray-600"
                : "bg-transparent text-gray-500 border-gray-300"
            }`}
          >
            Back to Product Info
          </button>

          <button
            type="submit"
            disabled={isSubmitting}
            className={`px-6 py-3 text-sm font-medium rounded-lg border-none transition-all duration-300 min-w-[140px] text-white ${
              isSubmitting
                ? "bg-gray-500 cursor-not-allowed"
                : "bg-cyan-500 hover:bg-cyan-600 cursor-pointer"
            }`}
          >
            {isSubmitting ? "Calculating..." : "Calculate Tariffs"}
          </button>
        </div>
      </form>
    </div>
  );
}
