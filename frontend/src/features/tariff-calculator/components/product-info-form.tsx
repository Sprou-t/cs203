'use client'

import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { ProductInfoForm, productInfoSchema } from '../schema/calculator-schema'
import { Search, Package, DollarSign, Weight, Hash } from 'lucide-react'
import { useTheme } from 'next-themes'
import { useEffect, useState } from 'react'

interface ProductInfoFormProps {
  onSubmit: (data: ProductInfoForm) => void
  initialData?: Partial<ProductInfoForm>
}

export function ProductInfoFormComponent({ onSubmit, initialData }: ProductInfoFormProps) {
  const { resolvedTheme } = useTheme()
  const [mounted, setMounted] = useState(false)

  useEffect(() => {
    setMounted(true)
  }, [])

  const isDark = mounted ? resolvedTheme === 'dark' : true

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
      currency: initialData?.currency || 'USD',        // Default to USD
      weightUnit: initialData?.weightUnit || 'kg',     // Default to kg
      quantityUnit: initialData?.quantityUnit || 'pieces' // Default to pieces
    }
  })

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

  const quantityUnits = [
    { value: 'pieces', label: 'Pieces' },
    { value: 'units', label: 'Units' },
    { value: 'dozen', label: 'Dozen' },
    { value: 'pairs', label: 'Pairs' },
    { value: 'sets', label: 'Sets' },
    { value: 'cartons', label: 'Cartons' },
  ]

  const handleHSCodeLookup = () => {
    alert('HS Code lookup - will integrate with backend')
  }

  const inputStyle = {
    width: '100%',
    padding: '0.75rem',
    borderRadius: '0.5rem',
    border: `1px solid ${isDark ? '#374151' : '#d1d5db'}`,
    backgroundColor: isDark ? '#1f2937' : '#ffffff',
    color: isDark ? '#ffffff' : '#1f2937',
    fontSize: '0.875rem',
    transition: 'all 0.3s ease',
    outline: 'none',
    boxSizing: 'border-box'
  }

  const selectStyle = {
    width: '100%',
    padding: '0.75rem',
    paddingRight: '2.5rem',
    borderRadius: '0.5rem',
    border: `1px solid ${isDark ? '#374151' : '#d1d5db'}`,
    backgroundColor: isDark ? '#1f2937' : '#ffffff',
    color: isDark ? '#ffffff' : '#1f2937',
    fontSize: '0.875rem',
    transition: 'all 0.3s ease',
    outline: 'none',
    boxSizing: 'border-box',
    appearance: 'none',
    backgroundImage: `url("data:image/svg+xml;charset=UTF-8,%3csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='none' stroke='${isDark ? '%23ffffff' : '%23374151'}' stroke-width='2' stroke-linecap='round' stroke-linejoin='round'%3e%3cpolyline points='6,9 12,15 18,9'%3e%3c/polyline%3e%3c/svg%3e")`,
    backgroundRepeat: 'no-repeat',
    backgroundPosition: 'right 0.75rem center',
    backgroundSize: '1rem'
  }

  const errorStyle = {
    color: '#ef4444',
    fontSize: '0.75rem',
    marginTop: '0.25rem'
  }

  const labelStyle = {
    color: isDark ? '#e5e7eb' : '#374151',
    fontSize: '0.875rem',
    fontWeight: '500',
    marginBottom: '0.5rem',
    display: 'block'
  }

  return (
    <div 
      style={{
        backgroundColor: isDark ? '#1f2937' : '#ffffff',
        borderRadius: '0.5rem',
        border: `1px solid ${isDark ? '#374151' : '#e5e7eb'}`,
        padding: '1.5rem',
        maxWidth: '100%',
        boxSizing: 'border-box'
      }}
    >
      <div style={{ 
        display: 'flex', 
        alignItems: 'center', 
        gap: '0.75rem', 
        marginBottom: '1.5rem',
        flexWrap: 'wrap'
      }}>
        <div 
          style={{
            width: '2.5rem',
            height: '2.5rem',
            backgroundColor: '#06b6d4',
            borderRadius: '0.5rem',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            flexShrink: 0
          }}
        >
          <Package style={{ width: '1.25rem', height: '1.25rem', color: '#ffffff' }} />
        </div>
        <div>
          <h2 
            style={{ 
              fontSize: '1.25rem', 
              fontWeight: '600', 
              color: isDark ? '#ffffff' : '#1f2937',
              margin: 0
            }}
          >
            Product Information
          </h2>
          <p style={{ 
            color: isDark ? '#9ca3af' : '#6b7280', 
            fontSize: '0.875rem',
            margin: 0
          }}>
            Enter details about your product
          </p>
        </div>
      </div>

      <form onSubmit={handleSubmit(onSubmit)}>
        {/* Product Name */}
        <div style={{ marginBottom: '1.5rem' }}>
          <label style={labelStyle}>Product Name *</label>
          <input
            {...register('productName')}
            style={{
              ...inputStyle,
              borderColor: errors.productName ? '#ef4444' : (isDark ? '#374151' : '#d1d5db')
            }}
            placeholder="e.g., Wireless Bluetooth Headphones"
            onFocus={(e) => e.target.style.borderColor = '#06b6d4'}
            onBlur={(e) => e.target.style.borderColor = errors.productName ? '#ef4444' : (isDark ? '#374151' : '#d1d5db')}
          />
          {errors.productName && <p style={errorStyle}>{errors.productName.message}</p>}
        </div>

        {/* Product Description - Optional */}
        <div style={{ marginBottom: '1.5rem' }}>
          <label style={labelStyle}>Product Description (Optional)</label>
          <textarea
            {...register('productDescription')}
            rows={3}
            style={{
              ...inputStyle,
              borderColor: errors.productDescription ? '#ef4444' : (isDark ? '#374151' : '#d1d5db'),
              resize: 'vertical',
              minHeight: '80px'
            }}
            placeholder="Optional: Detailed description of the product including materials, features, and specifications..."
            onFocus={(e) => e.target.style.borderColor = '#06b6d4'}
            onBlur={(e) => e.target.style.borderColor = errors.productDescription ? '#ef4444' : (isDark ? '#374151' : '#d1d5db')}
          />
          {errors.productDescription && <p style={errorStyle}>{errors.productDescription.message}</p>}
        </div>

        {/* HS Code */}
        <div style={{ marginBottom: '1.5rem' }}>
          <label style={labelStyle}>HS Code (Optional)</label>
          <div style={{ 
            display: 'flex', 
            gap: '0.5rem',
            width: '100%',
            boxSizing: 'border-box'
          }}>
            <input
              {...register('hsCode')}
              style={{
                ...inputStyle,
                flex: '1'
              }}
              placeholder="e.g., 8518.30.20"
              onFocus={(e) => e.target.style.borderColor = '#06b6d4'}
              onBlur={(e) => e.target.style.borderColor = isDark ? '#374151' : '#d1d5db'}
            />
            <button
              type="button"
              onClick={handleHSCodeLookup}
              style={{
                padding: '0.75rem',
                backgroundColor: isDark ? '#374151' : '#f3f4f6',
                border: `1px solid ${isDark ? '#4b5563' : '#d1d5db'}`,
                borderRadius: '0.5rem',
                color: isDark ? '#e5e7eb' : '#374151',
                cursor: 'pointer',
                transition: 'all 0.3s ease',
                flexShrink: 0,
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center'
              }}
              onMouseEnter={(e) => e.currentTarget.style.backgroundColor = isDark ? '#4b5563' : '#e5e7eb'}
              onMouseLeave={(e) => e.currentTarget.style.backgroundColor = isDark ? '#374151' : '#f3f4f6'}
            >
              <Search style={{ width: '1rem', height: '1rem' }} />
            </button>
          </div>
          <p style={{ 
            color: isDark ? '#9ca3af' : '#6b7280', 
            fontSize: '0.75rem', 
            marginTop: '0.25rem',
            margin: '0.25rem 0 0 0'
          }}>
            Leave empty to search by product description
          </p>
        </div>

        {/* Value and Currency Row - USD Default */}
        <div style={{ 
          display: 'flex',
          gap: '1rem',
          marginBottom: '1.5rem',
          alignItems: 'flex-start'
        }}>
          <div style={{ flex: '2' }}>
            <label style={labelStyle}>Product Value *</label>
            <div style={{ position: 'relative' }}>
              <DollarSign 
                style={{ 
                  position: 'absolute', 
                  left: '0.75rem', 
                  top: '50%', 
                  transform: 'translateY(-50%)', 
                  width: '1rem', 
                  height: '1rem', 
                  color: isDark ? '#9ca3af' : '#6b7280',
                  pointerEvents: 'none'
                }} 
              />
              <input
                {...register('value')}
                type="number"
                step="0.01"
                min="0"
                style={{
                  ...inputStyle,
                  paddingLeft: '2.5rem',
                  borderColor: errors.value ? '#ef4444' : (isDark ? '#374151' : '#d1d5db')
                }}
                placeholder="0.00"
                onFocus={(e) => e.target.style.borderColor = '#06b6d4'}
                onBlur={(e) => e.target.style.borderColor = errors.value ? '#ef4444' : (isDark ? '#374151' : '#d1d5db')}
              />
            </div>
            {errors.value && <p style={errorStyle}>{errors.value.message}</p>}
          </div>

          <div style={{ flex: '1', minWidth: '100px' }}>
            <label style={labelStyle}>Currency *</label>
            <select
              {...register('currency')}
              style={{
                ...selectStyle,
                borderColor: errors.currency ? '#ef4444' : (isDark ? '#374151' : '#d1d5db')
              }}
              onFocus={(e) => e.target.style.borderColor = '#06b6d4'}
              onBlur={(e) => e.target.style.borderColor = errors.currency ? '#ef4444' : (isDark ? '#374151' : '#d1d5db')}
            >
              {currencies.map((currency) => (
                <option 
                  key={currency.value} 
                  value={currency.value}
                  style={{
                    backgroundColor: isDark ? '#1f2937' : '#ffffff',
                    color: isDark ? '#ffffff' : '#1f2937'
                  }}
                >
                  {currency.label}
                </option>
              ))}
            </select>
            {errors.currency && <p style={errorStyle}>{errors.currency.message}</p>}
          </div>
        </div>

        {/* Weight Row - kg Default */}
        <div style={{ 
          display: 'flex',
          gap: '1rem',
          marginBottom: '1.5rem',
          alignItems: 'flex-start'
        }}>
          <div style={{ flex: '2' }}>
            <label style={labelStyle}>Weight *</label>
            <div style={{ position: 'relative' }}>
              <Weight 
                style={{ 
                  position: 'absolute', 
                  left: '0.75rem', 
                  top: '50%', 
                  transform: 'translateY(-50%)', 
                  width: '1rem', 
                  height: '1rem', 
                  color: isDark ? '#9ca3af' : '#6b7280',
                  pointerEvents: 'none'
                }} 
              />
              <input
                {...register('weight')}
                type="number"
                step="0.01"
                min="0"
                style={{
                  ...inputStyle,
                  paddingLeft: '2.5rem',
                  borderColor: errors.weight ? '#ef4444' : (isDark ? '#374151' : '#d1d5db')
                }}
                placeholder="0.00"
                onFocus={(e) => e.target.style.borderColor = '#06b6d4'}
                onBlur={(e) => e.target.style.borderColor = errors.weight ? '#ef4444' : (isDark ? '#374151' : '#d1d5db')}
              />
            </div>
            {errors.weight && <p style={errorStyle}>{errors.weight.message}</p>}
          </div>

          <div style={{ flex: '1', minWidth: '80px' }}>
            <label style={labelStyle}>Unit</label>
            <select
              {...register('weightUnit')}
              style={{
                ...selectStyle,
                borderColor: errors.weightUnit ? '#ef4444' : (isDark ? '#374151' : '#d1d5db')
              }}
              onFocus={(e) => e.target.style.borderColor = '#06b6d4'}
              onBlur={(e) => e.target.style.borderColor = errors.weightUnit ? '#ef4444' : (isDark ? '#374151' : '#d1d5db')}
            >
              <option 
                value="kg"
                style={{
                  backgroundColor: isDark ? '#1f2937' : '#ffffff',
                  color: isDark ? '#ffffff' : '#1f2937'
                }}
              >
                kg
              </option>
              <option 
                value="lbs"
                style={{
                  backgroundColor: isDark ? '#1f2937' : '#ffffff',
                  color: isDark ? '#ffffff' : '#1f2937'
                }}
              >
                lbs
              </option>
            </select>
            {errors.weightUnit && <p style={errorStyle}>{errors.weightUnit.message}</p>}
          </div>
        </div>

        {/* Quantity Row - Pieces Default */}
        <div style={{ 
          display: 'flex',
          gap: '1rem',
          marginBottom: '1.5rem',
          alignItems: 'flex-start'
        }}>
          <div style={{ flex: '2' }}>
            <label style={labelStyle}>Quantity *</label>
            <div style={{ position: 'relative' }}>
              <Hash 
                style={{ 
                  position: 'absolute', 
                  left: '0.75rem', 
                  top: '50%', 
                  transform: 'translateY(-50%)', 
                  width: '1rem', 
                  height: '1rem', 
                  color: isDark ? '#9ca3af' : '#6b7280',
                  pointerEvents: 'none'
                }} 
              />
              <input
                {...register('quantity')}
                type="number"
                min="1"
                style={{
                  ...inputStyle,
                  paddingLeft: '2.5rem',
                  borderColor: errors.quantity ? '#ef4444' : (isDark ? '#374151' : '#d1d5db')
                }}
                placeholder="1"
                onFocus={(e) => e.target.style.borderColor = '#06b6d4'}
                onBlur={(e) => e.target.style.borderColor = errors.quantity ? '#ef4444' : (isDark ? '#374151' : '#d1d5db')}
              />
            </div>
            {errors.quantity && <p style={errorStyle}>{errors.quantity.message}</p>}
          </div>

          <div style={{ flex: '1', minWidth: '120px' }}>
            <label style={labelStyle}>Unit *</label>
            <select
              {...register('quantityUnit')}
              style={{
                ...selectStyle,
                borderColor: errors.quantityUnit ? '#ef4444' : (isDark ? '#374151' : '#d1d5db')
              }}
              onFocus={(e) => e.target.style.borderColor = '#06b6d4'}
              onBlur={(e) => e.target.style.borderColor = errors.quantityUnit ? '#ef4444' : (isDark ? '#374151' : '#d1d5db')}
            >
              {quantityUnits.map((unit) => (
                <option 
                  key={unit.value} 
                  value={unit.value}
                  style={{
                    backgroundColor: isDark ? '#1f2937' : '#ffffff',
                    color: isDark ? '#ffffff' : '#1f2937'
                  }}
                >
                  {unit.label}
                </option>
              ))}
            </select>
            {errors.quantityUnit && <p style={errorStyle}>{errors.quantityUnit.message}</p>}
          </div>
        </div>

        {/* Submit Button */}
        <button
          type="submit"
          disabled={isSubmitting}
          style={{
            backgroundColor: isSubmitting ? '#6b7280' : '#06b6d4',
            color: '#ffffff',
            padding: '0.75rem 1.5rem',
            borderRadius: '0.5rem',
            border: 'none',
            fontSize: '0.875rem',
            fontWeight: '500',
            cursor: isSubmitting ? 'not-allowed' : 'pointer',
            transition: 'all 0.3s ease',
            marginTop: '1rem',
            width: '100%',
            boxSizing: 'border-box'
          }}
          onMouseEnter={(e) => {
            if (!isSubmitting) {
              e.currentTarget.style.backgroundColor = '#0891b2'
            }
          }}
          onMouseLeave={(e) => {
            if (!isSubmitting) {
              e.currentTarget.style.backgroundColor = '#06b6d4'
            }
          }}
        >
          {isSubmitting ? 'Processing...' : 'Continue to Shipping Info'}
        </button>
      </form>
    </div>
  )
}
