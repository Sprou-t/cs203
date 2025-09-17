// Utility to convert DynamicTariffForm data to your existing schemas
import { ProductInfoForm, ShippingInfoForm } from '@/features/tariff-calculator/schema/calculator-schema'

export interface DynamicTariffForm {
    importCountry: string
    exportCountry: string
    htsCode: string
    customsValue: string
    quantity?: string
    quantity2?: string
    productName?: string
    productDescription?: string
}

export function mapDynamicFormToSchemas(data: DynamicTariffForm): {
    productInfo: ProductInfoForm
    shippingInfo: ShippingInfoForm
} {
    // Map to ProductInfoForm
    const productInfo: ProductInfoForm = {
        productName: data.productName || '',
        productDescription: data.productDescription || '',
        htsCode: data.htsCode,
        value: data.customsValue,
        currency: 'USD', // Default currency
        weight: data.quantity || '0',
        weightUnit: 'kg', // This would come from HTS metadata in real implementation
        quantity: data.quantity2 || '0',
        quantityUnit: 'pieces', // This would come from HTS metadata
        originCountry: data.exportCountry,
        destinationCountry: data.importCountry
    }

    // Map to ShippingInfoForm (with defaults)
    const shippingInfo: ShippingInfoForm = {
        shippingMethod: 'air',
        incoterms: 'CIF' // Common default for imports
    }

    return { productInfo, shippingInfo }
}