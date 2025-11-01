"use client";

import { useState } from "react";
import { useTheme } from "next-themes";
import { Package, X, ChevronDown, AlertCircle } from "lucide-react";
import { useProductsQuery } from "@/lib/api-hooks";
import type { Product } from "@/lib/api-client";

interface ProductSelectorProps {
  onSelect: (product: Product | null) => void;
  selectedProduct: Product | null;
}

export function ProductSelector({
  onSelect,
  selectedProduct,
}: ProductSelectorProps) {
  const { resolvedTheme } = useTheme();
  const isDark = resolvedTheme === "dark";
  const [isOpen, setIsOpen] = useState(false);

  const { data: products = [], isLoading, error } = useProductsQuery();

  const handleSelect = (product: Product) => {
    onSelect(product);
    setIsOpen(false);
  };

  const handleClear = () => {
    onSelect(null);
  };

  if (error) {
    return (
      <div
        className={`rounded-lg p-4 border ${
          isDark ? "bg-red-900/20 border-red-800" : "bg-red-50 border-red-200"
        }`}
      >
        <div className="flex items-center gap-2">
          <AlertCircle
            className={`w-4 h-4 ${isDark ? "text-red-400" : "text-red-600"}`}
          />
          <p className={`text-sm ${isDark ? "text-red-400" : "text-red-600"}`}>
            Failed to load saved products
          </p>
        </div>
      </div>
    );
  }

  if (isLoading) {
    return (
      <div
        className={`rounded-lg p-4 border ${
          isDark ? "bg-gray-800 border-gray-700" : "bg-white border-gray-200"
        }`}
      >
        <div className="flex items-center gap-2">
          <div className="animate-spin rounded-full h-4 w-4 border-b-2 border-cyan-500" />
          <p
            className={`text-sm ${isDark ? "text-gray-400" : "text-gray-600"}`}
          >
            Loading saved products...
          </p>
        </div>
      </div>
    );
  }

  if (products.length === 0) {
    return (
      <div
        className={`rounded-lg p-4 border ${
          isDark ? "bg-gray-800 border-gray-700" : "bg-white border-gray-200"
        }`}
      >
        <div className="flex items-center gap-2">
          <Package
            className={`w-4 h-4 ${isDark ? "text-gray-500" : "text-gray-400"}`}
          />
          <p
            className={`text-sm ${isDark ? "text-gray-400" : "text-gray-600"}`}
          >
            No saved products yet.{" "}
            <a
              href="/products"
              className="text-cyan-500 hover:text-cyan-600 underline"
            >
              Create one
            </a>{" "}
            for quick calculations.
          </p>
        </div>
      </div>
    );
  }

  return (
    <div
      className={`rounded-lg p-4 border ${
        isDark ? "bg-gray-800 border-gray-700" : "bg-white border-gray-200"
      }`}
    >
      <div className="flex items-center justify-between mb-2">
        <label
          className={`text-sm font-medium flex items-center gap-2 ${
            isDark ? "text-white" : "text-gray-900"
          }`}
        >
          <Package className="w-4 h-4 text-cyan-500" />
          Quick Start: Use Saved Product
        </label>
      </div>

      {selectedProduct ? (
        <div
          className={`p-3 rounded-lg border ${
            isDark
              ? "bg-cyan-900/20 border-cyan-800"
              : "bg-cyan-50 border-cyan-200"
          }`}
        >
          <div className="flex items-start justify-between gap-3">
            <div className="flex-1 min-w-0">
              <div className="flex items-center gap-2 mb-1">
                <Package
                  className={`w-4 h-4 flex-shrink-0 ${
                    isDark ? "text-cyan-400" : "text-cyan-600"
                  }`}
                />
                <p
                  className={`text-sm font-medium truncate ${
                    isDark ? "text-cyan-100" : "text-cyan-900"
                  }`}
                >
                  {selectedProduct.name || "Unnamed Product"}
                </p>
              </div>
              <div
                className={`text-xs space-y-0.5 ${
                  isDark ? "text-cyan-300" : "text-cyan-700"
                }`}
              >
                <div>HTS: {selectedProduct.htsCode.htsCode}</div>
                {(selectedProduct.importCountryIso3 ||
                  selectedProduct.exportCountryIso3) && (
                  <div>
                    Route:{" "}
                    {selectedProduct.exportCountryIso3
                      ? `${selectedProduct.exportCountryIso3} → `
                      : ""}
                    {selectedProduct.importCountryIso3 || "Not specified"}
                  </div>
                )}
              </div>
            </div>
            <button
              type="button"
              onClick={handleClear}
              className={`flex-shrink-0 p-1 rounded hover:bg-opacity-20 transition-colors ${
                isDark
                  ? "hover:bg-cyan-400 text-cyan-400"
                  : "hover:bg-cyan-600 text-cyan-600"
              }`}
              title="Clear selection"
            >
              <X className="w-4 h-4" />
            </button>
          </div>
        </div>
      ) : (
        <div className="relative">
          <button
            type="button"
            onClick={() => setIsOpen(!isOpen)}
            className={`w-full flex items-center justify-between px-3 py-2 text-left border rounded-lg transition-colors ${
              isDark
                ? "bg-gray-700 border-gray-600 hover:border-gray-500 text-white"
                : "bg-white border-gray-300 hover:border-gray-400 text-gray-900"
            }`}
          >
            <span
              className={`text-sm ${
                isDark ? "text-gray-400" : "text-gray-500"
              }`}
            >
              Select a saved product...
            </span>
            <ChevronDown
              className={`w-4 h-4 transition-transform ${
                isOpen ? "transform rotate-180" : ""
              } ${isDark ? "text-gray-400" : "text-gray-500"}`}
            />
          </button>

          {isOpen && (
            <div
              className={`absolute z-50 w-full mt-1 rounded-lg border shadow-lg max-h-64 overflow-y-auto ${
                isDark
                  ? "bg-gray-800 border-gray-700"
                  : "bg-white border-gray-200"
              }`}
            >
              {products.map((product) => (
                <button
                  key={product.id}
                  type="button"
                  onClick={() => handleSelect(product)}
                  className={`w-full px-3 py-2 text-left hover:bg-opacity-10 transition-colors border-b last:border-b-0 ${
                    isDark
                      ? "hover:bg-cyan-500 border-gray-700"
                      : "hover:bg-cyan-500 border-gray-200"
                  }`}
                >
                  <div className="flex items-center gap-2 mb-1">
                    <Package
                      className={`w-3 h-3 flex-shrink-0 ${
                        isDark ? "text-gray-400" : "text-gray-500"
                      }`}
                    />
                    <p
                      className={`text-sm font-medium truncate ${
                        isDark ? "text-white" : "text-gray-900"
                      }`}
                    >
                      {product.name || "Unnamed Product"}
                    </p>
                  </div>
                  <div
                    className={`text-xs space-y-0.5 ml-5 ${
                      isDark ? "text-gray-400" : "text-gray-600"
                    }`}
                  >
                    <div>HTS: {product.htsCode.htsCode}</div>
                    {(product.importCountryIso3 ||
                      product.exportCountryIso3) && (
                      <div>
                        {product.exportCountryIso3
                          ? `${product.exportCountryIso3} → `
                          : ""}
                        {product.importCountryIso3 || "—"}
                      </div>
                    )}
                  </div>
                </button>
              ))}
            </div>
          )}
        </div>
      )}

      {selectedProduct && (
        <p
          className={`text-xs mt-2 ${
            isDark ? "text-gray-400" : "text-gray-600"
          }`}
        >
          Form auto-filled from saved product. You can modify any field before
          calculating.
        </p>
      )}
    </div>
  );
}
