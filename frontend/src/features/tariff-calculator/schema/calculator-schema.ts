import { z } from 'zod'

export const productInfoSchema = z.object({
  productName: z.string().optional(),
  productDescription: z.string().optional(),
  htsCode: z.string()
    .min(1, 'HTS code is required')
    .regex(/^\d{6,10}$/,
      'HTS code must be 6-10 digits'),
  value: z.string()
    .min(1, 'Product value is required')
    .regex(/^\s*-?(\d{1,3}(,\d{3})*|\d+)(\.\d+)?\s*$/,
      'Enter a valid number (e.g., 1000 or 1,000.50)'),
  currency: z.string().min(1, 'Currency is required'),
  weight: z.string()
    .min(1, 'Weight is required')
    .regex(/^\s*-?(\d{1,3}(,\d{3})*|\d+)(\.\d+)?\s*$/,
      'Enter a valid number (e.g., 1000 or 1,000.50)'),
  weightUnit: z.enum(['kg', 'lbs']),
  quantity: z.string()
    .min(1, 'Quantity is required')
    .regex(/^\s*-?(\d{1,3}(,\d{3})*|\d+)(\.\d+)?\s*$/,
      'Enter a valid number (e.g., 100 or 1,000.00)'),
  quantityUnit: z.string().min(1, 'Quantity unit is required'),
})

export const shippingInfoSchema = z.object({
  originCountry: z.string()
    .min(1, 'Origin country is required')
    .regex(/^[A-Za-z]{3}$/,
      'Use ISO3 country code (e.g., USA, CHN)')
    .transform((s) => s.toUpperCase()),
  destinationCountry: z.string()
    .min(1, 'Destination country is required')
    .regex(/^[A-Za-z]{3}$/,
      'Use ISO3 country code (e.g., USA, CHN)')
    .transform((s) => s.toUpperCase()),
  shippingMethod: z.enum(['air', 'sea', 'land', 'express']),
  incoterms: z.enum(['EXW', 'FCA', 'CPT', 'CIP', 'DAP', 'DPU', 'DDP', 'FAS', 'FOB', 'CFR', 'CIF']),
})

export const calculatorFormSchema = z.object({
  productInfo: productInfoSchema,
  shippingInfo: shippingInfoSchema,
})

export type ProductInfoForm = z.infer<typeof productInfoSchema>
export type ShippingInfoForm = z.infer<typeof shippingInfoSchema>
export type CalculatorForm = z.infer<typeof calculatorFormSchema>
