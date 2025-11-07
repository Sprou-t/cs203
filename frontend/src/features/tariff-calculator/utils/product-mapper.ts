import type { Product } from "@/lib/api-client";

// Type inferred from zod schema in dynamic-tariff-form.tsx
export type DynamicTariffFormData = {
  importCountry: string;
  exportCountry?: string;
  htsCode: string;
  customsValue?: string;
  quantity?: string;
  quantity2?: string;
  productName?: string;
  productDescription?: string;
  volumeCubicMeters?: string;
  weightKg?: string;
};

/**
 * Maps a saved Product to DynamicTariffForm data structure.
 * This allows auto-filling the calculator form from saved product data.
 *
 * @param product - The saved product to map
 * @returns Partial form data that can be used with form.reset() or as initialData
 */
export function mapProductToFormData(
  product: Product
): Partial<DynamicTariffFormData> {
  return {
    // Core product identification
    productName: product.name || "",
    htsCode: product.htsCode.htsCode || "",

    // Countries (ISO3 codes)
    importCountry: product.importCountryIso3 || "",
    exportCountry: product.exportCountryIso3 || "",

    // Customs value
    customsValue: product.goodsValue?.toString() || "",

    // Product description comes from notes field
    productDescription: product.notes || "",

    // Shipping details to seed the scenario planner defaults later
    volumeCubicMeters: product.volumeCubicMeters?.toString() || "",
    weightKg: product.weightKg?.toString() || "",
  };
}

/**
 * Formats a product for display in the selector dropdown
 *
 * @param product - The product to format
 * @returns A display string like "Product Name - HTS123456 - USA → CHN"
 */
export function formatProductDisplay(product: Product): string {
  const name = product.name || "Unnamed Product";
  const hts = product.htsCode.htsCode;
  const route = formatProductRoute(product);

  return `${name} - ${hts}${route ? ` - ${route}` : ""}`;
}

/**
 * Formats the trade route for display
 *
 * @param product - The product with country information
 * @returns A formatted route string like "USA → CHN" or "" if no countries
 */
export function formatProductRoute(product: Product): string {
  const from = product.exportCountryIso3;
  const to = product.importCountryIso3;

  if (from && to) {
    return `${from} → ${to}`;
  }
  if (to) {
    return `To ${to}`;
  }
  if (from) {
    return `From ${from}`;
  }
  return "";
}
