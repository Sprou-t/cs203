// Utility to convert DynamicTariffForm data to your existing schemas
import { ProductInfoForm, ShippingInfoForm } from '@/features/tariff-calculator/schema/calculator-schema'

export interface DynamicTariffForm {
    importCountry: string
    exportCountry?: string
    htsCode: string
    customsValue?: string  // Optional initially, but validated conditionally before submission
    quantity?: string
    quantity2?: string
    tariffYear?: string
    productName?: string
    productDescription?: string

    shippingMethod?: 'air' | 'sea' | 'land'
    volumeCubicMeters?: string
    weightKg?: string
    weightUnit?: 'kg' | 'lbs'
    currency?: string
    // Additional shipping info
    isHazardous?: 'yes' | 'no'
    isRefrigerated?: 'yes' | 'no'
    isFragile?: 'yes' | 'no'
}

export function mapDynamicFormToSchemas(data: DynamicTariffForm): {
    productInfo: ProductInfoForm
    shippingInfo: ShippingInfoForm
} {
    // Map to ProductInfoForm
    // Extract Q1 and Q2 separately - don't fall back from Q1 to Q2
    const primaryQuantity = data.quantity && data.quantity.trim() !== ''
        ? data.quantity
        : '1'; // Default to 1 if not provided (API requires at least Q1)
    const secondaryQuantity = data.quantity2 && data.quantity2.trim() !== ''
        ? data.quantity2
        : undefined; // Q2 is truly optional

    const normalizedWeight = data.weightKg && data.weightKg.trim().length > 0
        ? data.weightKg
        : primaryQuantity

    const productInfo: ProductInfoForm = {
        productName: data.productName || '',
        productDescription: data.productDescription || '',
        htsCode: data.htsCode,
        value: data.customsValue || '0', // Default to '0' if not provided (will be validated later)
        currency: 'USD', // Default currency
        weight: normalizedWeight,
        weightUnit: 'kg', // This would come from HTS metadata in real implementation
        quantity: primaryQuantity,
        quantity2: secondaryQuantity, // Preserve Q2 separately
        quantityUnit: 'pieces', // This would come from HTS metadata
        originCountry: data.exportCountry && data.exportCountry.trim().length > 0
            ? data.exportCountry
            : data.importCountry,
        destinationCountry: data.importCountry,
        tariffYear: data.tariffYear,
    }


    // Map to ShippingInfoForm (with defaults)
    const shippingInfo: ShippingInfoForm = {
        shippingMethod: data.shippingMethod || 'sea', // Default method
        volumeCubicMeters: data.volumeCubicMeters && data.volumeCubicMeters.trim().length > 0
            ? data.volumeCubicMeters
            : '1', // Default volume
        weightKg: normalizedWeight || '1', // Default weight
        // Additional shipping info with defaults
        isHazardous: data.isHazardous || 'no',
        isRefrigerated: data.isRefrigerated || 'no',
        isFragile: data.isFragile || 'no'
    }

    return { productInfo, shippingInfo }
}
