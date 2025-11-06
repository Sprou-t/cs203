import {
  type ProductInfoForm,
  type ShippingInfoForm,
} from "@/features/tariff-calculator/schema/calculator-schema";
import {
  CalculateCustomsRequest,
  ShippingInfoRequest,
  CalculateTariffRequest,
} from "@/lib/api-client";

function sanitizeNumberString(value: string): string {
  return value
    .replace(/,/g, "") // remove thousands separators
    .replace(/[^0-9.\-]/g, "") // keep digits, dot, minus
    .trim();
}

function toNumberOrThrow(value: string, fieldName: string): number {
  const sanitized = sanitizeNumberString(value);
  const parsed = Number(sanitized);
  if (!Number.isFinite(parsed)) {
    throw new Error(`Invalid number for ${fieldName}`);
  }
  return parsed;
}

export function mapFormsToCalculateTariffRequest(
  product: ProductInfoForm,
  shipping: ShippingInfoForm
): CalculateTariffRequest {
  const htsCode = (product.htsCode || "").trim();
  if (!htsCode) {
    throw new Error("HTS code is required");
  }

  const customsValue = toNumberOrThrow(product.value, "customs value");
  const quantity = toNumberOrThrow(product.quantity, "quantity");

  // Note: Backend expects ISO3 codes (e.g., USA, CHN). Ensure your form supplies ISO3.
  const exportIso3 = product.originCountry.toUpperCase();
  const importIso3 = product.destinationCountry.toUpperCase();

  const request: CalculateTariffRequest = {
    importIso3,
    exportIso3,
    htsCode,
    customsValue,
    quantity,
  };

  if (product.tariffYear && product.tariffYear.trim() !== "") {
    const yearValue = Number(product.tariffYear);
    if (Number.isFinite(yearValue)) {
      request.year = yearValue;
    }
  }

  // Include quantity2 if provided (required by rate types 2, 3, 5, 6)
  if (product.quantity2 && product.quantity2.trim() !== '') {
    const quantity2 = toNumberOrThrow(product.quantity2, 'quantity2')
    if (quantity2 > 0) {
      request.quantity2 = quantity2
    }
  }

  // agreementName and rateTypeCode can be optionally set by the UI later
  return request;
}

export function mapFormsToShippingInfoRequest(
  product: ProductInfoForm,
  shipping: ShippingInfoForm,
  riskClass: "VERY_LOW" | "LOW" | "MEDIUM" | "HIGH" | "VERY_HIGH"
): ShippingInfoRequest {
  const tariffRequest = mapFormsToCalculateTariffRequest(product, shipping);

  // Validate and convert weightKg
  const weightKg = toNumberOrThrow(shipping.weightKg, "weightKg");
  if (!weightKg || weightKg <= 0) {
    throw new Error("Weight must be a positive number");
  }

  if (!shipping.shippingMethod) {
    throw new Error("Shipping method is required");
  }

  if (!shipping.volumeCubicMeters) {
    throw new Error("Volume is required");
  }

  const request: ShippingInfoRequest = {
    importIso3: tariffRequest.importIso3,
    exportIso3: tariffRequest.exportIso3,
    // Note: ShippingInfoRequest uses "transportMode" instead of "shippingMethod"
    transportMode: shipping.shippingMethod,
    volumeCubicMeters: toNumberOrThrow(shipping.volumeCubicMeters, "volume"),
    weightKg: weightKg,
    isHazardous: shipping.isHazardous == "yes",
    isRefrigerated: shipping.isRefrigerated == "yes",
    isFragile: shipping.isFragile == "yes",
    riskClass: riskClass || "MEDIUM",
  };
  return request;
}

export function mapFormsToCalculateCustomsRequest(
  product: ProductInfoForm,
  shipping: ShippingInfoForm,
): CalculateCustomsRequest {
  const tariffRequest = mapFormsToCalculateTariffRequest(product, shipping);

  const request: CalculateCustomsRequest = {
    importIso3: tariffRequest.importIso3,
    exportIso3: tariffRequest.exportIso3,
    htsCode: tariffRequest.htsCode,
    customsValue: tariffRequest.customsValue,
    transportMode: shipping.shippingMethod,
  };

  return request;
}

export function mapFormsToInsuranceInfoRequest(
  product: ProductInfoForm,
  shipping: ShippingInfoForm,
  riskClass: "VERY_LOW" | "LOW" | "MEDIUM" | "HIGH" | "VERY_HIGH"
) {
  const tariffRequest = mapFormsToCalculateTariffRequest(product, shipping);
  const shippingRequest = mapFormsToShippingInfoRequest(product, shipping, riskClass);

  return {
    importIso3: tariffRequest.importIso3,
    exportIso3: tariffRequest.exportIso3,
    htsCode: tariffRequest.htsCode,
    customsValue: tariffRequest.customsValue,
    transportMode: shippingRequest.transportMode,
    riskClass: riskClass || "MEDIUM",
    currency: product.currency || "USD",
    isHazardous: shippingRequest.isHazardous || false,
    isRefrigerated: shippingRequest.isRefrigerated || false,
    isFragile: shippingRequest.isFragile || false,
  };
}

export function mapFormsToRiskAssessRequest(
  product: ProductInfoForm,
  shipping: ShippingInfoForm
) {
  const tariffRequest = mapFormsToCalculateTariffRequest(product, shipping);

  return {
    importIso3: tariffRequest.importIso3,
    exportIso3: tariffRequest.exportIso3,
    htsCode: tariffRequest.htsCode,
    customsValue: tariffRequest.customsValue,
    transportMode: shipping.shippingMethod,
    currency: product.currency || "USD",
    isHazardous: shipping.isHazardous == "yes",
    isRefrigerated: shipping.isRefrigerated == "yes",
    isFragile: shipping.isFragile == "yes",
  };
}
