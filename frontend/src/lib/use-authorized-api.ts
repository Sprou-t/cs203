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
    ShippingInfoResponse,
    ShippingInfoRequest,
    getCustoms,
    CalculateCustomsResponse,
    CalculateCustomsRequest,
    InsuranceInfoRequest,
    InsuranceInfoResponse,
} from '@/lib/api-client'
import { get } from 'http'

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

    const getShippingInfo = useCallback(
        async (data: ShippingInfoRequest, options?: RequestOptions): Promise<ShippingInfoResponse> =>
            callWithToken((token) => api.getShippingInfo(data, withToken(token, options))),
        [callWithToken]
    )

    const getCustoms = useCallback(
        async (data: CalculateCustomsRequest, options?: RequestOptions): Promise<CalculateCustomsResponse> =>
            callWithToken((token) => api.getCustoms(data, withToken(token, options))),
        [callWithToken]
    )

    const getInsuranceInfo = useCallback(
        async (data: InsuranceInfoRequest, options?: RequestOptions): Promise<InsuranceInfoResponse> =>
            callWithToken((token) => api.getInsuranceInfo(data, withToken(token, options))),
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

    const fetchAgreementNames = useCallback(
        async (options?: RequestOptions): Promise<string[]> =>
            callWithToken((token) => api.getAgreementNames(withToken(token, options))),
        [callWithToken]
    )

    const fetchRateTypeCodes = useCallback(
        async (options?: RequestOptions): Promise<string[]> =>
            callWithToken((token) => api.getRateTypeCodes(withToken(token, options))),
        [callWithToken]
    )

    return {
        calculateTariff,
        fetchCountries,
        fetchHtsDetails,
        fetchHtsSuggestions,
        getShippingInfo,
        getCustoms,
        getInsuranceInfo,
        fetchAgreementNames,
        fetchRateTypeCodes,
    }
}
