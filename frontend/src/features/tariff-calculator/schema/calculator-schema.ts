import { z } from 'zod'

export const productInfoSchema = z.object({
  productName: z.string().min(1, 'Product name is required'),
  productDescription: z.string().min(10, 'Description must be at least 10 characters'),
  hsCode: z.string().optional(),
  value: z.string().min(1, 'Product value is required'),
  currency: z.string().min(1, 'Currency is required'),
  weight: z.string().min(1, 'Weight is required'),
  weightUnit: z.enum(['kg', 'lbs']),
  quantity: z.string().min(1, 'Quantity is required'),
  quantityUnit: z.string().min(1, 'Quantity unit is required'),
})

export const shippingInfoSchema = z.object({
  originCountry: z.string().min(1, 'Origin country is required'),
  destinationCountry: z.string().min(1, 'Destination country is required'),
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
