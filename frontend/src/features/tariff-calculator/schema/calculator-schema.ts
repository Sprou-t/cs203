import { z } from 'zod'

export const productInfoSchema = z.object({
  productName: z.string().optional(),
  productDescription: z.string().optional(),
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
  htsCode: z.string()
    .min(1, 'HTS code is required')
    .regex(/^\d{6,10}$/,
      'HTS code must be 6-10 digits'),
  tariffYear: z.string()
    .optional()
    .refine((value) => !value || /^\d{4}$/.test(value), {
      message: 'Select a valid year',
    }),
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
  // Optional secondary quantity for tariff rate types that require it (e.g., rate type 2, 3, 5, 6)
  quantity2: z.string()
    .regex(/^\s*-?(\d{1,3}(,\d{3})*|\d+)(\.\d+)?\s*$/,
      'Enter a valid number (e.g., 100 or 1,000.00)')
    .optional(),
})

export const shippingInfoSchema = z.object({
  shippingMethod: z.enum(['air', 'sea', 'land']),
  volumeCubicMeters: z.string()
    .min(1, 'Volume is required')
    .regex(/^\s*-?(\d{1,3}(,\d{3})*|\d+)(\.\d+)?\s*$/,
      'Enter a valid number (e.g., 100 or 1,000.50)'),
  weightKg: z.string()
    .min(1, 'Weight is required')
    .regex(/^\s*-?(\d{1,3}(,\d{3})*|\d+)(\.\d+)?\s*$/,
      'Enter a valid number (e.g., 100 or 1,000.50)'),
  // Special handling requirements
  isHazardous: z.enum(['yes', 'no']).default('no'),
  isRefrigerated: z.enum(['yes', 'no']).default('no'),
  isFragile: z.enum(['yes', 'no']).default('no'),
})

export const calculatorFormSchema = z.object({
  productInfo: productInfoSchema,
  shippingInfo: shippingInfoSchema,
})

export type ProductInfoForm = z.infer<typeof productInfoSchema>
export type ShippingInfoForm = z.infer<typeof shippingInfoSchema>
export type CalculatorForm = z.infer<typeof calculatorFormSchema>
