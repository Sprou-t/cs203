"use client";

import { useCallback } from "react";
import { useAuth, useUser } from "@clerk/nextjs";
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
    TariffMeasure,
    TariffMeasuresResponse,
    CreateTariffMeasureRequest,
    CheapestRouteDiscoveryRequest,
    CheapestRouteDiscoveryResponse,
    CheapestRouteStreamOptions,
    // UpdateTariffMeasureRequest removed as it's now identical to CreateTariffMeasureRequest,
    Agreement,
    HtsCode,
    RiskAssessRequest,
    RiskAssessResponse,
    NewsArticle,
    NewsImpactDTO,
    NewsProcessingResponse,
    PaginatedNewsResponse,
    Product,
    CreateProductRequest,
    UpdateProductRequest,
    DeleteProductResponse,
    CalculationStats,
    SavedCalculation,
    SaveCalculationRequest,
    UpdateCalculationRequest,
    DeleteCalculationResponse,
    PageResponse,
    CalculationSummary,
} from '@/lib/api-client'

function withToken<T>(token: string | null, options?: RequestOptions) {
    if (!options && !token) {
        return undefined;
    }

    const merged: RequestOptions = { ...options };
    if (token) {
        merged.token = token;
    }
    return merged;
}

interface AuthorizedApiOptions {
    bypassAuth?: boolean;
}

export function useAuthorizedApi(options: AuthorizedApiOptions = {}) {
    const { getToken } = useAuth();
    const { user } = useUser();

    const callWithToken = useCallback(
        async <T>(callback: (token: string | null) => Promise<T>) => {
            if (options.bypassAuth) {
                return callback(null);
            }
            const token = await getToken();
            return callback(token);
        },
        [getToken, options.bypassAuth]
    );

    const calculateTariff = useCallback(
        async (
            data: CalculateTariffRequest,
            options?: RequestOptions
        ): Promise<CalculateTariffResponse> =>
            callWithToken((token) =>
                api.calculateTariff(data, withToken(token, options))
            ),
        [callWithToken]
    );

    const getShippingInfo = useCallback(
        async (
            data: ShippingInfoRequest,
            options?: RequestOptions
        ): Promise<ShippingInfoResponse> =>
            callWithToken((token) =>
                api.getShippingInfo(data, withToken(token, options))
            ),
        [callWithToken]
    );

    // TO UPDATE
    const assessRisk = useCallback(
        async (
            data: RiskAssessRequest,
            options?: RequestOptions
        ): Promise<RiskAssessResponse> =>
            callWithToken((token) =>
                api.assessRisk(data, withToken(token, options))
            ),
        [callWithToken]
    );

    const getCustoms = useCallback(
        async (
            data: CalculateCustomsRequest,
            options?: RequestOptions
        ): Promise<CalculateCustomsResponse> =>
            callWithToken((token) => api.getCustoms(data, withToken(token, options))),
        [callWithToken]
    );

    const getInsuranceInfo = useCallback(
        async (
            data: InsuranceInfoRequest,
            options?: RequestOptions
        ): Promise<InsuranceInfoResponse> =>
            callWithToken((token) =>
                api.getInsuranceInfo(data, withToken(token, options))
            ),
        [callWithToken]
    );

    const discoverCheapestRoute = useCallback(
        async (
            data: CheapestRouteDiscoveryRequest,
            options?: RequestOptions
        ): Promise<CheapestRouteDiscoveryResponse> =>
            callWithToken((token) => api.discoverCheapestRoute(data, withToken(token, options))),
        [callWithToken]
    )

    const discoverCheapestRouteStream = useCallback(
        async (
            data: CheapestRouteDiscoveryRequest,
            options?: CheapestRouteStreamOptions
        ): Promise<CheapestRouteDiscoveryResponse> =>
            callWithToken((token) => {
                if (options) {
                    const merged: CheapestRouteStreamOptions = { ...options };
                    if (token) {
                        merged.token = token;
                    }
                    return api.discoverCheapestRouteStream(data, merged);
                }
                if (token) {
                    return api.discoverCheapestRouteStream(data, { token });
                }
                return api.discoverCheapestRouteStream(data, undefined);
            }),
        [callWithToken]
    );

    const fetchCountries = useCallback(
        async (options?: RequestOptions): Promise<Country[]> =>
            callWithToken((token) => api.getCountries(withToken(token, options))),
        [callWithToken]
    );

    const fetchHtsDetails = useCallback(
        async (
            data: HtsDetailsRequest,
            options?: RequestOptions
        ): Promise<HtsDetailsResponse> =>
            callWithToken((token) =>
                api.getHtsDetails(data, withToken(token, options))
            ),
        [callWithToken]
    );

    const fetchHtsSuggestions = useCallback(
        async (
            data: HtsSuggestionRequest,
            options?: RequestOptions
        ): Promise<HtsSuggestionResponse> =>
            callWithToken(async (token) => {
                const descriptionParts = [
                    data.productName?.trim(),
                    data.productDescription?.trim(),
                ].filter(Boolean) as string[];

                const combinedDescription = descriptionParts.join(". ").trim();

                if (combinedDescription.length < 3) {
                    return { suggestions: [] };
                }

                const results = await api.searchHtsCodes(
                    {
                        productDescription: combinedDescription,
                        countryCode: data.destinationCountry,
                        limit: data.limit ?? 8,
                        searchMethod: "HYBRID",
                    },
                    withToken(token, options)
                );

                return {
                    suggestions: results.map((result) => ({
                        htsCode: result.htsCode,
                        description: result.briefDescription,
                        matchScore:
                            typeof result.similarityScore === "number"
                                ? Math.round(result.similarityScore * 100)
                                : 0,
                        countryCode: result.countryCode ?? data.destinationCountry,
                        matchReason: result.matchExplanation ?? result.confidenceLevel ?? undefined,
                        similarityScore: result.similarityScore,
                        confidenceLevel: result.confidenceLevel,
                        htsCodeId: result.htsCodeId,
                    })),
                } satisfies HtsSuggestionResponse;
            }),
        [callWithToken]
    );

    const fetchAgreementNames = useCallback(
        async (options?: RequestOptions): Promise<string[]> =>
            callWithToken((token) =>
                api.getAgreementNames(withToken(token, options))
            ),
        [callWithToken]
    );

    const fetchRateTypeCodes = useCallback(
        async (options?: RequestOptions): Promise<string[]> =>
            callWithToken((token) => api.getRateTypeCodes(withToken(token, options))),
        [callWithToken]
    );

    // Tariff Measures CRUD operations
    const fetchTariffMeasures = useCallback(
        async (
            page: number = 0,
            size: number = 20,
            filters?: {
                search?: string;
                agreement?: string;
                countryCode?: string;
                rateType?: string;
            },
            options?: RequestOptions
        ): Promise<TariffMeasuresResponse> =>
            callWithToken((token) =>
                api.getTariffMeasures(page, size, filters, withToken(token, options))
            ),
        [callWithToken]
    );

    const fetchTariffMeasureById = useCallback(
        async (id: number, options?: RequestOptions): Promise<TariffMeasure> =>
            callWithToken((token) =>
                api.getTariffMeasureById(id, withToken(token, options))
            ),
        [callWithToken]
    );

    const createTariffMeasure = useCallback(
        async (data: any, options?: RequestOptions): Promise<TariffMeasure> => {
            // Get username from Clerk user object (preferred order)
            const username =
                user?.username ||
                user?.firstName ||
                user?.emailAddresses?.[0]?.emailAddress ||
                user?.id ||
                "unknown-user";

            return callWithToken((token) =>
                api.createTariffMeasure(data, username, withToken(token, options))
            );
        },
        [callWithToken, user]
    );

    const updateTariffMeasure = useCallback(
        async (id: number, data: CreateTariffMeasureRequest, options?: RequestOptions): Promise<TariffMeasure> => {
            // Get username from Clerk user object (same logic as create and delete)
            const username = user?.username ||
                user?.firstName ||
                user?.emailAddresses?.[0]?.emailAddress ||
                user?.id ||
                'unknown-user'

            return callWithToken((token) =>
                api.updateTariffMeasure(id, data, username, withToken(token, options))
            );
        },
        [callWithToken, user]
    );

    const deleteTariffMeasure = useCallback(
        async (id: number, options?: RequestOptions): Promise<void> => {
            // Get username from Clerk user object (same logic as create)
            const username =
                user?.username ||
                user?.firstName ||
                user?.emailAddresses?.[0]?.emailAddress ||
                user?.id ||
                "unknown-user";

            return callWithToken((token) =>
                api.deleteTariffMeasure(id, username, withToken(token, options))
            );
        },
        [callWithToken, user]
    );

    const permanentlyDeleteTariffMeasure = useCallback(
        async (id: number, options?: RequestOptions): Promise<void> => {
            // Get username from Clerk user object (same logic as create)
            const username =
                user?.username ||
                user?.firstName ||
                user?.emailAddresses?.[0]?.emailAddress ||
                user?.id ||
                "unknown-user";

            return callWithToken((token) =>
                api.permanentlyDeleteTariffMeasure(
                    id,
                    username,
                    withToken(token, options)
                )
            );
        },
        [callWithToken, user]
    );

    // HTS Code lookup
    const lookupHtsCode = useCallback(
        async (
            htsCode: string,
            countryCode: string,
            options?: RequestOptions
        ): Promise<HtsCode> =>
            callWithToken((token) =>
                api.lookupHtsCode(htsCode, countryCode, withToken(token, options))
            ),
        [callWithToken]
    );

    // Agreements between countries
    const fetchAgreementsBetweenCountries = useCallback(
        async (
            importIso3: string,
            exportIso3: string,
            options?: RequestOptions
        ): Promise<Agreement[]> =>
            callWithToken((token) =>
                api.getAgreementsBetweenCountries(
                    importIso3,
                    exportIso3,
                    withToken(token, options)
                )
            ),
        [callWithToken]
    );

    // Newsroom operations
    const fetchNewsArticles = useCallback(
        async (
            page: number = 0,
            size: number = 20,
            options?: RequestOptions
        ): Promise<PaginatedNewsResponse> =>
            callWithToken((token) =>
                api.getNewsArticles(page, size, withToken(token, options))
            ),
        [callWithToken]
    );

    const fetchNewsArticleById = useCallback(
        async (newsId: number, options?: RequestOptions): Promise<NewsArticle> =>
            callWithToken((token) =>
                api.getNewsArticleById(newsId, withToken(token, options))
            ),
        [callWithToken]
    );

    const fetchNewsImpact = useCallback(
        async (
            htsCode: string,
            importIso3: string,
            exportIso3: string,
            currentTotalDuty: number,
            options?: RequestOptions
        ): Promise<NewsImpactDTO[]> =>
            callWithToken((token) =>
                api.getNewsImpact(htsCode, importIso3, exportIso3, currentTotalDuty, withToken(token, options))
            ),
        [callWithToken]
    );

    const processNews = useCallback(
        async (options?: RequestOptions): Promise<NewsProcessingResponse> =>
            callWithToken((token) => api.processNews(withToken(token, options))),
        [callWithToken]
    );

    const testPerplexity = useCallback(
        async (
            options?: RequestOptions
        ): Promise<{ status: string; message: string; response: string }> =>
            callWithToken((token) => api.testPerplexity(withToken(token, options))),
        [callWithToken]
    );

    // Product operations
    const getProducts = useCallback(
        async (options?: RequestOptions): Promise<Product[]> =>
            callWithToken((token) => api.getProducts(withToken(token, options))),
        [callWithToken]
    );

    const getProductById = useCallback(
        async (id: number, options?: RequestOptions): Promise<Product> =>
            callWithToken((token) =>
                api.getProductById(id, withToken(token, options))
            ),
        [callWithToken]
    );

    const createProduct = useCallback(
        async (data: CreateProductRequest, options?: RequestOptions): Promise<Product> =>
            callWithToken((token) =>
                api.createProduct(data, withToken(token, options))
            ),
        [callWithToken]
    );

    const updateProduct = useCallback(
        async (id: number, data: UpdateProductRequest, options?: RequestOptions): Promise<Product> =>
            callWithToken((token) =>
                api.updateProduct(id, data, withToken(token, options))
            ),
        [callWithToken]
    );

    const deleteProduct = useCallback(
        async (id: number, options?: RequestOptions): Promise<DeleteProductResponse> =>
            callWithToken((token) =>
                api.deleteProduct(id, withToken(token, options))
            ),
        [callWithToken]
    );

    const getProductCount = useCallback(
        async (options?: RequestOptions): Promise<number> =>
            callWithToken((token) =>
                api.getProductCount(withToken(token, options))
            ),
        [callWithToken]
    );

    const getProductsByHtsCode = useCallback(
        async (htsCodeId: number, options?: RequestOptions): Promise<Product[]> =>
            callWithToken((token) =>
                api.getProductsByHtsCode(htsCodeId, withToken(token, options))
            ),
        [callWithToken]
    );

    // Calculation History operations
    const getCalculationStats = useCallback(
        async (options?: RequestOptions): Promise<CalculationStats> =>
            callWithToken((token) =>
                api.getCalculationStats(withToken(token, options))
            ),
        [callWithToken]
    );

    const getSavedCalculations = useCallback(
        async (
            page: number = 0,
            size: number = 20,
            options?: RequestOptions
        ): Promise<PageResponse<CalculationSummary>> =>
            callWithToken((token) =>
                api.getSavedCalculations(page, size, withToken(token, options))
            ),
        [callWithToken]
    );

    const getSavedCalculationById = useCallback(
        async (id: number, options?: RequestOptions): Promise<SavedCalculation> =>
            callWithToken((token) =>
                api.getSavedCalculationById(id, withToken(token, options))
            ),
        [callWithToken]
    );

    const saveCalculation = useCallback(
        async (
            data: SaveCalculationRequest,
            options?: RequestOptions
        ): Promise<{ message: string; calculation: SavedCalculation }> =>
            callWithToken((token) =>
                api.saveCalculation(data, withToken(token, options))
            ),
        [callWithToken]
    );

    const updateCalculation = useCallback(
        async (
            id: number,
            data: UpdateCalculationRequest,
            options?: RequestOptions
        ): Promise<{ message: string; calculation: SavedCalculation }> =>
            callWithToken((token) =>
                api.updateCalculation(id, data, withToken(token, options))
            ),
        [callWithToken]
    );

    const deleteCalculation = useCallback(
        async (id: number, options?: RequestOptions): Promise<DeleteCalculationResponse> =>
            callWithToken((token) =>
                api.deleteCalculation(id, withToken(token, options))
            ),
        [callWithToken]
    );

    return {
        calculateTariff,
        fetchCountries,
        fetchHtsDetails,
        fetchHtsSuggestions,
        getShippingInfo,
        getCustoms,
        getInsuranceInfo,
        discoverCheapestRoute,
        discoverCheapestRouteStream,
        fetchAgreementNames,
        fetchRateTypeCodes,
        // Tariff Measures CRUD
        fetchTariffMeasures,
        fetchTariffMeasureById,
        createTariffMeasure,
        updateTariffMeasure,
        deleteTariffMeasure,
        permanentlyDeleteTariffMeasure,
        // New methods
        lookupHtsCode,
        fetchAgreementsBetweenCountries,
        assessRisk,
        // Newsroom methods
        fetchNewsArticles,
        fetchNewsArticleById,
        fetchNewsImpact,
        processNews,
        testPerplexity,
        // Product methods
        getProducts,
        getProductById,
        createProduct,
        updateProduct,
        deleteProduct,
        getProductCount,
        getProductsByHtsCode,
        // Calculation History methods
        getCalculationStats,
        getSavedCalculations,
        getSavedCalculationById,
        saveCalculation,
        updateCalculation,
        deleteCalculation,
    };
}
