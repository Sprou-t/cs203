'use client'

import { useAuth } from '@clerk/nextjs'
import { useCallback } from 'react'
import {
  api,
  CalculateTariffRequest,
  CalculateTariffResponse,
  HtsSuggestionRequest,
  HtsSuggestionResponse,
  HtsDetailsRequest,
  HtsDetailsResponse,
  Country,
  RequestOptions,
} from '@/lib/api-client'

function withToken<T>(token: string | null, options?: RequestOptions) {
  if (!options && !token) {
    return undefined
  }

  const merged: RequestOptions = { ...options }
  if (token) {
    merged.token = token
  }
  return merged
}

export function useAuthorizedApi() {
  const { getToken } = useAuth()

  const callWithToken = useCallback(
    async <T>(callback: (token: string | null) => Promise<T>) => {
      const token = await getToken()
      return callback(token)
    },
    [getToken]
  )

  const calculateTariff = useCallback(
    async (data: CalculateTariffRequest, options?: RequestOptions): Promise<CalculateTariffResponse> =>
      callWithToken((token) => api.calculateTariff(data, withToken(token, options))),
    [callWithToken]
  )

  const fetchCountries = useCallback(
    async (options?: RequestOptions): Promise<Country[]> =>
      callWithToken((token) => api.getCountries(withToken(token, options))),
    [callWithToken]
  )

  const fetchHtsDetails = useCallback(
    async (data: HtsDetailsRequest, options?: RequestOptions): Promise<HtsDetailsResponse> =>
      callWithToken((token) => api.getHtsDetails(data, withToken(token, options))),
    [callWithToken]
  )

  const fetchHtsSuggestions = useCallback(
    async (data: HtsSuggestionRequest, options?: RequestOptions): Promise<HtsSuggestionResponse> =>
      callWithToken((token) => api.suggestHtsCodes(data, withToken(token, options))),
    [callWithToken]
  )

  return {
    calculateTariff,
    fetchCountries,
    fetchHtsDetails,
    fetchHtsSuggestions,
  }
}
