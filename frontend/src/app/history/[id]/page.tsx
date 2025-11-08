"use client";

import { use } from "react";
import { useRouter } from "next/navigation";
import { useTheme } from "next-themes";
import {
  useSavedCalculationQuery,
  useDeleteCalculationMutation,
} from "@/lib/api-hooks";
import {
  ArrowLeft,
  Calendar,
  Package,
  Globe,
  Ship,
  DollarSign,
  TrendingUp,
  FileText,
  Trash2,
  Loader2,
} from "lucide-react";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { useState } from "react";

interface PageProps {
  params: Promise<{ id: string }>;
}

export default function CalculationDetailPage({ params }: PageProps) {
  const resolvedParams = use(params);
  const id = parseInt(resolvedParams.id);
  const router = useRouter();
  const { resolvedTheme } = useTheme();
  const isDark = resolvedTheme === "dark";
  const [showDeleteConfirm, setShowDeleteConfirm] = useState(false);

  const { data: calculation, isLoading, error } = useSavedCalculationQuery(id);

  const deleteMutation = useDeleteCalculationMutation({
    onSuccess: () => {
      router.push("/history");
    },
    onError: (error) => {
      console.error("Failed to delete calculation:", error);
      alert("Failed to delete calculation");
    },
  });

  const formatMoney = (value?: number | null) => {
    if (value == null) return "—";
    return new Intl.NumberFormat(undefined, {
      style: "currency",
      currency: "USD",
    }).format(value);
  };

  const formatDate = (dateString?: string | null) => {
    if (!dateString) return "—";
    return new Intl.DateTimeFormat(undefined, {
      year: "numeric",
      month: "long",
      day: "numeric",
      hour: "2-digit",
      minute: "2-digit",
    }).format(new Date(dateString));
  };

  const handleDelete = () => {
    deleteMutation.mutate(id);
  };

  if (isLoading) {
    return (
      <div
        className={`min-h-screen flex items-center justify-center ${
          isDark ? "bg-gray-900" : "bg-gray-50"
        }`}
      >
        <div className="flex flex-col items-center gap-3">
          <Loader2 className="w-8 h-8 animate-spin text-cyan-500" />
          <div className={isDark ? "text-gray-400" : "text-gray-500"}>
            Loading calculation details...
          </div>
        </div>
      </div>
    );
  }

  if (error || !calculation) {
    return (
      <div
        className={`min-h-screen flex items-center justify-center ${
          isDark ? "bg-gray-900" : "bg-gray-50"
        }`}
      >
        <div className="text-center">
          <div
            className={`text-lg font-medium mb-2 ${
              isDark ? "text-white" : "text-gray-900"
            }`}
          >
            Calculation not found
          </div>
          <button
            type="button"
            onClick={() => router.push("/history")}
            className="text-cyan-500 hover:text-cyan-600"
          >
            ← Back to history
          </button>
        </div>
      </div>
    );
  }

  const bestScenario = calculation.scenarios.find(
    (s) => s.id === calculation.bestScenarioId
  );

  return (
    <div
      className={`min-h-screen ${isDark ? "bg-gray-900" : "bg-gray-50"} py-8`}
    >
      <div className="container mx-auto px-4 max-w-6xl">
        {/* Header */}
        <div className="mb-6">
          <button
            type="button"
            onClick={() => router.push("/history")}
            className={`flex items-center gap-2 text-sm mb-4 ${
              isDark
                ? "text-gray-400 hover:text-white"
                : "text-gray-600 hover:text-gray-900"
            }`}
          >
            <ArrowLeft className="w-4 h-4" />
            Back to history
          </button>

          <div className="flex items-start justify-between">
            <div>
              <h1
                className={`text-3xl font-bold mb-2 ${
                  isDark ? "text-white" : "text-gray-900"
                }`}
              >
                {calculation.calculationName || "Unnamed Calculation"}
              </h1>
              <div
                className={`flex items-center gap-4 text-sm ${
                  isDark ? "text-gray-400" : "text-gray-500"
                }`}
              >
                <div className="flex items-center gap-1">
                  <Calendar className="w-4 h-4" />
                  {formatDate(calculation.createdAt)}
                </div>
                {calculation.updatedAt !== calculation.createdAt && (
                  <div className="flex items-center gap-1">
                    Updated: {formatDate(calculation.updatedAt)}
                  </div>
                )}
              </div>
            </div>

            <button
              type="button"
              onClick={() => setShowDeleteConfirm(true)}
              disabled={deleteMutation.isPending}
              className="px-4 py-2 text-sm font-medium text-white bg-red-600 hover:bg-red-700 rounded-lg transition-colors disabled:opacity-50 flex items-center gap-2"
            >
              <Trash2 className="w-4 h-4" />
              Delete
            </button>
          </div>
        </div>

        {/* Notes */}
        {calculation.notes && (
          <div
            className={`mb-6 p-4 rounded-lg ${
              isDark
                ? "bg-gray-800 border border-gray-700"
                : "bg-white border border-gray-200"
            }`}
          >
            <div className="flex items-start gap-2">
              <FileText
                className={`w-5 h-5 mt-0.5 ${
                  isDark ? "text-gray-400" : "text-gray-500"
                }`}
              />
              <div>
                <h3
                  className={`text-sm font-semibold mb-1 ${
                    isDark ? "text-white" : "text-gray-900"
                  }`}
                >
                  Notes
                </h3>
                <p
                  className={`text-sm ${
                    isDark ? "text-gray-300" : "text-gray-600"
                  }`}
                >
                  {calculation.notes}
                </p>
              </div>
            </div>
          </div>
        )}

        {/* Product & Route Info */}
        <div className="grid grid-cols-1 md:grid-cols-2 gap-6 mb-6">
          <div
            className={`p-6 rounded-lg ${
              isDark
                ? "bg-gray-800 border border-gray-700"
                : "bg-white border border-gray-200"
            }`}
          >
            <h3
              className={`text-lg font-semibold mb-4 flex items-center gap-2 ${
                isDark ? "text-white" : "text-gray-900"
              }`}
            >
              <Package className="w-5 h-5 text-cyan-500" />
              Product Information
            </h3>
            <div className="space-y-3">
              {calculation.productName && (
                <div>
                  <div
                    className={`text-xs font-medium mb-1 ${
                      isDark ? "text-gray-400" : "text-gray-500"
                    }`}
                  >
                    Product Name
                  </div>
                  <div
                    className={`text-sm ${
                      isDark ? "text-white" : "text-gray-900"
                    }`}
                  >
                    {calculation.productName}
                  </div>
                </div>
              )}
              <div>
                <div
                  className={`text-xs font-medium mb-1 ${
                    isDark ? "text-gray-400" : "text-gray-500"
                  }`}
                >
                  HTS Code
                </div>
                <div
                  className={`text-sm font-mono ${
                    isDark ? "text-white" : "text-gray-900"
                  }`}
                >
                  {calculation.htsCode}
                </div>
              </div>
              <div>
                <div
                  className={`text-xs font-medium mb-1 ${
                    isDark ? "text-gray-400" : "text-gray-500"
                  }`}
                >
                  Import Country
                </div>
                <div
                  className={`text-sm flex items-center gap-1 ${
                    isDark ? "text-white" : "text-gray-900"
                  }`}
                >
                  <Globe className="w-4 h-4 text-cyan-500" />
                  {calculation.importCountryName} (
                  {calculation.importCountryIso3})
                </div>
              </div>
            </div>
          </div>

          {calculation.inputParams && (
            <div
              className={`p-6 rounded-lg ${
                isDark
                  ? "bg-gray-800 border border-gray-700"
                  : "bg-white border border-gray-200"
              }`}
            >
              <h3
                className={`text-lg font-semibold mb-4 flex items-center gap-2 ${
                  isDark ? "text-white" : "text-gray-900"
                }`}
              >
                <TrendingUp className="w-5 h-5 text-cyan-500" />
                Input Parameters
              </h3>
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <div
                    className={`text-xs font-medium mb-1 ${
                      isDark ? "text-gray-400" : "text-gray-500"
                    }`}
                  >
                    Quantity
                  </div>
                  <div
                    className={`text-sm ${
                      isDark ? "text-white" : "text-gray-900"
                    }`}
                  >
                    {calculation.inputParams.quantity.toLocaleString()}
                  </div>
                </div>
                <div>
                  <div
                    className={`text-xs font-medium mb-1 ${
                      isDark ? "text-gray-400" : "text-gray-500"
                    }`}
                  >
                    Goods Value
                  </div>
                  <div
                    className={`text-sm ${
                      isDark ? "text-white" : "text-gray-900"
                    }`}
                  >
                    {formatMoney(calculation.inputParams.goodsValue)}
                  </div>
                </div>
                <div>
                  <div
                    className={`text-xs font-medium mb-1 ${
                      isDark ? "text-gray-400" : "text-gray-500"
                    }`}
                  >
                    Weight
                  </div>
                  <div
                    className={`text-sm ${
                      isDark ? "text-white" : "text-gray-900"
                    }`}
                  >
                    {calculation.inputParams.weightKg.toFixed(2)} kg
                  </div>
                </div>
                <div>
                  <div
                    className={`text-xs font-medium mb-1 ${
                      isDark ? "text-gray-400" : "text-gray-500"
                    }`}
                  >
                    Volume
                  </div>
                  <div
                    className={`text-sm ${
                      isDark ? "text-white" : "text-gray-900"
                    }`}
                  >
                    {calculation.inputParams.volumeCubicMeters.toFixed(2)} m³
                  </div>
                </div>
              </div>
            </div>
          )}
        </div>

        {/* Scenarios */}
        <div
          className={`p-6 rounded-lg ${
            isDark
              ? "bg-gray-800 border border-gray-700"
              : "bg-white border border-gray-200"
          }`}
        >
          <h3
            className={`text-lg font-semibold mb-4 flex items-center gap-2 ${
              isDark ? "text-white" : "text-gray-900"
            }`}
          >
            <Ship className="w-5 h-5 text-cyan-500" />
            Scenarios (sorted by cost: lowest to highest)
          </h3>

          <div className="space-y-4">
            {[...calculation.scenarios]
              .sort((a, b) => {
                const aTotal = a.grandTotal ?? Number.MAX_VALUE;
                const bTotal = b.grandTotal ?? Number.MAX_VALUE;
                return aTotal - bTotal;
              })
              .map((scenario) => (
                <div
                  key={scenario.id}
                  className={`p-4 rounded-lg border ${
                    isDark
                      ? "bg-gray-900 border-gray-700"
                      : "bg-gray-50 border-gray-200"
                  } ${
                    scenario.id === calculation.bestScenarioId
                      ? isDark
                        ? "ring-2 ring-emerald-500"
                        : "ring-2 ring-emerald-400"
                      : ""
                  }`}
                >
                  <div className="flex items-center justify-between mb-3">
                    <div className="flex items-center gap-3">
                      <div
                        className={`text-base font-semibold ${
                          isDark ? "text-white" : "text-gray-900"
                        }`}
                      >
                        {scenario.exportCountryIso3} →{" "}
                        {calculation.importCountryIso3}
                      </div>
                      <span
                        className={`text-xs px-2 py-1 rounded ${
                          isDark
                            ? "bg-gray-700 text-gray-300"
                            : "bg-gray-200 text-gray-600"
                        }`}
                      >
                        {scenario.shippingMethod}
                      </span>
                      {scenario.id === calculation.bestScenarioId && (
                        <span className="text-xs px-2 py-1 rounded bg-emerald-500 text-white font-semibold">
                          BEST SCENARIO
                        </span>
                      )}
                    </div>
                    <div
                      className={`text-xl font-bold ${
                        scenario.id === calculation.bestScenarioId
                          ? "text-emerald-500"
                          : isDark
                          ? "text-white"
                          : "text-gray-900"
                      }`}
                    >
                      {formatMoney(scenario.grandTotal)}
                    </div>
                  </div>

                  {scenario.breakdown && (
                    <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
                      <div>
                        <div
                          className={`text-xs font-medium mb-1 ${
                            isDark ? "text-gray-400" : "text-gray-500"
                          }`}
                        >
                          Goods Value
                        </div>
                        <div
                          className={`text-sm ${
                            isDark ? "text-white" : "text-gray-900"
                          }`}
                        >
                          {formatMoney(scenario.breakdown.goodsValue)}
                        </div>
                      </div>
                      <div>
                        <div
                          className={`text-xs font-medium mb-1 ${
                            isDark ? "text-gray-400" : "text-gray-500"
                          }`}
                        >
                          Ad Valorem
                        </div>
                        <div
                          className={`text-sm ${
                            isDark ? "text-white" : "text-gray-900"
                          }`}
                        >
                          {formatMoney(scenario.breakdown.adValorem)}
                        </div>
                      </div>
                      <div>
                        <div
                          className={`text-xs font-medium mb-1 ${
                            isDark ? "text-gray-400" : "text-gray-500"
                          }`}
                        >
                          Specific Duty
                        </div>
                        <div
                          className={`text-sm ${
                            isDark ? "text-white" : "text-gray-900"
                          }`}
                        >
                          {formatMoney(scenario.breakdown.specificDuty)}
                        </div>
                      </div>
                      <div>
                        <div
                          className={`text-xs font-medium mb-1 ${
                            isDark ? "text-gray-400" : "text-gray-500"
                          }`}
                        >
                          Other Duties
                        </div>
                        <div
                          className={`text-sm ${
                            isDark ? "text-white" : "text-gray-900"
                          }`}
                        >
                          {formatMoney(scenario.breakdown.otherDuties)}
                        </div>
                      </div>
                      <div>
                        <div
                          className={`text-xs font-medium mb-1 ${
                            isDark ? "text-gray-400" : "text-gray-500"
                          }`}
                        >
                          MPF
                        </div>
                        <div
                          className={`text-sm ${
                            isDark ? "text-white" : "text-gray-900"
                          }`}
                        >
                          {formatMoney(scenario.breakdown.mpf)}
                        </div>
                      </div>
                      <div>
                        <div
                          className={`text-xs font-medium mb-1 ${
                            isDark ? "text-gray-400" : "text-gray-500"
                          }`}
                        >
                          HMF
                        </div>
                        <div
                          className={`text-sm ${
                            isDark ? "text-white" : "text-gray-900"
                          }`}
                        >
                          {formatMoney(scenario.breakdown.hmf)}
                        </div>
                      </div>
                      <div>
                        <div
                          className={`text-xs font-medium mb-1 ${
                            isDark ? "text-gray-400" : "text-gray-500"
                          }`}
                        >
                          Freight Cost
                        </div>
                        <div
                          className={`text-sm ${
                            isDark ? "text-white" : "text-gray-900"
                          }`}
                        >
                          {formatMoney(scenario.breakdown.freightCost)}
                        </div>
                      </div>
                      <div>
                        <div
                          className={`text-xs font-medium mb-1 ${
                            isDark ? "text-gray-400" : "text-gray-500"
                          }`}
                        >
                          Insurance
                        </div>
                        <div
                          className={`text-sm ${
                            isDark ? "text-white" : "text-gray-900"
                          }`}
                        >
                          {formatMoney(scenario.breakdown.insuranceCost)}
                        </div>
                      </div>
                    </div>
                  )}
                </div>
              ))}
          </div>
        </div>
      </div>

      {/* Delete Confirmation Dialog */}
      <Dialog open={showDeleteConfirm} onOpenChange={setShowDeleteConfirm}>
        <DialogContent
          className={
            isDark ? "bg-gray-800 border-gray-600" : "bg-white border-gray-200"
          }
        >
          <DialogHeader>
            <DialogTitle className={isDark ? "text-white" : "text-gray-900"}>
              Delete Calculation
            </DialogTitle>
            <DialogDescription
              className={isDark ? "text-gray-400" : "text-gray-500"}
            >
              Are you sure you want to delete this calculation? This action
              cannot be undone.
            </DialogDescription>
          </DialogHeader>

          <DialogFooter>
            <button
              type="button"
              onClick={() => setShowDeleteConfirm(false)}
              className={`px-4 py-2 text-sm font-medium border rounded-md ${
                isDark
                  ? "bg-gray-700 text-white border-gray-600 hover:bg-gray-600"
                  : "bg-white text-gray-700 border-gray-300 hover:bg-gray-50"
              }`}
            >
              Cancel
            </button>
            <button
              type="button"
              onClick={handleDelete}
              disabled={deleteMutation.isPending}
              className="px-4 py-2 text-sm font-medium text-white bg-red-600 hover:bg-red-700 rounded-md disabled:opacity-50"
            >
              {deleteMutation.isPending ? "Deleting..." : "Delete"}
            </button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  );
}
