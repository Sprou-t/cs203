import { type ProductInfoForm, type ShippingInfoForm } from '@/features/tariff-calculator/schema/calculator-schema'
import { type CalculateTariffRequest } from '@/lib/api-client'

function sanitizeNumberString(value: string): string {
  return value
    .replace(/,/g, '') // remove thousands separators
    .replace(/[^0-9.\-]/g, '') // keep digits, dot, minus
    .trim()
}

function toNumberOrThrow(value: string, fieldName: string): number {
  const sanitized = sanitizeNumberString(value)
  const parsed = Number(sanitized)
  if (!Number.isFinite(parsed)) {
    throw new Error(`Invalid number for ${fieldName}`)
  }
  return parsed
}

export function mapFormsToCalculateTariffRequest(
  product: ProductInfoForm,
  shipping: ShippingInfoForm
): CalculateTariffRequest {
  const htsCode = (product.htsCode || '').trim()
  if (!htsCode) {
    throw new Error('HTS code is required')
  }

  const customsValue = toNumberOrThrow(product.value, 'customs value')
  const quantity = toNumberOrThrow(product.quantity, 'quantity')

  // Note: Backend expects ISO3 codes (e.g., USA, CHN). Ensure your form supplies ISO3.
  const exportIso3 = shipping.originCountry.toUpperCase()
  const importIso3 = shipping.destinationCountry.toUpperCase()

  const request: CalculateTariffRequest = {
    importIso3,
    exportIso3,
    htsCode,
    customsValue,
    quantity,
  }

  // quantity2 is optional and depends on HTS/rate types; leave undefined for now
  // agreementName and rateTypeCode can be optionally set by the UI later

  return request
}


