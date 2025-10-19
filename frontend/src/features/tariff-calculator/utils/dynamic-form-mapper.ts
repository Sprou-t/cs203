// Utility to convert DynamicTariffForm data to your existing schemas
import { ProductInfoForm, ShippingInfoForm } from '@/features/tariff-calculator/schema/calculator-schema'

export interface DynamicTariffForm {
    importCountry: string
    exportCountry?: string
    htsCode: string
    customsValue: string
    quantity?: string
    quantity2?: string
    productName?: string
    productDescription?: string

    shippingMethod?: 'air' | 'sea' | 'land'
    volumeCubicMeters?: string
    weight?: number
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
    const primaryQuantity = data.quantity && data.quantity.trim() !== ''
        ? data.quantity
        : '0';
    const secondaryQuantity = data.quantity2 && data.quantity2.trim() !== ''
        ? data.quantity2
        : '0';
    const resolvedQuantity = primaryQuantity !== '0' ? primaryQuantity : secondaryQuantity;
    const productInfo: ProductInfoForm = {
        productName: data.productName || '',
        productDescription: data.productDescription || '',
        htsCode: data.htsCode,
        value: data.customsValue,
        currency: 'USD', // Default currency
        weight: data.weight ? data.weight.toString() : primaryQuantity,
        weightUnit: 'kg', // This would come from HTS metadata in real implementation
        quantity: resolvedQuantity,
        quantityUnit: 'pieces', // This would come from HTS metadata
        originCountry: data.exportCountry && data.exportCountry.trim().length > 0
            ? data.exportCountry
            : data.importCountry,
        destinationCountry: data.importCountry
    }


    // Map to ShippingInfoForm (with defaults)
    const shippingInfo: ShippingInfoForm = {
        shippingMethod: data.shippingMethod || 'sea', // Default method
        volumeCubicMeters: data.volumeCubicMeters || '1', // Default volume
        weightKg: data.weight ? data.weight.toString() : '1', // Default weight
        // Additional shipping info with defaults
        isHazardous: data.isHazardous || 'no',
        isRefrigerated: data.isRefrigerated || 'no',
        isFragile: data.isFragile || 'no'
    }

    return { productInfo, shippingInfo }
}
