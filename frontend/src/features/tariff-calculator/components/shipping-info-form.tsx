'use client'

import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { ShippingInfoForm, shippingInfoSchema } from '../schema/calculator-schema'
import { Globe, Truck, Plane, Ship, MapPin } from 'lucide-react'
import { useTheme } from 'next-themes'
import { useEffect, useState } from 'react'

interface ShippingInfoFormProps {
  onSubmit: (data: ShippingInfoForm) => void
  onBack: () => void
  initialData?: Partial<ShippingInfoForm>
}

export function ShippingInfoFormComponent({ onSubmit, onBack, initialData }: ShippingInfoFormProps) {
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
    watch
  } = useForm<ShippingInfoForm>({
    resolver: zodResolver(shippingInfoSchema),
    defaultValues: initialData || { shippingMethod: 'sea' }
  })

  // ISO3 country codes to match backend expectation and schema validation
  const countries = [
    { value: 'USA', label: 'United States (USA)' },
    { value: 'CHN', label: 'China (CHN)' },
    { value: 'DEU', label: 'Germany (DEU)' },
    { value: 'JPN', label: 'Japan (JPN)' },
    { value: 'GBR', label: 'United Kingdom (GBR)' },
    { value: 'CAN', label: 'Canada (CAN)' },
    { value: 'FRA', label: 'France (FRA)' },
    { value: 'ITA', label: 'Italy (ITA)' },
    { value: 'KOR', label: 'South Korea (KOR)' },
    { value: 'AUS', label: 'Australia (AUS)' },
    { value: 'SGP', label: 'Singapore (SGP)' },
    { value: 'IND', label: 'India (IND)' },
    { value: 'AFG', label: 'Afghanistan (AFG)' },
    { value: 'MEX', label: 'Mexico (MEX)' },
    { value: 'BRA', label: 'Brazil (BRA)' },
  ]

  const shippingMethods = [
    { value: 'sea', label: 'Sea Freight', icon: Ship, description: 'Economical for large shipments' },
    { value: 'air', label: 'Air Freight', icon: Plane, description: 'Fast delivery option' },
    { value: 'land', label: 'Land Transport', icon: Truck, description: 'For neighboring countries' },
    { value: 'express', label: 'Express Courier', icon: Plane, description: 'Door-to-door service' },
  ]

  const incoterms = [
    { value: 'EXW', label: 'Ex Works (EXW)', description: 'Buyer picks up at seller premises' },
    { value: 'FCA', label: 'Free Carrier (FCA)', description: 'Seller delivers to carrier' },
    { value: 'CPT', label: 'Carriage Paid To (CPT)', description: 'Seller pays transport to destination' },
    { value: 'CIP', label: 'Carriage and Insurance Paid (CIP)', description: 'Seller pays transport + insurance' },
    { value: 'DAP', label: 'Delivered at Place (DAP)', description: 'Seller delivers to destination' },
    { value: 'DPU', label: 'Delivered at Place Unloaded (DPU)', description: 'Seller delivers and unloads' },
    { value: 'DDP', label: 'Delivered Duty Paid (DDP)', description: 'Seller pays all costs including duties' },
    { value: 'FAS', label: 'Free Alongside Ship (FAS)', description: 'Seller delivers alongside ship' },
    { value: 'FOB', label: 'Free on Board (FOB)', description: 'Seller loads goods on ship' },
    { value: 'CFR', label: 'Cost and Freight (CFR)', description: 'Seller pays cost and freight' },
    { value: 'CIF', label: 'Cost, Insurance and Freight (CIF)', description: 'Seller pays cost, insurance, freight' },
  ]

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

  const selectedShippingMethod = watch('shippingMethod')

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
          <Globe style={{ width: '1.25rem', height: '1.25rem', color: '#ffffff' }} />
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
            Shipping Information
          </h2>
          <p style={{ 
            color: isDark ? '#9ca3af' : '#6b7280', 
            fontSize: '0.875rem',
            margin: 0
          }}>
            Select origin, destination, and shipping method
          </p>
        </div>
      </div>

      <form onSubmit={handleSubmit(onSubmit)}>
        {/* Countries Row */}
        <div style={{ marginBottom: '1.5rem' }}>
          <div style={{ 
            display: 'flex',
            gap: '1rem',
            alignItems: 'flex-start'
          }}>
            <div style={{ flex: '1' }}>
              <label style={labelStyle}>Origin Country *</label>
              <div style={{ position: 'relative' }}>
                <MapPin 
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
                <select
                  {...register('originCountry')}
                  style={{
                    ...selectStyle,
                    paddingLeft: '2.5rem',
                    borderColor: errors.originCountry ? '#ef4444' : (isDark ? '#374151' : '#d1d5db')
                  }}
                  onFocus={(e) => e.target.style.borderColor = '#06b6d4'}
                  onBlur={(e) => e.target.style.borderColor = errors.originCountry ? '#ef4444' : (isDark ? '#374151' : '#d1d5db')}
                >
                  <option 
                    value=""
                    style={{
                      backgroundColor: isDark ? '#1f2937' : '#ffffff',
                      color: isDark ? '#ffffff' : '#1f2937'
                    }}
                  >
                    Select origin
                  </option>
                  {countries.map((country) => (
                    <option 
                      key={country.value} 
                      value={country.value}
                      style={{
                        backgroundColor: isDark ? '#1f2937' : '#ffffff',
                        color: isDark ? '#ffffff' : '#1f2937'
                      }}
                    >
                      {country.label}
                    </option>
                  ))}
                </select>
              </div>
              {errors.originCountry && <p style={errorStyle}>{errors.originCountry.message}</p>}
            </div>

            <div style={{ flex: '1' }}>
              <label style={labelStyle}>Destination Country *</label>
              <div style={{ position: 'relative' }}>
                <MapPin 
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
                <select
                  {...register('destinationCountry')}
                  style={{
                    ...selectStyle,
                    paddingLeft: '2.5rem',
                    borderColor: errors.destinationCountry ? '#ef4444' : (isDark ? '#374151' : '#d1d5db')
                  }}
                  onFocus={(e) => e.target.style.borderColor = '#06b6d4'}
                  onBlur={(e) => e.target.style.borderColor = errors.destinationCountry ? '#ef4444' : (isDark ? '#374151' : '#d1d5db')}
                >
                  <option 
                    value=""
                    style={{
                      backgroundColor: isDark ? '#1f2937' : '#ffffff',
                      color: isDark ? '#ffffff' : '#1f2937'
                    }}
                  >
                    Select destination
                  </option>
                  {countries.map((country) => (
                    <option 
                      key={country.value} 
                      value={country.value}
                      style={{
                        backgroundColor: isDark ? '#1f2937' : '#ffffff',
                        color: isDark ? '#ffffff' : '#1f2937'
                      }}
                    >
                      {country.label}
                    </option>
                  ))}
                </select>
              </div>
              {errors.destinationCountry && <p style={errorStyle}>{errors.destinationCountry.message}</p>}
            </div>
          </div>
        </div>

        {/* Shipping Method */}
        <div style={{ marginBottom: '1.5rem' }}>
          <label style={labelStyle}>Shipping Method *</label>
          <div style={{ 
            display: 'grid', 
            gridTemplateColumns: 'repeat(auto-fit, minmax(180px, 1fr))', 
            gap: '0.75rem'
          }}>
            {shippingMethods.map((method) => {
              const IconComponent = method.icon
              const isSelected = selectedShippingMethod === method.value
              
              return (
                <label
                  key={method.value}
                  style={{
                    display: 'flex',
                    alignItems: 'flex-start',
                    gap: '0.75rem',
                    padding: '1rem',
                    borderRadius: '0.5rem',
                    border: `1px solid ${isSelected ? '#06b6d4' : (isDark ? '#374151' : '#e5e7eb')}`,
                    backgroundColor: isSelected ? 'rgba(6, 182, 212, 0.1)' : 'transparent',
                    cursor: 'pointer',
                    transition: 'all 0.3s ease',
                    boxSizing: 'border-box'
                  }}
                  onMouseEnter={(e) => {
                    if (!isSelected) {
                      e.currentTarget.style.borderColor = '#06b6d4'
                      e.currentTarget.style.backgroundColor = 'rgba(6, 182, 212, 0.05)'
                    }
                  }}
                  onMouseLeave={(e) => {
                    if (!isSelected) {
                      e.currentTarget.style.borderColor = isDark ? '#374151' : '#e5e7eb'
                      e.currentTarget.style.backgroundColor = 'transparent'
                    }
                  }}
                >
                  <input
                    {...register('shippingMethod')}
                    type="radio"
                    value={method.value}
                    style={{ display: 'none' }}
                  />
                  <div 
                    style={{
                      width: '2rem',
                      height: '2rem',
                      borderRadius: '0.375rem',
                      backgroundColor: isSelected ? '#06b6d4' : (isDark ? '#374151' : '#f3f4f6'),
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'center',
                      flexShrink: 0
                    }}
                  >
                    <IconComponent 
                      style={{ 
                        width: '1rem', 
                        height: '1rem', 
                        color: isSelected ? '#ffffff' : (isDark ? '#9ca3af' : '#6b7280')
                      }} 
                    />
                  </div>
                  <div style={{ flex: 1 }}>
                    <p 
                      style={{ 
                        fontSize: '0.875rem', 
                        fontWeight: '500', 
                        color: isDark ? '#ffffff' : '#1f2937',
                        margin: '0 0 0.125rem 0'
                      }}
                    >
                      {method.label}
                    </p>
                    <p 
                      style={{ 
                        fontSize: '0.75rem', 
                        color: isDark ? '#9ca3af' : '#6b7280',
                        margin: 0
                      }}
                    >
                      {method.description}
                    </p>
                  </div>
                </label>
              )
            })}
          </div>
          {errors.shippingMethod && <p style={errorStyle}>{errors.shippingMethod.message}</p>}
        </div>

        {/* Incoterms */}
        <div style={{ marginBottom: '1.5rem' }}>
          <label style={labelStyle}>Incoterms *</label>
          <select
            {...register('incoterms')}
            style={{
              ...selectStyle,
              borderColor: errors.incoterms ? '#ef4444' : (isDark ? '#374151' : '#d1d5db')
            }}
            onFocus={(e) => e.target.style.borderColor = '#06b6d4'}
            onBlur={(e) => e.target.style.borderColor = errors.incoterms ? '#ef4444' : (isDark ? '#374151' : '#d1d5db')}
          >
            <option 
              value=""
              style={{
                backgroundColor: isDark ? '#1f2937' : '#ffffff',
                color: isDark ? '#ffffff' : '#1f2937'
              }}
            >
              Select Incoterms
            </option>
            {incoterms.map((term) => (
              <option 
                key={term.value} 
                value={term.value}
                style={{
                  backgroundColor: isDark ? '#1f2937' : '#ffffff',
                  color: isDark ? '#ffffff' : '#1f2937'
                }}
              >
                {term.label}
              </option>
            ))}
          </select>
          {errors.incoterms && <p style={errorStyle}>{errors.incoterms.message}</p>}
          <p style={{ 
            color: isDark ? '#9ca3af' : '#6b7280', 
            fontSize: '0.75rem', 
            marginTop: '0.25rem',
            margin: '0.25rem 0 0 0'
          }}>
            {incoterms.find(term => term.value === watch('incoterms'))?.description || 'Select an Incoterm to see description'}
          </p>
        </div>

        {/* Action Buttons */}
        <div style={{ 
          display: 'flex', 
          gap: '1rem', 
          justifyContent: 'space-between', 
          marginTop: '2rem',
          flexWrap: 'wrap'
        }}>
          <button
            type="button"
            onClick={onBack}
            style={{
              backgroundColor: 'transparent',
              color: isDark ? '#9ca3af' : '#6b7280',
              padding: '0.75rem 1.5rem',
              borderRadius: '0.5rem',
              border: `1px solid ${isDark ? '#374151' : '#d1d5db'}`,
              fontSize: '0.875rem',
              fontWeight: '500',
              cursor: 'pointer',
              transition: 'all 0.3s ease',
              minWidth: '140px',
              boxSizing: 'border-box'
            }}
            onMouseEnter={(e) => {
              e.currentTarget.style.borderColor = '#06b6d4'
              e.currentTarget.style.color = '#06b6d4'
            }}
            onMouseLeave={(e) => {
              e.currentTarget.style.borderColor = isDark ? '#374151' : '#d1d5db'
              e.currentTarget.style.color = isDark ? '#9ca3af' : '#6b7280'
            }}
          >
            Back to Product Info
          </button>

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
              minWidth: '140px',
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
            {isSubmitting ? 'Calculating...' : 'Calculate Tariffs'}
          </button>
        </div>
      </form>
    </div>
  )
}
