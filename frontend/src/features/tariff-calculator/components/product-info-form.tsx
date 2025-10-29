'use client'

import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { ProductInfoForm, productInfoSchema } from '../schema/calculator-schema'
import { Package, DollarSign, Weight, Hash, MapPin } from 'lucide-react'
import { HtsAutocomplete } from './hts-autocomplete'
import { useTheme } from 'next-themes'
import { useEffect, useState, useMemo } from 'react'

interface ProductInfoFormProps {
  onSubmit: (data: ProductInfoForm) => void
  initialData?: Partial<ProductInfoForm>
}

export function ProductInfoFormComponent({ onSubmit, initialData }: ProductInfoFormProps) {
  const { resolvedTheme } = useTheme()
  const [isClient, setIsClient] = useState(false)

  useEffect(() => {
    setIsClient(true)
  }, [])

  const isDark = isClient ? resolvedTheme === 'dark' : true

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
    setValue,
    watch
  } = useForm<ProductInfoForm>({
    resolver: zodResolver(productInfoSchema),
    defaultValues: {
      ...initialData,
      currency: initialData?.currency || 'USD',
      weightUnit: initialData?.weightUnit || 'kg',
      quantityUnit: initialData?.quantityUnit || 'pieces'
    }
  })

  const watchedValues = useMemo(() => watch(), [watch])
  const productName = watchedValues.productName || ''
  const productDescription = watchedValues.productDescription || ''
  const originCountry = watchedValues.originCountry || ''
  const destinationCountry = watchedValues.destinationCountry || ''

  const currencies = [
    { value: 'USD', label: 'USD' },
    { value: 'EUR', label: 'EUR' },
    { value: 'GBP', label: 'GBP' },
    { value: 'CAD', label: 'CAD' },
    { value: 'AUD', label: 'AUD' },
    { value: 'JPY', label: 'JPY' },
    { value: 'CNY', label: 'CNY' },
    { value: 'SGD', label: 'SGD' },
  ]

  const countries = [
    { value: 'USA', label: 'USA - United States' },
    { value: 'CHN', label: 'CHN - China' },
    { value: 'CAN', label: 'CAN - Canada' },
    { value: 'MEX', label: 'MEX - Mexico' },
    { value: 'BRA', label: 'BRA - Brazil' },
    { value: 'DEU', label: 'DEU - Germany' },
    { value: 'GBR', label: 'GBR - United Kingdom' },
    { value: 'FRA', label: 'FRA - France' },
    { value: 'JPN', label: 'JPN - Japan' },
    { value: 'KOR', label: 'KOR - South Korea' },
    { value: 'IND', label: 'IND - India' },
    { value: 'ITA', label: 'ITA - Italy' },
    { value: 'AUS', label: 'AUS - Australia' },
    { value: 'SGP', label: 'SGP - Singapore' },
    { value: 'AFG', label: 'AFG - Afghanistan' },
  ]

  const quantityUnits = [
    { value: 'pieces', label: 'Pieces' },
    { value: 'units', label: 'Units' },
    { value: 'dozen', label: 'Dozen' },
    { value: 'pairs', label: 'Pairs' },
    { value: 'sets', label: 'Sets' },
    { value: 'cartons', label: 'Cartons' },
  ]

  const fillProductTestData = () => {
    setValue('productName', 'Coffee, not roasted, not decaffeinated')
    setValue('productDescription', 'High quality arabica coffee beans')
    setValue('originCountry', 'BRA')
    setValue('destinationCountry', 'USA')
    setValue('htsCode', '0901110000')
    setValue('value', '25000')
    setValue('currency', 'USD')
    setValue('weight', '10000')
    setValue('weightUnit', 'kg')
    setValue('quantity', '100')
    setValue('quantityUnit', 'bags')
  }

  // Common Tailwind classes
  const inputClasses = `w-full px-3 py-3 text-sm rounded-lg border transition-all duration-300 outline-none focus:border-cyan-500 ${
    isDark ? 'bg-gray-800 border-gray-600 text-white' : 'bg-white border-gray-300 text-gray-900'
  }`

  const selectClasses = `w-full px-3 py-3 pr-10 text-sm rounded-lg border transition-all duration-300 outline-none appearance-none focus:border-cyan-500 ${
    isDark ? 'bg-gray-800 border-gray-600 text-white' : 'bg-white border-gray-300 text-gray-900'
  }`

  const labelClasses = `block text-sm font-medium mb-2 ${
    isDark ? 'text-gray-200' : 'text-gray-700'
  }`

  const errorClasses = 'text-red-500 text-xs mt-1'

  const getErrorBorder = (hasError: boolean) => hasError ? 'border-red-500' : ''

  return (
    <div
      className={`rounded-lg border p-6 max-w-full ${
        isDark ? 'bg-gray-800 border-gray-600' : 'bg-white border-gray-200'
      }`}
    >
      <div className="flex items-center justify-between gap-3 mb-6 flex-wrap">
        <div className="flex items-center gap-3">
          <div className="w-10 h-10 bg-cyan-500 rounded-lg flex items-center justify-center flex-shrink-0">
            <Package className="w-5 h-5 text-white" />
          </div>
          <div>
            <h2
              className={`text-xl font-semibold m-0 ${
                isDark ? 'text-white' : 'text-gray-900'
              }`}
            >
              Product Information
            </h2>
            <p
              className={`text-sm m-0 ${
                isDark ? 'text-gray-400' : 'text-gray-500'
              }`}
            >
              Enter details about your product
            </p>
          </div>
        </div>

        <button
          type="button"
          onClick={fillProductTestData}
          className={`px-4 py-3 text-sm font-medium rounded-lg border transition-all duration-300 flex-shrink-0 hover:opacity-80 ${
            isDark
              ? 'bg-gray-600 text-gray-200 border-gray-500'
              : 'bg-gray-100 text-gray-700 border-gray-300'
          }`}
        >
          Fill Test Data
        </button>
      </div>

      <form onSubmit={handleSubmit(onSubmit)}>
        {/* Product Name - Optional */}
        <div className="mb-6">
          <label className={labelClasses}>Product Name (Optional)</label>
          <input
            {...register('productName')}
            className={`${inputClasses} ${getErrorBorder(!!errors.productName)}`}
            placeholder="e.g., Wireless Bluetooth Headphones"
          />
          {errors.productName && <p className={errorClasses}>{errors.productName.message}</p>}
        </div>

        {/* Product Description - Optional */}
        <div className="mb-6">
          <label className={labelClasses}>Product Description (Optional)</label>
          <textarea
            {...register('productDescription')}
            rows={3}
            className={`${inputClasses} ${getErrorBorder(!!errors.productDescription)} resize-y min-h-[80px]`}
            placeholder="Optional: Detailed description of the product including materials, features, and specifications..."
          />
          {errors.productDescription && <p className={errorClasses}>{errors.productDescription.message}</p>}
        </div>

        {/* Countries Section */}
        <div className="flex gap-4 mb-6 items-start">
          <div className="flex-1">
            <label className={labelClasses}>Origin Country *</label>
            <div className="relative">
              <MapPin className={`absolute left-3 top-1/2 transform -translate-y-1/2 w-4 h-4 pointer-events-none ${
                isDark ? 'text-gray-400' : 'text-gray-500'
              }`} />
              <select
                {...register('originCountry')}
                className={`${selectClasses} ${getErrorBorder(!!errors.originCountry)} pl-10`}
              >
                <option value="">Select origin country...</option>
                {countries.map((country) => (
                  <option key={country.value} value={country.value}>
                    {country.label}
                  </option>
                ))}
              </select>
            </div>
            {errors.originCountry && <p className={errorClasses}>{errors.originCountry.message}</p>}
          </div>

          <div className="flex-1">
            <label className={labelClasses}>Destination Country *</label>
            <div className="relative">
              <MapPin className={`absolute left-3 top-1/2 transform -translate-y-1/2 w-4 h-4 pointer-events-none ${
                isDark ? 'text-gray-400' : 'text-gray-500'
              }`} />
              <select
                {...register('destinationCountry')}
                className={`${selectClasses} ${getErrorBorder(!!errors.destinationCountry)} pl-10`}
              >
                <option value="">Select destination country...</option>
                {countries.map((country) => (
                  <option key={country.value} value={country.value}>
                    {country.label}
                  </option>
                ))}
              </select>
            </div>
            {errors.destinationCountry && <p className={errorClasses}>{errors.destinationCountry.message}</p>}
          </div>
        </div>

        {/* HTS Code */}
        <div className="mb-6">
          <label className={labelClasses}>HTS Code *</label>
          <HtsAutocomplete
            value={watchedValues.htsCode || ''}
            onChange={(value) => setValue('htsCode', value)}
            productName={productName}
            productDescription={productDescription}
            destinationCountry={destinationCountry}
            originCountry={originCountry}
            placeholder="Enter HTS code or let us suggest based on your product..."
            error={errors.htsCode?.message}
          />
          {errors.htsCode && <p className={errorClasses}>{errors.htsCode.message}</p>}
        </div>

        {/* Value and Currency Row */}
        <div className="flex gap-4 mb-6 items-start">
          <div className="flex-[2]">
            <label className={labelClasses}>Product Value *</label>
            <div className="relative">
              <DollarSign className={`absolute left-3 top-1/2 transform -translate-y-1/2 w-4 h-4 pointer-events-none ${
                isDark ? 'text-gray-400' : 'text-gray-500'
              }`} />
              <input
                {...register('value')}
                type="number"
                step="0.01"
                min="0"
                className={`${inputClasses} ${getErrorBorder(!!errors.value)} pl-10`}
                placeholder="0.00"
              />
            </div>
            {errors.value && <p className={errorClasses}>{errors.value.message}</p>}
          </div>

          <div className="flex-1 min-w-[100px]">
            <label className={labelClasses}>Currency *</label>
            <select
              {...register('currency')}
              className={`${selectClasses} ${getErrorBorder(!!errors.currency)}`}
            >
              {currencies.map((currency) => (
                <option key={currency.value} value={currency.value}>
                  {currency.label}
                </option>
              ))}
            </select>
            {errors.currency && <p className={errorClasses}>{errors.currency.message}</p>}
          </div>
        </div>

        {/* Weight Row */}
        <div className="flex gap-4 mb-6 items-start">
          <div className="flex-[2]">
            <label className={labelClasses}>Weight *</label>
            <div className="relative">
              <Weight className={`absolute left-3 top-1/2 transform -translate-y-1/2 w-4 h-4 pointer-events-none ${
                isDark ? 'text-gray-400' : 'text-gray-500'
              }`} />
              <input
                {...register('weight')}
                type="number"
                step="0.01"
                min="0"
                className={`${inputClasses} ${getErrorBorder(!!errors.weight)} pl-10`}
                placeholder="0.00"
              />
            </div>
            {errors.weight && <p className={errorClasses}>{errors.weight.message}</p>}
          </div>

          <div className="flex-1 min-w-[80px]">
            <label className={labelClasses}>Unit</label>
            <select
              {...register('weightUnit')}
              className={`${selectClasses} ${getErrorBorder(!!errors.weightUnit)}`}
            >
              <option value="kg">kg</option>
              <option value="lbs">lbs</option>
            </select>
            {errors.weightUnit && <p className={errorClasses}>{errors.weightUnit.message}</p>}
          </div>
        </div>

        {/* Quantity Row */}
        <div className="flex gap-4 mb-6 items-start">
          <div className="flex-[2]">
            <label className={labelClasses}>Quantity *</label>
            <div className="relative">
              <Hash className={`absolute left-3 top-1/2 transform -translate-y-1/2 w-4 h-4 pointer-events-none ${
                isDark ? 'text-gray-400' : 'text-gray-500'
              }`} />
              <input
                {...register('quantity')}
                type="number"
                min="1"
                className={`${inputClasses} ${getErrorBorder(!!errors.quantity)} pl-10`}
                placeholder="1"
              />
            </div>
            {errors.quantity && <p className={errorClasses}>{errors.quantity.message}</p>}
          </div>

          <div className="flex-1 min-w-[120px]">
            <label className={labelClasses}>Unit *</label>
            <select
              {...register('quantityUnit')}
              className={`${selectClasses} ${getErrorBorder(!!errors.quantityUnit)}`}
            >
              {quantityUnits.map((unit) => (
                <option key={unit.value} value={unit.value}>
                  {unit.label}
                </option>
              ))}
            </select>
            {errors.quantityUnit && <p className={errorClasses}>{errors.quantityUnit.message}</p>}
          </div>
        </div>

        {/* Submit Button */}
        <button
          type="submit"
          disabled={isSubmitting}
          className={`w-full px-6 py-3 text-sm font-medium rounded-lg border-none transition-all duration-300 mt-4 ${
            isSubmitting
              ? 'bg-gray-500 cursor-not-allowed'
              : 'bg-cyan-500 hover:bg-cyan-600 cursor-pointer'
          } text-white`}
        >
          {isSubmitting ? 'Processing...' : 'Continue to Shipping Info'}
        </button>
      </form>
    </div>
  )
}