"use client";

import { useQuery, UseQueryOptions } from "@tanstack/react-query";
import {
    Country,
    HtsDetailsRequest,
    HtsDetailsResponse,
    HtsSuggestionRequest,
    HtsSuggestionResponse,
} from "@/lib/api-client";
import { useAuthorizedApi } from "@/lib/use-authorized-api";

export function useCountriesQuery(options?: UseQueryOptions<Country[], Error>) {
    const api = useAuthorizedApi();

    return useQuery<Country[], Error>({
        queryKey: ["countries"],
        queryFn: ({ signal }) => api.fetchCountries({ signal }),
        staleTime: 1000 * 60 * 60, // cache for 1 hour
        ...options,
    });
}

export function useHtsDetailsQuery(
    request: HtsDetailsRequest,
    options?: UseQueryOptions<HtsDetailsResponse, Error>,
) {
    const api = useAuthorizedApi();

    return useQuery<HtsDetailsResponse, Error>({
        queryKey: [
            "hts-details",
            request.htsCode,
            request.importCountryCode,
            request.exportCountryCode,
        ],
        queryFn: ({ signal }) => api.fetchHtsDetails(request, { signal }),
        ...options,
    });
}

export function useHtsSuggestionsQuery(
    request: HtsSuggestionRequest,
    options?: UseQueryOptions<HtsSuggestionResponse, Error>,
) {
    const api = useAuthorizedApi();

    return useQuery<HtsSuggestionResponse, Error>({
        queryKey: [
            "hts-suggestions",
            request.productName,
            request.productDescription,
            request.destinationCountry,
            request.limit,
        ],
        queryFn: ({ signal }) => api.fetchHtsSuggestions(request, { signal }),
        staleTime: 1000 * 60 * 5,
        ...options,
    });
}

export function useAgreementNamesQuery(options?: UseQueryOptions<string[], Error>) {
    const api = useAuthorizedApi();

    return useQuery<string[], Error>({
        queryKey: ["agreement-names"],
        queryFn: ({ signal }) => api.fetchAgreementNames({ signal }),
        staleTime: 1000 * 60 * 30, // cache for 30 minutes - agreement names don't change often
        ...options,
    });
}

export function useRateTypeCodesQuery(options?: UseQueryOptions<string[], Error>) {
    const api = useAuthorizedApi();

    return useQuery<string[], Error>({
        queryKey: ["rate-type-codes"],
        queryFn: ({ signal }) => api.fetchRateTypeCodes({ signal }),
        staleTime: 1000 * 60 * 30, // cache for 30 minutes - rate type codes don't change often
        ...options,
    });
}
