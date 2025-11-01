"use client";

import { useState, useEffect } from "react";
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
  const [isClient, setIsClient] = useState(false);
  const [isOpen, setIsOpen] = useState(false);

  useEffect(() => {
    setIsClient(true);
  }, []);

  const isDark = isClient ? resolvedTheme === "dark" : true;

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
        className={`rounded-lg p-6 mb-6 border ${
          isDark ? "bg-gray-900 border-gray-600" : "bg-gray-50 border-gray-200"
        }`}
      >
        <h3
          className={`text-base font-semibold mb-4 flex items-center gap-2 ${
            isDark ? "text-white" : "text-gray-900"
          }`}
        >
          <Package className="w-4 h-4 text-cyan-500" />
          Quick Start: Use Saved Product
        </h3>
        <div
          className={`rounded-lg p-4 border ${
            isDark ? "bg-red-900/20 border-red-800" : "bg-red-50 border-red-200"
          }`}
        >
          <div className="flex items-center gap-2">
            <AlertCircle
              className={`w-5 h-5 ${isDark ? "text-red-400" : "text-red-600"}`}
            />
            <p
              className={`text-sm ${isDark ? "text-red-400" : "text-red-600"}`}
            >
              Failed to load saved products. Please try refreshing the page.
            </p>
          </div>
        </div>
      </div>
    );
  }

  if (isLoading) {
    return (
      <div
        className={`rounded-lg p-6 mb-6 border ${
          isDark ? "bg-gray-900 border-gray-600" : "bg-gray-50 border-gray-200"
        }`}
      >
        <h3
          className={`text-base font-semibold mb-4 flex items-center gap-2 ${
            isDark ? "text-white" : "text-gray-900"
          }`}
        >
          <Package className="w-4 h-4 text-cyan-500" />
          Quick Start: Use Saved Product
        </h3>
        <div className="flex items-center gap-3 p-4">
          <div className="animate-spin rounded-full h-5 w-5 border-2 border-cyan-500 border-t-transparent" />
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
        className={`rounded-lg p-6 mb-6 border ${
          isDark ? "bg-gray-900 border-gray-600" : "bg-gray-50 border-gray-200"
        }`}
      >
        <h3
          className={`text-base font-semibold mb-4 flex items-center gap-2 ${
            isDark ? "text-white" : "text-gray-900"
          }`}
        >
          <Package className="w-4 h-4 text-cyan-500" />
          Quick Start: Use Saved Product
        </h3>
        <div
          className={`rounded-lg p-4 border ${
            isDark
              ? "bg-blue-900/20 border-blue-800"
              : "bg-blue-50 border-blue-200"
          }`}
        >
          <div className="flex items-center gap-2">
            <Package
              className={`w-5 h-5 ${
                isDark ? "text-blue-400" : "text-blue-600"
              }`}
            />
            <p
              className={`text-sm ${
                isDark ? "text-blue-300" : "text-blue-700"
              }`}
            >
              No saved products yet.{" "}
              <a
                href="/products"
                className={`font-medium underline ${
                  isDark
                    ? "text-cyan-400 hover:text-cyan-300"
                    : "text-cyan-600 hover:text-cyan-700"
                }`}
              >
                Create one
              </a>{" "}
              to quickly populate calculator forms.
            </p>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div
      className={`rounded-lg p-6 mb-6 border ${
        isDark ? "bg-gray-900 border-gray-600" : "bg-gray-50 border-gray-200"
      }`}
    >
      <h3
        className={`text-base font-semibold mb-4 flex items-center gap-2 ${
          isDark ? "text-white" : "text-gray-900"
        }`}
      >
        <Package className="w-4 h-4 text-cyan-500" />
        Quick Start: Use Saved Product
      </h3>

      {selectedProduct ? (
        <div
          className={`p-4 rounded-lg border ${
            isDark
              ? "bg-cyan-900/20 border-cyan-800"
              : "bg-cyan-50 border-cyan-200"
          }`}
        >
          <div className="flex items-start justify-between gap-3">
            <div className="flex-1 min-w-0">
              <div className="flex items-center gap-2 mb-2">
                <Package
                  className={`w-5 h-5 flex-shrink-0 ${
                    isDark ? "text-cyan-400" : "text-cyan-600"
                  }`}
                />
                <p
                  className={`text-base font-medium truncate ${
                    isDark ? "text-cyan-100" : "text-cyan-900"
                  }`}
                >
                  {selectedProduct.name || "Unnamed Product"}
                </p>
              </div>
              <div
                className={`text-sm space-y-1 ml-7 ${
                  isDark ? "text-cyan-300" : "text-cyan-700"
                }`}
              >
                <div>HTS Code: {selectedProduct.htsCode.htsCode}</div>
                {(selectedProduct.importCountryIso3 ||
                  selectedProduct.exportCountryIso3) && (
                  <div>
                    Trade Route:{" "}
                    {selectedProduct.exportCountryIso3
                      ? `${selectedProduct.exportCountryIso3} → `
                      : ""}
                    {selectedProduct.importCountryIso3 || "Not specified"}
                  </div>
                )}
                {selectedProduct.goodsValue && (
                  <div>Value: ${selectedProduct.goodsValue.toFixed(2)}</div>
                )}
              </div>
            </div>
            <button
              type="button"
              onClick={handleClear}
              className={`flex-shrink-0 p-2 rounded-lg transition-colors ${
                isDark
                  ? "hover:bg-cyan-800/50 text-cyan-400"
                  : "hover:bg-cyan-200 text-cyan-600"
              }`}
              title="Clear selection"
            >
              <X className="w-5 h-5" />
            </button>
          </div>
          <div
            className={`text-sm mt-3 pt-3 border-t ${
              isDark
                ? "text-gray-400 border-cyan-800"
                : "text-gray-600 border-cyan-200"
            }`}
          >
            ✓ Form auto-filled from saved product. You can modify any field
            before calculating.
          </div>
        </div>
      ) : (
        <div className="relative">
          <button
            type="button"
            onClick={() => setIsOpen(!isOpen)}
            className={`w-full flex items-center justify-between px-4 py-3 text-left border rounded-lg transition-colors shadow-sm ${
              isDark
                ? "bg-gray-800 border-gray-600 hover:border-cyan-500 text-white"
                : "bg-white border-gray-300 hover:border-cyan-500 text-gray-900"
            }`}
          >
            <span
              className={`text-sm ${
                isDark ? "text-gray-400" : "text-gray-500"
              }`}
            >
              Select a saved product to auto-fill the form...
            </span>
            <ChevronDown
              className={`w-5 h-5 transition-transform ${
                isOpen ? "transform rotate-180" : ""
              } ${isDark ? "text-gray-400" : "text-gray-500"}`}
            />
          </button>

          {isOpen && (
            <div
              className={`absolute z-50 w-full mt-2 rounded-lg border shadow-xl max-h-80 overflow-y-auto ${
                isDark
                  ? "bg-gray-800 border-gray-600"
                  : "bg-white border-gray-200"
              }`}
            >
              {products.map((product) => (
                <button
                  key={product.id}
                  type="button"
                  onClick={() => handleSelect(product)}
                  className={`w-full px-4 py-3 text-left transition-colors border-b last:border-b-0 ${
                    isDark
                      ? "hover:bg-gray-700 border-gray-700"
                      : "hover:bg-gray-50 border-gray-200"
                  }`}
                >
                  <div className="flex items-center gap-2 mb-1">
                    <Package
                      className={`w-4 h-4 flex-shrink-0 ${
                        isDark ? "text-cyan-400" : "text-cyan-500"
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
                    className={`text-xs space-y-0.5 ml-6 ${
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
    </div>
  );
}
