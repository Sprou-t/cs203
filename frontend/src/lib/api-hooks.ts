"use client";

import { useQuery, useMutation, useQueryClient, UseQueryOptions, UseMutationOptions } from "@tanstack/react-query";
import {
    Country,
    HtsDetailsRequest,
    HtsDetailsResponse,
    HtsSuggestionRequest,
    HtsSuggestionResponse,
    TariffMeasure,
    TariffMeasuresResponse,
    CreateTariffMeasureRequest,
    // UpdateTariffMeasureRequest removed as it's now identical to CreateTariffMeasureRequest,
    Agreement,
    HtsCode,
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
    const api = useAuthorizedApi({ bypassAuth: true });

    return useQuery<HtsDetailsResponse, Error>({
        queryKey: [
            "hts-details",
            request.htsCode,
            request.importCountryCode,
            request.exportCountryCode,
            request.year,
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
    const descriptionParts = [
        request.productName?.trim(),
        request.productDescription?.trim(),
    ].filter(Boolean) as string[];
    const combinedDescription = descriptionParts.join(" ").trim();
    const shouldFetch = combinedDescription.length >= 3;
    const enabled = (options?.enabled ?? true) && shouldFetch;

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
        enabled,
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

// Tariff Measures Query Hooks
export function useTariffMeasuresQuery(
    page: number = 0,
    size: number = 20,
    filters?: {
        search?: string;
        agreement?: string;
        countryCode?: string;
        rateType?: string;
    },
    options?: UseQueryOptions<TariffMeasuresResponse, Error>
) {
    const api = useAuthorizedApi();

    return useQuery<TariffMeasuresResponse, Error>({
        queryKey: ["tariff-measures", page, size, filters],
        queryFn: ({ signal }) => api.fetchTariffMeasures(page, size, filters, { signal }),
        staleTime: 1000 * 60 * 5, // cache for 5 minutes
        ...options,
    });
}

export function useTariffMeasureQuery(
    id: number,
    options?: UseQueryOptions<TariffMeasure, Error>
) {
    const api = useAuthorizedApi();

    return useQuery<TariffMeasure, Error>({
        queryKey: ["tariff-measure", id],
        queryFn: ({ signal }) => api.fetchTariffMeasureById(id, { signal }),
        staleTime: 1000 * 60 * 10, // cache for 10 minutes
        ...options,
    });
}

// Tariff Measures Mutation Hooks
export function useCreateTariffMeasureMutation(
    options?: UseMutationOptions<TariffMeasure, Error, any>
) {
    const api = useAuthorizedApi();
    const queryClient = useQueryClient();

    return useMutation<TariffMeasure, Error, any>({
        mutationFn: (data) => api.createTariffMeasure(data),
        onMutate: async (newData) => {
            // Cancel any outgoing refetches
            await queryClient.cancelQueries({ queryKey: ["tariff-measures"] });

            // Get current data
            const previousData = queryClient.getQueriesData({ queryKey: ["tariff-measures"] });

            // Create optimistic item with temporary ID
            const optimisticItem = {
                id: Date.now(), // Temporary ID
                ...newData,
                createdAt: new Date().toISOString(),
                updatedAt: new Date().toISOString(),
                effectiveFrom: new Date().toISOString(),
                effectiveTo: null
            };

            // Optimistically add the new item to all cached queries
            queryClient.setQueriesData({ queryKey: ["tariff-measures"] }, (old: any) => {
                if (!old?.content) return old;
                return {
                    ...old,
                    content: [optimisticItem, ...old.content], // Add to beginning
                    totalElements: old.totalElements + 1,
                    numberOfElements: old.numberOfElements + 1
                };
            });

            return { previousData };
        },
        onError: (err, newData, context) => {
            // Rollback on error
            if (context?.previousData) {
                context.previousData.forEach(([queryKey, data]) => {
                    queryClient.setQueryData(queryKey, data);
                });
            }
        },
        onSuccess: (newMeasure) => {
            // Replace optimistic data with real data
            queryClient.setQueriesData({ queryKey: ["tariff-measures"] }, (old: any) => {
                if (!old?.content) return old;
                return {
                    ...old,
                    content: old.content.map((item: any) =>
                        item.id === newMeasure.id || item.id > 1000000000000 // temp ID check
                            ? newMeasure
                            : item
                    )
                };
            });
            // Invalidate to ensure fresh data
            queryClient.invalidateQueries({ queryKey: ["tariff-measures"] });
        },
        onSettled: () => {
            // Final cleanup
            queryClient.invalidateQueries({ queryKey: ["tariff-measures"] });
        },
        ...options,
    });
}

export function useUpdateTariffMeasureMutation(
    options?: UseMutationOptions<TariffMeasure, Error, { id: number; data: CreateTariffMeasureRequest }>
) {
    const api = useAuthorizedApi();
    const queryClient = useQueryClient();

    return useMutation<TariffMeasure, Error, { id: number; data: CreateTariffMeasureRequest }>({
        mutationFn: ({ id, data }) => api.updateTariffMeasure(id, data),
        onMutate: async ({ id, data }) => {
            // Cancel any outgoing refetches
            await queryClient.cancelQueries({ queryKey: ["tariff-measures"] });
            await queryClient.cancelQueries({ queryKey: ["tariff-measure", id] });

            // Get current data
            const previousData = queryClient.getQueriesData({ queryKey: ["tariff-measures"] });

            // Optimistically update the item in all cached queries
            queryClient.setQueriesData({ queryKey: ["tariff-measures"] }, (old: any) => {
                if (!old?.content) return old;
                return {
                    ...old,
                    content: old.content.map((item: any) =>
                        item.id === id
                            ? {
                                ...item,
                                ...data,
                                updatedAt: new Date().toISOString(),
                                // For temporal versioning, the old record gets effective_to and new one created
                                effectiveTo: new Date().toISOString(),
                                // Add updated version at the beginning
                                isOptimisticUpdate: true
                            }
                            : item
                    )
                };
            });

            // Also update individual query if cached
            queryClient.setQueryData(["tariff-measure", id], (old: any) => {
                if (!old) return old;
                return { ...old, ...data, updatedAt: new Date().toISOString() };
            });

            return { previousData };
        },
        onError: (err, variables, context) => {
            // Rollback on error
            if (context?.previousData) {
                context.previousData.forEach(([queryKey, data]) => {
                    queryClient.setQueryData(queryKey, data);
                });
            }
        },
        onSuccess: (updatedMeasure, variables) => {
            // Replace optimistic data with real data from server
            queryClient.setQueriesData({ queryKey: ["tariff-measures"] }, (old: any) => {
                if (!old?.content) return old;
                return {
                    ...old,
                    content: old.content.map((item: any) =>
                        item.id === variables.id || item.isOptimisticUpdate
                            ? updatedMeasure
                            : item
                    )
                };
            });

            // Update individual query
            queryClient.setQueryData(["tariff-measure", variables.id], updatedMeasure);

            // Invalidate to ensure fresh data (temporal versioning creates new records)
            queryClient.invalidateQueries({ queryKey: ["tariff-measures"] });
        },
        onSettled: (_, __, variables) => {
            // Final cleanup
            queryClient.invalidateQueries({ queryKey: ["tariff-measures"] });
            queryClient.invalidateQueries({ queryKey: ["tariff-measure", variables.id] });
        },
        ...options,
    });
}

export function useDeleteTariffMeasureMutation(
    options?: UseMutationOptions<void, Error, number>
) {
    const api = useAuthorizedApi();
    const queryClient = useQueryClient();

    return useMutation<void, Error, number>({
        mutationFn: (id) => api.deleteTariffMeasure(id),
        onMutate: async (deletedId) => {
            // Cancel any outgoing refetches
            await queryClient.cancelQueries({ queryKey: ["tariff-measures"] });

            // Get the current data
            const previousData = queryClient.getQueriesData({ queryKey: ["tariff-measures"] });

            // Optimistically update by marking the item as deactivated (soft delete)
            queryClient.setQueriesData({ queryKey: ["tariff-measures"] }, (old: any) => {
                if (!old?.content) return old;
                return {
                    ...old,
                    content: old.content.map((measure: any) =>
                        measure.id === deletedId
                            ? {
                                ...measure,
                                effectiveTo: new Date().toISOString(), // Mark as deactivated
                                updatedAt: new Date().toISOString()
                            }
                            : measure
                    )
                };
            });

            return { previousData };
        },
        onError: (err, deletedId, context) => {
            // Rollback on error
            if (context?.previousData) {
                context.previousData.forEach(([queryKey, data]) => {
                    queryClient.setQueryData(queryKey, data);
                });
            }
        },
        onSuccess: (_, deletedId) => {
            // Invalidate and refetch tariff measures queries
            queryClient.invalidateQueries({ queryKey: ["tariff-measures"] });
            // Also invalidate the specific tariff measure if it was cached
            queryClient.invalidateQueries({ queryKey: ["tariff-measure", deletedId] });
        },
        onSettled: () => {
            // Final cleanup
            queryClient.invalidateQueries({ queryKey: ["tariff-measures"] });
        },
        ...options,
    });
}

export function usePermanentlyDeleteTariffMeasureMutation(
    options?: UseMutationOptions<void, Error, number>
) {
    const api = useAuthorizedApi();
    const queryClient = useQueryClient();

    return useMutation<void, Error, number>({
        mutationFn: (id) => api.permanentlyDeleteTariffMeasure(id),
        onMutate: async (deletedId) => {
            // Cancel any outgoing refetches so they don't overwrite our optimistic update
            await queryClient.cancelQueries({ queryKey: ["tariff-measures"] });

            // Get the current data
            const previousData = queryClient.getQueriesData({ queryKey: ["tariff-measures"] });

            // Optimistically update by removing the deleted item from all cached queries
            queryClient.setQueriesData({ queryKey: ["tariff-measures"] }, (old: any) => {
                if (!old?.content) return old;
                return {
                    ...old,
                    content: old.content.filter((measure: any) => measure.id !== deletedId),
                    totalElements: old.totalElements - 1,
                    numberOfElements: old.numberOfElements - 1
                };
            });

            // Return context with previous data in case we need to rollback
            return { previousData };
        },
        onError: (err, deletedId, context) => {
            // Rollback on error
            if (context?.previousData) {
                context.previousData.forEach(([queryKey, data]) => {
                    queryClient.setQueryData(queryKey, data);
                });
            }
        },
        onSuccess: (_, deletedId) => {
            // For permanent deletion, we need more aggressive cache clearing
            queryClient.invalidateQueries({ queryKey: ["tariff-measures"] });
            // Remove the specific item from cache entirely
            queryClient.removeQueries({ queryKey: ["tariff-measure", deletedId] });
        },
        onSettled: () => {
            // Always refetch to ensure we have the latest data
            queryClient.invalidateQueries({ queryKey: ["tariff-measures"] });
        },
        ...options,
    });
}

// HTS Code lookup hook
export function useHtsCodeLookupQuery(
    htsCode: string,
    countryCode: string,
    options?: UseQueryOptions<HtsCode, Error>
) {
    const api = useAuthorizedApi();

    return useQuery<HtsCode, Error>({
        queryKey: ["hts-code-lookup", htsCode, countryCode],
        queryFn: ({ signal }) => api.lookupHtsCode(htsCode, countryCode, { signal }),
        enabled: Boolean(htsCode && countryCode), // Only run when both are provided
        staleTime: 1000 * 60 * 10, // cache for 10 minutes
        retry: false, // Avoid hammering the API when HTS code is invalid
        refetchOnWindowFocus: false,
        refetchOnReconnect: false,
        ...options,
    });
}

// Agreements between countries hook
export function useAgreementsBetweenCountriesQuery(
    importIso3: string,
    exportIso3: string,
    options?: UseQueryOptions<Agreement[], Error>
) {
    const api = useAuthorizedApi();

    return useQuery<Agreement[], Error>({
        queryKey: ["agreements-between-countries", importIso3, exportIso3],
        queryFn: ({ signal }) => api.fetchAgreementsBetweenCountries(importIso3, exportIso3, { signal }),
        enabled: Boolean(importIso3 && exportIso3), // Only run when both countries are selected
        staleTime: 1000 * 60 * 15, // cache for 15 minutes
        ...options,
    });
}

// ==================== Product Management Hooks ====================

import type { 
    Product, 
    CreateProductRequest, 
    UpdateProductRequest, 
    DeleteProductResponse 
} from "@/lib/api-client";

// Get all products for current user
export function useProductsQuery(options?: UseQueryOptions<Product[], Error>) {
    const api = useAuthorizedApi();

    return useQuery<Product[], Error>({
        queryKey: ["products"],
        queryFn: ({ signal }) => api.getProducts({ signal }),
        staleTime: 1000 * 60 * 5, // cache for 5 minutes
        ...options,
    });
}

// Get a specific product by ID
export function useProductQuery(
    productId: number | null | undefined,
    options?: UseQueryOptions<Product, Error>
) {
    const api = useAuthorizedApi();

    return useQuery<Product, Error>({
        queryKey: ["product", productId],
        queryFn: ({ signal }) => api.getProductById(productId!, { signal }),
        enabled: Boolean(productId), // Only run when productId is provided
        staleTime: 1000 * 60 * 5, // cache for 5 minutes
        ...options,
    });
}

// Get product count
export function useProductCountQuery(options?: UseQueryOptions<number, Error>) {
    const api = useAuthorizedApi();

    return useQuery<number, Error>({
        queryKey: ["product-count"],
        queryFn: ({ signal }) => api.getProductCount({ signal }),
        staleTime: 1000 * 60 * 5, // cache for 5 minutes
        ...options,
    });
}

// Get products by HTS code
export function useProductsByHtsCodeQuery(
    htsCodeId: number | null | undefined,
    options?: UseQueryOptions<Product[], Error>
) {
    const api = useAuthorizedApi();

    return useQuery<Product[], Error>({
        queryKey: ["products-by-hts-code", htsCodeId],
        queryFn: ({ signal }) => api.getProductsByHtsCode(htsCodeId!, { signal }),
        enabled: Boolean(htsCodeId), // Only run when htsCodeId is provided
        staleTime: 1000 * 60 * 5, // cache for 5 minutes
        ...options,
    });
}

// ==================== News Impact Hooks ====================

import type { NewsImpactDTO } from "@/lib/api-client";

// Get news impact predictions for calculator results
export function useNewsImpactQuery(
    htsCode: string | undefined,
    importIso3: string | undefined,
    exportIso3: string | undefined,
    currentTotalDuty: number | undefined,
    options?: UseQueryOptions<NewsImpactDTO[], Error>
) {
    const api = useAuthorizedApi({ bypassAuth: true });

    return useQuery<NewsImpactDTO[], Error>({
        queryKey: ["news-impact", htsCode, importIso3, exportIso3, currentTotalDuty],
        queryFn: ({ signal }) =>
            api.fetchNewsImpact(htsCode!, importIso3!, exportIso3!, currentTotalDuty!, { signal }),
        enabled: Boolean(htsCode && importIso3 && exportIso3 && currentTotalDuty !== undefined),
        staleTime: 1000 * 60 * 5, // cache for 5 minutes
        retry: false, // Don't retry on 404 (no matching news)
        ...options,
    });
}

// Create product mutation
export function useCreateProductMutation(
    options?: UseMutationOptions<Product, Error, CreateProductRequest>
) {
    const api = useAuthorizedApi();
    const queryClient = useQueryClient();

    return useMutation<Product, Error, CreateProductRequest>({
        mutationFn: (data) => api.createProduct(data),
        onSuccess: () => {
            // Invalidate and refetch products list
            queryClient.invalidateQueries({ queryKey: ["products"] });
            queryClient.invalidateQueries({ queryKey: ["product-count"] });
        },
        ...options,
    });
}

// Update product mutation
export function useUpdateProductMutation(
    options?: UseMutationOptions<Product, Error, { id: number; data: UpdateProductRequest }>
) {
    const api = useAuthorizedApi();
    const queryClient = useQueryClient();

    return useMutation<Product, Error, { id: number; data: UpdateProductRequest }>({
        mutationFn: ({ id, data }) => api.updateProduct(id, data),
        onSuccess: (data, variables) => {
            // Invalidate the specific product and the list
            queryClient.invalidateQueries({ queryKey: ["product", variables.id] });
            queryClient.invalidateQueries({ queryKey: ["products"] });
        },
        ...options,
    });
}

// Delete product mutation
export function useDeleteProductMutation(
    options?: UseMutationOptions<DeleteProductResponse, Error, number>
) {
    const api = useAuthorizedApi();
    const queryClient = useQueryClient();

    return useMutation<DeleteProductResponse, Error, number>({
        mutationFn: (id) => api.deleteProduct(id),
        onMutate: async (deletedId) => {
            // Cancel any outgoing refetches
            await queryClient.cancelQueries({ queryKey: ["products"] });

            // Snapshot the previous value
            const previousProducts = queryClient.getQueryData<Product[]>(["products"]);

            // Optimistically update to the new value
            if (previousProducts) {
                queryClient.setQueryData<Product[]>(
                    ["products"],
                    previousProducts.filter((product) => product.id !== deletedId)
                );
            }

            // Return a context object with the snapshotted value
            return { previousProducts };
        },
        onError: (_err, _deletedId, context) => {
            // If the mutation fails, use the context returned from onMutate to roll back
            if (context?.previousProducts) {
                queryClient.setQueryData(["products"], context.previousProducts);
            }
        },
        onSuccess: (_, deletedId) => {
            // Remove the specific product from cache
            queryClient.removeQueries({ queryKey: ["product", deletedId] });
        },
        onSettled: () => {
            // Always refetch to ensure we have the latest data
            queryClient.invalidateQueries({ queryKey: ["products"] });
            queryClient.invalidateQueries({ queryKey: ["product-count"] });
        },
        ...options,
    });
}

// ==================== Calculation History Hooks ====================

import type {
    CalculationStats,
    CalculationSummary,
    SavedCalculation,
    SaveCalculationRequest,
    UpdateCalculationRequest,
    DeleteCalculationResponse,
    PageResponse,
} from "@/lib/api-client";

// Get calculation statistics for dashboard
export function useCalculationStatsQuery(options?: UseQueryOptions<CalculationStats, Error>) {
    const api = useAuthorizedApi();

    return useQuery<CalculationStats, Error>({
        queryKey: ["calculation-stats"],
        queryFn: ({ signal }) => api.getCalculationStats({ signal }),
        staleTime: 1000 * 60 * 2, // cache for 2 minutes (dashboard data should be relatively fresh)
        ...options,
    });
}

// Get saved calculations (paginated)
export function useSavedCalculationsQuery(
    page: number = 0,
    size: number = 20,
    options?: UseQueryOptions<PageResponse<CalculationSummary>, Error>
) {
    const api = useAuthorizedApi();

    return useQuery<PageResponse<CalculationSummary>, Error>({
        queryKey: ["saved-calculations", page, size],
        queryFn: ({ signal }) => api.getSavedCalculations(page, size, { signal }),
        staleTime: 1000 * 60 * 5, // cache for 5 minutes
        ...options,
    });
}

// Get a specific saved calculation by ID
export function useSavedCalculationQuery(
    id: number | null | undefined,
    options?: UseQueryOptions<SavedCalculation, Error>
) {
    const api = useAuthorizedApi();

    return useQuery<SavedCalculation, Error>({
        queryKey: ["saved-calculation", id],
        queryFn: ({ signal }) => api.getSavedCalculationById(id!, { signal }),
        enabled: Boolean(id), // Only run when id is provided
        staleTime: 1000 * 60 * 5, // cache for 5 minutes
        ...options,
    });
}

// Save calculation mutation
export function useSaveCalculationMutation(
    options?: UseMutationOptions<
        { message: string; calculation: SavedCalculation },
        Error,
        SaveCalculationRequest
    >
) {
    const api = useAuthorizedApi();
    const queryClient = useQueryClient();

    return useMutation<
        { message: string; calculation: SavedCalculation },
        Error,
        SaveCalculationRequest
    >({
        mutationFn: (data) => api.saveCalculation(data),
        onSuccess: () => {
            // Invalidate and refetch calculations list and stats
            queryClient.invalidateQueries({ queryKey: ["saved-calculations"] });
            queryClient.invalidateQueries({ queryKey: ["calculation-stats"] });
        },
        ...options,
    });
}

// Update calculation mutation
export function useUpdateCalculationMutation(
    options?: UseMutationOptions<
        { message: string; calculation: SavedCalculation },
        Error,
        { id: number; data: UpdateCalculationRequest }
    >
) {
    const api = useAuthorizedApi();
    const queryClient = useQueryClient();

    return useMutation<
        { message: string; calculation: SavedCalculation },
        Error,
        { id: number; data: UpdateCalculationRequest }
    >({
        mutationFn: ({ id, data }) => api.updateCalculation(id, data),
        onSuccess: (_, variables) => {
            // Invalidate the specific calculation and the list
            queryClient.invalidateQueries({ queryKey: ["saved-calculation", variables.id] });
            queryClient.invalidateQueries({ queryKey: ["saved-calculations"] });
        },
        ...options,
    });
}

// Delete calculation mutation
export function useDeleteCalculationMutation(
    options?: UseMutationOptions<DeleteCalculationResponse, Error, number>
) {
    const api = useAuthorizedApi();
    const queryClient = useQueryClient();

    return useMutation<DeleteCalculationResponse, Error, number>({
        mutationFn: (id) => api.deleteCalculation(id),
        onMutate: async (deletedId) => {
            // Cancel any outgoing refetches
            await queryClient.cancelQueries({ queryKey: ["saved-calculations"] });

            // Snapshot the previous value
            const previousCalculations = queryClient.getQueriesData({ queryKey: ["saved-calculations"] });

            // Optimistically update to remove the deleted item
            queryClient.setQueriesData({ queryKey: ["saved-calculations"] }, (old: any) => {
                if (!old?.content) return old;
                return {
                    ...old,
                    content: old.content.filter((calc: CalculationSummary) => calc.id !== deletedId),
                    totalElements: old.totalElements - 1,
                    numberOfElements: old.numberOfElements - 1,
                };
            });

            return { previousCalculations };
        },
        onError: (_err, _deletedId, context) => {
            // Rollback on error
            if (context?.previousCalculations) {
                context.previousCalculations.forEach(([queryKey, data]) => {
                    queryClient.setQueryData(queryKey, data);
                });
            }
        },
        onSuccess: (_, deletedId) => {
            // Remove the specific calculation from cache
            queryClient.removeQueries({ queryKey: ["saved-calculation", deletedId] });
        },
        onSettled: () => {
            // Always refetch to ensure we have the latest data
            queryClient.invalidateQueries({ queryKey: ["saved-calculations"] });
            queryClient.invalidateQueries({ queryKey: ["calculation-stats"] });
        },
        ...options,
    });
}
