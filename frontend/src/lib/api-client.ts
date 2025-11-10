// Lightweight API client for calling backend calculation endpoints

export interface CalculateTariffRequest {
    importIso3: string;
    exportIso3: string;
    htsCode: string;
    customsValue: number;
    quantity: number;
    quantity2?: number;
    agreementName?: string;
    rateTypeCode?: string;
    year?: number;
}

export interface CalculateTariffResponse {
    htsCode: string;
    agreement: string;
    rateTypeCode: string;
    customsValue: number;
    quantity: number;
    adValPortion: number;
    specificPortion: number;
    otherPortion: number;
    totalDuty: number;
}

export interface CalculateCustomsRequest {
    importIso3: string;
    exportIso3: string;
    htsCode: string;
    customsValue: number;
    transportMode: "air" | "sea" | "land";
}

export interface CalculateCustomsResponse {
    mpfPortion: number;
    hmfPortion: number;
    total: number;
}

export interface ShippingInfoRequest {
    importIso3: string;
    exportIso3: string;
    transportMode: "air" | "sea" | "land";
    volumeCubicMeters: number;
    weightKg: number;
    isHazardous?: boolean;
    isRefrigerated?: boolean;
    isFragile?: boolean;
    riskClass: "VERY_LOW" | "LOW" | "MEDIUM" | "HIGH" | "VERY_HIGH";
}

export interface ShippingInfoResponse {
    transportMode: string;
    freightCost: number;
    currency: string;
    estimatedTransitDays: number;
    distanceKm: number;
    co2EmissionsKg: number;
    exportIso3: string;
    importIso3: string;
    baseRate: number;
    weightSurcharge: number;
    specialHandlingSurcharge: number;
    fuelSurcharge: number;
}

export interface CalculateCustomsRequest {
    importIso3: string;
    exportIso3: string;
    htsCode: string;
    customsValue: number;
    transportMode: "air" | "sea" | "land";
}

export interface CalculateCustomsResponse {
    mpfPortion: number;
    hmfPortion: number;
    total: number;
}

export interface ShippingInfoRequest {
    importIso3: string;
    exportIso3: string;
    transportMode: "air" | "sea" | "land";
    volumeCubicMeters: number;
    weightKg: number;
    isHazardous?: boolean;
    isRefrigerated?: boolean;
    isFragile?: boolean;
    riskClass: "VERY_LOW" | "LOW" | "MEDIUM" | "HIGH" | "VERY_HIGH";
}

export interface ShippingInfoResponse {
    transportMode: string;
    freightCost: number;
    currency: string;
    estimatedTransitDays: number;
    distanceKm: number;
    co2EmissionsKg: number;
    exportIso3: string;
    importIso3: string;
    baseRate: number;
    weightSurcharge: number;
    specialHandlingSurcharge: number;
    fuelSurcharge: number;
}

export interface CalculateCustomsRequest {
    importIso3: string;
    exportIso3: string;
    htsCode: string;
    customsValue: number;
    transportMode: "air" | "sea" | "land";
}

export interface CalculateCustomsResponse {
    mpfPortion: number;
    hmfPortion: number;
    total: number;
}

export interface ShippingInfoRequest {
    importIso3: string;
    exportIso3: string;
    transportMode: "air" | "sea" | "land";
    volumeCubicMeters: number;
    weightKg: number;
    isHazardous?: boolean;
    isRefrigerated?: boolean;
    isFragile?: boolean;
    riskClass: "VERY_LOW" | "LOW" | "MEDIUM" | "HIGH" | "VERY_HIGH";
}

export interface ShippingInfoResponse {
    transportMode: string;
    freightCost: number;
    currency: string;
    estimatedTransitDays: number;
    distanceKm: number;
    co2EmissionsKg: number;
    exportIso3: string;
    importIso3: string;
    baseRate: number;
    weightSurcharge: number;
    specialHandlingSurcharge: number;
    fuelSurcharge: number;
}

export interface InsuranceInfoRequest {
    importIso3: string;
    exportIso3: string;
    htsCode: string;
    customsValue: number;
    transportMode: "air" | "sea" | "land";
    riskClass: "VERY_LOW" | "LOW" | "MEDIUM" | "HIGH" | "VERY_HIGH";
    currency?: string;
    isHazardous?: boolean;
    isRefrigerated?: boolean;
    isFragile?: boolean;
}

export interface InsuranceInfoResponse {
    transportMode: string;
    htsCode: string;
    customsValue: number;
    riskClass: string;
    riskIndex: number;
    insuranceRate: number;
    insuranceCost: number;
    insuredValue: number;
    currency: string;
}

export interface DiscoveryScenarioResult {
    exportIso3: string;
    transportMode: string;
    totalLandedCost: number;
    goodsValue: number;
    totalDuty: number;
    customsFees: number;
    freightCost: number;
    insuranceCost: number;
    distanceKm: number;
    bestOption: boolean;
    heuristicScore?: number;
    tariff: CalculateTariffResponse;
    customs: CalculateCustomsResponse;
    freight: ShippingInfoResponse;
    insurance: InsuranceInfoResponse;
    risk: RiskAssessResponse;
}

export interface CheapestRouteDiscoveryRequest {
    importIso3: string;
    htsCode: string;
    customsValue: number;
    quantity?: number;
    quantity2?: number;
    weightKg?: number;
    volumeCubicMeters?: number;
    isHazardous?: boolean;
    isRefrigerated?: boolean;
    isFragile?: boolean;
    shippingModes?: string[];
    excludedExportCountries?: string[];
    maxEvaluations?: number;
}

export interface CheapestRouteDiscoveryResponse {
    importIso3: string;
    htsCode: string;
    customsValue: number;
    quantity?: number;
    quantity2?: number;
    evaluatedScenarios: number;
    truncated: boolean;
    scenarios: DiscoveryScenarioResult[];
}

export type CheapestRouteProgressEventType =
    | "PREPARING"
    | "STAGE"
    | "STARTED"
    | "SCENARIO_EVALUATED"
    | "SCENARIO_FAILED"
    | "COMPLETED"
    | "ERROR";

export interface CheapestRouteProgressEventBase {
    type: CheapestRouteProgressEventType;
    completed?: number;
    total?: number;
    message?: string;
}

export interface CheapestRoutePreparingEvent
    extends CheapestRouteProgressEventBase {
    type: "PREPARING";
}

export interface CheapestRouteStageEvent
    extends CheapestRouteProgressEventBase {
    type: "STAGE";
    completed: number;
    total: number;
}

export interface CheapestRouteStartedEvent
    extends CheapestRouteProgressEventBase {
    type: "STARTED";
    completed: number;
    total: number;
    totalCandidates?: number;
    importIso3?: string;
    htsCode?: string;
}

export interface CheapestRouteScenarioEvaluatedEvent
    extends CheapestRouteProgressEventBase {
    type: "SCENARIO_EVALUATED";
    completed: number;
    total: number;
    success: true;
    exportIso3?: string;
    transportMode?: string;
    scenario: DiscoveryScenarioResult;
}

export interface CheapestRouteScenarioFailedEvent
    extends CheapestRouteProgressEventBase {
    type: "SCENARIO_FAILED";
    completed: number;
    total: number;
    success: false;
    exportIso3?: string;
    transportMode?: string;
}

export interface CheapestRouteCompletedEvent
    extends CheapestRouteProgressEventBase {
    type: "COMPLETED";
    completed: number;
    total: number;
    truncated?: boolean;
    finalResponse: CheapestRouteDiscoveryResponse;
}

export interface CheapestRouteErrorEvent
    extends CheapestRouteProgressEventBase {
    type: "ERROR";
}

export type CheapestRouteProgressEvent =
    | CheapestRoutePreparingEvent
    | CheapestRouteStageEvent
    | CheapestRouteStartedEvent
    | CheapestRouteScenarioEvaluatedEvent
    | CheapestRouteScenarioFailedEvent
    | CheapestRouteCompletedEvent
    | CheapestRouteErrorEvent;

export interface CheapestRouteStreamHandlers {
    onEvent?: (event: CheapestRouteProgressEvent) => void;
    onStage?: (event: CheapestRouteStageEvent) => void;
    onPreparing?: (event: CheapestRoutePreparingEvent) => void;
    onStarted?: (event: CheapestRouteStartedEvent) => void;
    onScenarioEvaluated?: (event: CheapestRouteScenarioEvaluatedEvent) => void;
    onScenarioFailed?: (event: CheapestRouteScenarioFailedEvent) => void;
    onCompleted?: (event: CheapestRouteCompletedEvent) => void;
    onErrorEvent?: (event: CheapestRouteErrorEvent) => void;
}

export type CheapestRouteStreamOptions = RequestOptions &
    CheapestRouteStreamHandlers;

export interface RiskAssessRequest {
    importIso3: string;
    exportIso3: string;
    htsCode: string;
    customsValue: number;
    transportMode: "air" | "sea" | "land";
    currency?: string;
    isHazardous?: boolean;
    isRefrigerated?: boolean;
    isFragile?: boolean;
}

export interface RiskFactorDetail {
    code: string;
    name: string;
    description: string;
    category: string;
}

export interface RiskAssessResponse {
    riskIndex: number;
    riskClass: "VERY_LOW" | "LOW" | "MEDIUM" | "HIGH" | "VERY_HIGH";
    riskFactors: string[];
    riskFactorDetails: Record<string, RiskFactorDetail>;
    recommendation: string;
}

export interface HtsSuggestionRequest {
    productName: string;
    productDescription?: string;
    destinationCountry: string;
    originCountry?: string;
    limit?: number;
}

export type HtsSemanticSearchMethod = "VECTOR" | "HYBRID" | "FULLTEXT";

export interface HtsSemanticSearchRequest {
    productDescription: string;
    countryCode?: string | null;
    limit?: number;
    searchMethod?: HtsSemanticSearchMethod;
}

export interface HtsSemanticSearchResult {
    htsCodeId?: number;
    htsCode: string;
    briefDescription: string;
    countryCode?: string;
    quantity1Code?: string;
    quantity2Code?: string;
    similarityScore?: number;
    confidenceLevel?: string;
    matchExplanation?: string;
}

export interface Country {
    id: number;
    iso3: string;
    name: string;
    coordinate?: {
        latitude: number;
        longitude: number;
    };
}

export interface HtsSuggestion {
    htsCode: string;
    description: string;
    matchScore: number;
    countryCode?: string;
    matchReason?: string;
    similarityScore?: number;
    confidenceLevel?: string;
    htsCodeId?: number;
}

export interface HtsSuggestionResponse {
    suggestions: HtsSuggestion[];
}

export interface HtsDetailsRequest {
    htsCode: string;
    importCountryCode: string;
    exportCountryCode: string;
    year?: number;
}

export interface RateTypeDetails {
    tariffMeasureId: number;
    rateTypeCode: string;
    agreementName: string;
    needsQuantity1: boolean;
    needsQuantity2: boolean;
    needsCustomsValue: boolean;
    adValRate?: number;
    specificRate?: number;
    otherRate?: number;
    createdAt: string;
    createdBy?: string;
    year?: number;
}

export interface HtsDetailsResponse {
    htsCode: string;
    briefDescription: string;
    quantity1Code?: string;
    quantity2Code?: string;
    availableRateTypes: RateTypeDetails[];
    availableYears?: number[];
    selectedYear?: number;
}

// HTS Code entity interface for lookups
export interface HtsCode {
    id: number;
    htsCode: string;
    briefDescription: string;
    countryCode: string;
    quantity1Code?: string;
    quantity2Code?: string;
    createdAt: string;
    updatedAt: string;
    createdBy?: string;
    updatedBy?: string;
    effectiveFrom: string;
    effectiveTo?: string;
}

// Agreement entity interface
export interface Agreement {
    id: number;
    agreement: string;
    importCountry: {
        id: number;
        iso3: string;
        name: string;
    };
    exportCountry: {
        id: number;
        iso3: string;
        name: string;
    };
    status: string;
    createdAt: string;
    updatedAt: string;
    createdBy?: string;
    updatedBy?: string;
    effectiveFrom: string;
    effectiveTo?: string;
}

// Tariff Measure interfaces for CRUD operations
export interface TariffMeasure {
    id: number;
    htsCode: {
        id: number;
        htsCode: string;
        briefDescription: string;
        countryCode: string;
        quantity1Code?: string;
        quantity2Code?: string;
        createdAt: string;
        updatedAt: string;
        createdBy?: string;
        updatedBy?: string;
        effectiveFrom: string;
        effectiveTo?: string;
    };
    agreement: {
        id: number;
        agreement: string;
        importCountry: {
            id: number;
            iso3: string;
            name: string;
        };
        exportCountry: {
            id: number;
            iso3: string;
            name: string;
        };
        status: string;
        createdAt: string;
        updatedAt: string;
        createdBy?: string;
        updatedBy?: string;
        effectiveFrom: string;
        effectiveTo?: string;
    };
    rateTypeCode: string;
    adValRate: number;
    specificRate: number;
    otherRate: number;
    createdAt: string;
    updatedAt: string;
    createdBy?: string;
    updatedBy?: string;
    effectiveFrom: string;
    effectiveTo?: string;
}

export interface TariffMeasuresResponse {
    content: TariffMeasure[];
    pageable: {
        pageNumber: number;
        pageSize: number;
        sort: {
            sorted: boolean;
            unsorted: boolean;
            empty: boolean;
        };
        offset: number;
        paged: boolean;
        unpaged: boolean;
    };
    totalPages: number;
    totalElements: number;
    last: boolean;
    numberOfElements: number;
    first: boolean;
    size: number;
    number: number;
    sort: {
        sorted: boolean;
        unsorted: boolean;
        empty: boolean;
    };
    empty: boolean;
}

export interface CreateTariffMeasureRequest {
    htsCodeId: number;
    agreementId: number;
    rateTypeCode: string;
    adValRate?: number;
    specificRate?: number;
    otherRate?: number;
    effectiveFrom: string;
    effectiveTo?: string;
}

export class ApiError extends Error {
    public readonly status: number;
    public readonly details?: unknown;
    public readonly fieldErrors?: Record<string, string>;

    constructor(
        message: string,
        status: number,
        details?: unknown,
        fieldErrors?: Record<string, string>
    ) {
        super(message);
        this.name = "ApiError";
        this.status = status;
        this.details = details;
        this.fieldErrors = fieldErrors;
    }
}

export type RequestOptions = {
    token?: string;
    signal?: AbortSignal;
    baseUrl?: string;
    headers?: Record<string, string>;
};

const getBaseUrl = () => {
    return process.env.NEXT_PUBLIC_API_BASE_URL || "http://localhost:8080";
};

async function http<TResponse>(
    path: string,
    init: RequestInit & { token?: string; baseUrl?: string } = {}
): Promise<TResponse> {
    const baseUrl = init.baseUrl ?? getBaseUrl();
    const url = `${baseUrl}${path}`;

    const headers: HeadersInit = {
        "Content-Type": "application/json",
        ...(init.headers || {}),
    };

    if (init.token) {
        (headers as Record<string, string>)[
            "Authorization"
        ] = `Bearer ${init.token}`;
    }

    const response = await fetch(url, {
        ...init,
        headers,
    });

    const contentType = response.headers.get("content-type") || "";
    const isJson = contentType.includes("application/json");

    if (!response.ok) {
        let details: unknown;
        let fieldErrors: Record<string, string> | undefined;
        try {
            details = isJson ? await response.json() : await response.text();
            if (
                isJson &&
                details &&
                typeof details === "object" &&
                "errors" in details
            ) {
                const errObj = details.errors;
                if (errObj && typeof errObj === "object") {
                    fieldErrors = errObj as Record<string, string>;
                }
            }
        } catch {
            details = undefined;
        }
        const message =
            typeof details === "string" && details.length > 0
                ? details
                : typeof details === "object" && details && "message" in details
                    ? String(details.message)
                    : `Request failed with status ${response.status}`;
        throw new ApiError(message, response.status, details, fieldErrors);
    }

    if (response.status === 204) {
        return undefined as unknown as TResponse;
    }
    return (isJson ? await response.json() : await response.text()) as TResponse;
}

type ParsedSseEvent = {
    eventName?: string;
    data?: string;
};

function parseSseEvent(rawChunk: string): ParsedSseEvent {
    const lines = rawChunk.split("\n");
    let eventName: string | undefined;
    const dataLines: string[] = [];

    for (const rawLine of lines) {
        const line = rawLine.trimEnd();
        if (!line || line.startsWith(":")) {
            continue;
        }
        if (line.startsWith("event:")) {
            eventName = line.slice(6).trim().toLowerCase();
            continue;
        }
        if (line.startsWith("data:")) {
            dataLines.push(line.slice(5).trim());
        }
    }

    return {
        eventName,
        data: dataLines.length > 0 ? dataLines.join("\n") : undefined,
    };
}

export async function calculateTariff(
    data: CalculateTariffRequest,
    options?: RequestOptions
): Promise<CalculateTariffResponse> {
    return http<CalculateTariffResponse>("/api/v1/tariffs/calculate", {
        method: "POST",
        body: JSON.stringify(data),
        signal: options?.signal,
        baseUrl: options?.baseUrl,
        // Custom option consumed by http() to attach Authorization header
        ...(options?.token ? { token: options.token } : {}),
    });
}

export async function getCustoms(
    data: CalculateCustomsRequest,
    options?: RequestOptions
): Promise<CalculateCustomsResponse> {
    return http<CalculateCustomsResponse>("/api/v1/customs/calculate", {
        method: "POST",
        body: JSON.stringify(data),
        signal: options?.signal,
        baseUrl: options?.baseUrl,
        // Custom option consumed by http() to attach Authorization header
        ...(options?.token ? { token: options.token } : {}),
    });
}

export async function getShippingInfo(
    data: ShippingInfoRequest,
    options?: RequestOptions
): Promise<ShippingInfoResponse> {
    return http<ShippingInfoResponse>("/api/v1/freight/calculate", {
        method: "POST",
        body: JSON.stringify(data),
        signal: options?.signal,
        baseUrl: options?.baseUrl,
        // Custom option consumed by http() to attach Authorization header
        ...(options?.token ? { token: options.token } : {}),
    });
}

export async function assessRisk(
    data: RiskAssessRequest,
    options?: RequestOptions
): Promise<RiskAssessResponse> {
    return http<RiskAssessResponse>("/api/v1/risk/assess", {
        method: "POST",
        body: JSON.stringify(data),
        signal: options?.signal,
        baseUrl: options?.baseUrl,
        // Custom option consumed by http() to attach Authorization header
        ...(options?.token ? { token: options.token } : {}),
    });
}

export async function getInsuranceInfo(
    data: InsuranceInfoRequest,
    options?: RequestOptions
): Promise<InsuranceInfoResponse> {
    return http<InsuranceInfoResponse>("/api/v1/insurance/calculate", {
        method: "POST",
        body: JSON.stringify(data),
        signal: options?.signal,
        baseUrl: options?.baseUrl,
        // Custom option consumed by http() to attach Authorization header
        ...(options?.token ? { token: options.token } : {}),
    });
}

export async function discoverCheapestRoute(
    data: CheapestRouteDiscoveryRequest,
    options?: RequestOptions
): Promise<CheapestRouteDiscoveryResponse> {
    return http<CheapestRouteDiscoveryResponse>(
        "/api/v1/discovery/cheapest-route",
        {
            method: "POST",
            body: JSON.stringify(data),
            signal: options?.signal,
            baseUrl: options?.baseUrl,
            ...(options?.token ? { token: options.token } : {}),
        }
    );
}

export async function discoverCheapestRouteStream(
    data: CheapestRouteDiscoveryRequest,
    options?: CheapestRouteStreamOptions
): Promise<CheapestRouteDiscoveryResponse> {
    const {
        token,
        signal,
        baseUrl,
        headers,
        onStage,
        onPreparing,
        onEvent,
        onStarted,
        onScenarioEvaluated,
        onScenarioFailed,
        onCompleted,
        onErrorEvent,
    } = options ?? {};

    const controller = new AbortController();
    let abortListener: (() => void) | undefined;

    if (signal) {
        if (signal.aborted) {
            controller.abort();
        } else {
            abortListener = () => controller.abort();
            signal.addEventListener("abort", abortListener, { once: true });
        }
    }

    const urlBase = baseUrl ?? getBaseUrl();
    const url = `${urlBase}/api/v1/discovery/cheapest-route/stream`;

    const requestHeaders: HeadersInit = {
        "Content-Type": "application/json",
        Accept: "text/event-stream",
        ...(headers ?? {}),
    };

    if (token) {
        (
            requestHeaders as Record<string, string>
        ).Authorization = `Bearer ${token}`;
    }

    let response: Response;

    try {
        response = await fetch(url, {
            method: "POST",
            body: JSON.stringify(data),
            headers: requestHeaders,
            signal: controller.signal,
            cache: "no-cache",
        });
    } catch (err) {
        if (err instanceof DOMException && err.name === "AbortError") {
            throw err;
        }
        throw new Error(`Failed to start discovery stream: ${String(err)}`);
    }

    if (!response.ok) {
        let details: unknown;
        try {
            const contentType = response.headers.get("content-type") || "";
            if (contentType.includes("application/json")) {
                details = await response.json();
            } else {
                details = await response.text();
            }
        } catch {
            details = undefined;
        }

        const message =
            details && typeof details === "object" && "message" in details
                ? String((details as Record<string, unknown>).message ?? "")
                : typeof details === "string" && details.length > 0
                    ? details
                    : `Request failed with status ${response.status}`;

        throw new ApiError(message, response.status, details);
    }

    if (!response.body) {
        throw new Error("Streaming not supported in this environment.");
    }

    const reader = response.body.getReader();
    const decoder = new TextDecoder();
    let buffer = "";
    let finalResponse: CheapestRouteDiscoveryResponse | null = null;

    const handleEvent = (eventName: string, dataChunk: string) => {
        if (!dataChunk) {
            return;
        }

        let parsed: CheapestRouteProgressEvent;
        try {
            parsed = JSON.parse(dataChunk) as CheapestRouteProgressEvent;
        } catch (err) {
            console.warn("Failed to parse discovery stream payload", err, dataChunk);
            return;
        }

        onEvent?.(parsed);

        switch (eventName) {
            case "stage": {
                if (parsed.type === "STAGE") {
                    onStage?.(parsed as CheapestRouteStageEvent);
                }
                break;
            }
            case "started": {
                if (parsed.type === "STARTED") {
                    onStarted?.(parsed as CheapestRouteStartedEvent);
                }
                break;
            }
            case "preparing": {
                if (parsed.type === "PREPARING") {
                    onPreparing?.(parsed as CheapestRoutePreparingEvent);
                }
                break;
            }
            case "scenario": {
                if (parsed.type === "SCENARIO_EVALUATED") {
                    onScenarioEvaluated?.(parsed as CheapestRouteScenarioEvaluatedEvent);
                }
                break;
            }
            case "scenario-error": {
                if (parsed.type === "SCENARIO_FAILED") {
                    onScenarioFailed?.(parsed as CheapestRouteScenarioFailedEvent);
                }
                break;
            }
            case "completed": {
                if (parsed.type === "COMPLETED") {
                    finalResponse = (parsed as CheapestRouteCompletedEvent).finalResponse;
                    onCompleted?.(parsed as CheapestRouteCompletedEvent);
                }
                break;
            }
            case "error": {
                if (parsed.type === "ERROR") {
                    onErrorEvent?.(parsed as CheapestRouteErrorEvent);
                    const message =
                        parsed.message && parsed.message.length > 0
                            ? parsed.message
                            : "Cheapest route discovery failed";
                    throw new ApiError(message, 500, parsed);
                }
                break;
            }
            default: {
                // Fall back to type-based dispatch
                if (parsed.type === "COMPLETED") {
                    finalResponse = (parsed as CheapestRouteCompletedEvent).finalResponse;
                    onCompleted?.(parsed as CheapestRouteCompletedEvent);
                } else if (parsed.type === "STAGE") {
                    onStage?.(parsed as CheapestRouteStageEvent);
                }
                break;
            }
        }
    };

    try {
        while (true) {
            const { value, done } = await reader.read();
            if (done) {
                break;
            }

            buffer += decoder.decode(value, { stream: true });
            buffer = buffer.replace(/\r/g, "");

            let boundaryIndex;
            // Process complete events separated by blank lines
            while ((boundaryIndex = buffer.indexOf("\n\n")) !== -1) {
                const rawEvent = buffer.slice(0, boundaryIndex);
                buffer = buffer.slice(boundaryIndex + 2);

                if (!rawEvent.trim()) {
                    continue;
                }

                const { eventName, data } = parseSseEvent(rawEvent);

                if (!data) {
                    continue;
                }

                try {
                    handleEvent(eventName ?? "message", data);
                    if (eventName === "completed" && finalResponse) {
                        // Stop reading once completed event is received
                        await reader.cancel();
                        break;
                    }
                } catch (error) {
                    await reader.cancel();
                    throw error;
                }
            }

            if (finalResponse) {
                break;
            }
        }
    } finally {
        reader.releaseLock();
        if (abortListener) {
            signal?.removeEventListener("abort", abortListener);
        }
    }

    if (!finalResponse) {
        throw new Error("Discovery stream completed without a final response.");
    }

    controller.abort();
    return finalResponse;
}

export async function suggestHtsCodes(
    data: HtsSuggestionRequest,
    options?: RequestOptions
): Promise<HtsSuggestionResponse> {
    return http<HtsSuggestionResponse>("/api/v1/tariffs/hts-suggestions", {
        method: "POST",
        body: JSON.stringify(data),
        signal: options?.signal,
        baseUrl: options?.baseUrl,
        // Custom option consumed by http() to attach Authorization header
        ...(options?.token ? { token: options.token } : {}),
    });
}

export async function searchHtsCodes(
    data: HtsSemanticSearchRequest,
    options?: RequestOptions
): Promise<HtsSemanticSearchResult[]> {
    return http<HtsSemanticSearchResult[]>("/api/v1/hts/search", {
        method: "POST",
        body: JSON.stringify(data),
        signal: options?.signal,
        baseUrl: options?.baseUrl,
        ...(options?.token ? { token: options.token } : {}),
    });
}

export async function getCountries(
    options?: RequestOptions
): Promise<Country[]> {
    return http<Country[]>("/api/v1/countries", {
        method: "GET",
        signal: options?.signal,
        baseUrl: options?.baseUrl,
        ...(options?.token ? { token: options.token } : {}),
    });
}

export async function getHtsDetails(
    data: HtsDetailsRequest,
    options?: RequestOptions
): Promise<HtsDetailsResponse> {
    return http<HtsDetailsResponse>("/api/v1/tariffs/hts-details", {
        method: "POST",
        body: JSON.stringify(data),
        signal: options?.signal,
        baseUrl: options?.baseUrl,
        ...(options?.token ? { token: options.token } : {}),
    });
}

// Tariff Measure CRUD operations with optional filtering
export async function getTariffMeasures(
    page: number = 0,
    size: number = 20,
    filters?: {
        search?: string;
        agreement?: string;
        countryCode?: string;
        rateType?: string;
    },
    options?: RequestOptions
): Promise<TariffMeasuresResponse> {
    // Build query parameters
    const params = new URLSearchParams({
        page: page.toString(),
        size: size.toString(),
    });

    // Add filter parameters if provided
    if (filters?.search) params.append("search", filters.search);
    if (filters?.agreement) params.append("agreement", filters.agreement);
    if (filters?.countryCode) params.append("countryCode", filters.countryCode);
    if (filters?.rateType) params.append("rateType", filters.rateType);

    return http<TariffMeasuresResponse>(
        `/api/v1/tariffs/measures?${params.toString()}`,
        {
            method: "GET",
            signal: options?.signal,
            baseUrl: options?.baseUrl,
            ...(options?.token ? { token: options.token } : {}),
        }
    );
}

export async function getTariffMeasureById(
    id: number,
    options?: RequestOptions
): Promise<TariffMeasure> {
    return http<TariffMeasure>(`/api/v1/tariffs/measures/${id}`, {
        method: "GET",
        signal: options?.signal,
        baseUrl: options?.baseUrl,
        ...(options?.token ? { token: options.token } : {}),
    });
}

export async function createTariffMeasure(
    data: any, // Backend expects full TariffMeasure entity, not just DTO
    createdBy: string, // Pass the actual username
    options?: RequestOptions
): Promise<TariffMeasure> {
    const params = new URLSearchParams({
        createdBy: createdBy,
    });

    return http<TariffMeasure>(`/api/v1/tariffs/measures?${params.toString()}`, {
        method: "POST",
        body: JSON.stringify(data),
        signal: options?.signal,
        baseUrl: options?.baseUrl,
        ...(options?.token ? { token: options.token } : {}),
    });
}

export async function updateTariffMeasure(
    id: number,
    data: CreateTariffMeasureRequest,
    updatedBy: string,
    options?: RequestOptions
): Promise<TariffMeasure> {
    const params = new URLSearchParams({
        updatedBy: updatedBy,
    });

    return http<TariffMeasure>(
        `/api/v1/tariffs/measures/${id}?${params.toString()}`,
        {
            method: "PUT",
            body: JSON.stringify(data),
            signal: options?.signal,
            baseUrl: options?.baseUrl,
            ...(options?.token ? { token: options.token } : {}),
        }
    );
}

export async function deleteTariffMeasure(
    id: number,
    deletedBy: string,
    options?: RequestOptions
): Promise<void> {
    const params = new URLSearchParams({
        deletedBy: deletedBy,
    });

    return http<void>(`/api/v1/tariffs/measures/${id}?${params.toString()}`, {
        method: "DELETE",
        signal: options?.signal,
        baseUrl: options?.baseUrl,
        ...(options?.token ? { token: options.token } : {}),
    });
}

export async function permanentlyDeleteTariffMeasure(
    id: number,
    deletedBy: string,
    options?: RequestOptions
): Promise<void> {
    const params = new URLSearchParams({
        deletedBy: deletedBy,
        permanent: "true",
    });

    return http<void>(`/api/v1/tariffs/measures/${id}?${params.toString()}`, {
        method: "DELETE",
        signal: options?.signal,
        baseUrl: options?.baseUrl,
        ...(options?.token ? { token: options.token } : {}),
    });
}

// Get all unique agreement names/types
export async function getAgreementNames(
    options?: RequestOptions
): Promise<string[]> {
    return http<string[]>("/api/v1/tariffs/agreements/names", {
        method: "GET",
        signal: options?.signal,
        baseUrl: options?.baseUrl,
        ...(options?.token ? { token: options.token } : {}),
    });
}

// Get all unique rate type codes
export async function getRateTypeCodes(
    options?: RequestOptions
): Promise<string[]> {
    return http<string[]>("/api/v1/tariffs/measures/rate-types", {
        method: "GET",
        signal: options?.signal,
        baseUrl: options?.baseUrl,
        ...(options?.token ? { token: options.token } : {}),
    });
}

// Get agreements between two countries
export async function getAgreementsBetweenCountries(
    importIso3: string,
    exportIso3: string,
    options?: RequestOptions
): Promise<Agreement[]> {
    const params = new URLSearchParams({
        importIso3,
        exportIso3,
    });

    return http<Agreement[]>(
        `/api/v1/tariffs/agreements/between-countries?${params.toString()}`,
        {
            method: "GET",
            signal: options?.signal,
            baseUrl: options?.baseUrl,
            ...(options?.token ? { token: options.token } : {}),
        }
    );
}

// Lookup HTS code to get the database ID and details
export async function lookupHtsCode(
    htsCode: string,
    countryCode: string,
    options?: RequestOptions
): Promise<HtsCode> {
    const params = new URLSearchParams({
        htsCode,
        countryCode,
    });

    return http<HtsCode>(
        `/api/v1/tariffs/hts-codes/current?${params.toString()}`,
        {
            method: "GET",
            signal: options?.signal,
            baseUrl: options?.baseUrl,
            ...(options?.token ? { token: options.token } : {}),
        }
    );
}

// ============================================================================
// NEWSROOM API
// ============================================================================

export interface NewsArticle {
    newsId: number;
    headline: string;
    summary: string;
    adminImpact: string;
    userImpact: string;
    originalUrl: string;
    tags: string;
    perplexityId: string;
    urgencyLevel: string;
    publishedAt?: string;
    htsCodes: string;
    citations: string;
    affectedPercentage?: number;
    affectedDirection?: "POSITIVE" | "NEGATIVE";
    effectiveDate?: string;
    importCountry?: Country;
    exportCountry?: Country;
    // Flat country properties (actual API response format)
    importCountryId?: number;
    importCountryName?: string;
    importCountryIso3?: string;
    exportCountryId?: number;
    exportCountryName?: string;
    exportCountryIso3?: string;
    viewCount: number;
    likeCount: number;
    commentCount: number;
    createdAt: string;
    updatedAt: string;
}

export interface NewsProcessingResponse {
    status: string;
    message: string;
    newArticles: number;
    duplicates: number;
    errors: number;
    durationMs: number;
}

export interface PaginatedNewsResponse {
    content: NewsArticle[];
    totalPages: number;
    totalElements: number;
    size: number;
    number: number;
    first: boolean;
    last: boolean;
}

export interface NewsImpactDTO {
    newsId: number;
    headline: string;
    summary: string;
    userImpact: string;
    affectedPercentage: number;
    affectedDirection: 'POSITIVE' | 'NEGATIVE';
    urgencyLevel: string;
    effectiveDate: string;
    matchedHtsCodes: string[];
    predictedCostChange: number;
    predictedNewCost: number;
    importCountryId?: number;
    importCountryName?: string;
    importCountryIso3?: string;
    exportCountryId?: number;
    exportCountryName?: string;
    exportCountryIso3?: string;
    createdAt: string;
}

// Get paginated news articles
export async function getNewsArticles(
    page: number = 0,
    size: number = 20,
    options?: RequestOptions
): Promise<PaginatedNewsResponse> {
    const params = new URLSearchParams({
        page: page.toString(),
        size: size.toString(),
    });

    return http<PaginatedNewsResponse>(`/api/news?${params.toString()}`, {
        method: "GET",
        signal: options?.signal,
        baseUrl: options?.baseUrl,
        ...(options?.token ? { token: options.token } : {}),
    });
}

// Get single news article by ID
export async function getNewsArticleById(
    newsId: number,
    options?: RequestOptions
): Promise<NewsArticle> {
    return http<NewsArticle>(`/api/news/${newsId}`, {
        method: "GET",
        signal: options?.signal,
        baseUrl: options?.baseUrl,
        ...(options?.token ? { token: options.token } : {}),
    });
}

// Admin: Manually trigger news processing
export async function processNews(
    options?: RequestOptions
): Promise<NewsProcessingResponse> {
    return http<NewsProcessingResponse>("/api/admin/newsroom/process-news", {
        method: "POST",
        signal: options?.signal,
        baseUrl: options?.baseUrl,
        ...(options?.token ? { token: options.token } : {}),
    });
}

// Admin: Test Perplexity API
export async function testPerplexity(
    options?: RequestOptions
): Promise<{ status: string; message: string; response: string }> {
    return http<{ status: string; message: string; response: string }>(
        "/api/admin/newsroom/test-perplexity",
        {
            method: "GET",
            signal: options?.signal,
            baseUrl: options?.baseUrl,
            ...(options?.token ? { token: options.token } : {}),
        }
    );
}

// Get news impact predictions for calculator results
export async function getNewsImpact(
    htsCode: string,
    importIso3: string,
    exportIso3: string,
    currentTotalDuty: number,
    options?: RequestOptions
): Promise<NewsImpactDTO[]> {
    const params = new URLSearchParams({
        htsCode,
        importIso3,
        exportIso3,
        currentTotalDuty: currentTotalDuty.toString(),
    });

    return http<NewsImpactDTO[]>(`/api/news/impact?${params}`, {
        method: 'GET',
        signal: options?.signal,
        baseUrl: options?.baseUrl,
        ...(options?.token ? { token: options.token } : {}),
    });
}

// ==================== Product Management ====================

export interface HtsCodeInfo {
    id: number;
    htsCode: string;
    briefDescription: string;
    countryCode: string;
}

export interface Product {
    id: number;
    name?: string;
    notes?: string;
    htsCode: HtsCodeInfo;
    importCountryIso3?: string;
    exportCountryIso3?: string;
    weightKg?: number;
    volumeCubicMeters?: number;
    goodsValue?: number;
    createdAt: string;
    updatedAt: string;
}

export interface CreateProductRequest {
    name?: string;
    notes?: string;
    htsCodeId: number;
    importCountryIso3?: string | null;
    exportCountryIso3?: string | null;
    weightKg?: number;
    volumeCubicMeters?: number;
    goodsValue?: number;
}

export interface UpdateProductRequest {
    name?: string;
    notes?: string;
    htsCodeId?: number;
    importCountryIso3?: string | null;
    exportCountryIso3?: string | null;
    weightKg?: number;
    volumeCubicMeters?: number;
    goodsValue?: number;
}

export interface DeleteProductResponse {
    message: string;
    productId: number;
    productName?: string;
}

// Get all products for the current user
export async function getProducts(
    options?: RequestOptions
): Promise<Product[]> {
    return http<Product[]>("/api/v1/products", {
        method: "GET",
        signal: options?.signal,
        baseUrl: options?.baseUrl,
        ...(options?.token ? { token: options.token } : {}),
    });
}

// Get a specific product by ID
export async function getProductById(
    id: number,
    options?: RequestOptions
): Promise<Product> {
    return http<Product>(`/api/v1/products/${id}`, {
        method: "GET",
        signal: options?.signal,
        baseUrl: options?.baseUrl,
        ...(options?.token ? { token: options.token } : {}),
    });
}

// Create a new product
export async function createProduct(
    data: CreateProductRequest,
    options?: RequestOptions
): Promise<Product> {
    return http<Product>("/api/v1/products", {
        method: "POST",
        body: JSON.stringify(data),
        signal: options?.signal,
        baseUrl: options?.baseUrl,
        ...(options?.token ? { token: options.token } : {}),
    });
}

// Update an existing product
export async function updateProduct(
    id: number,
    data: UpdateProductRequest,
    options?: RequestOptions
): Promise<Product> {
    return http<Product>(`/api/v1/products/${id}`, {
        method: "PUT",
        body: JSON.stringify(data),
        signal: options?.signal,
        baseUrl: options?.baseUrl,
        ...(options?.token ? { token: options.token } : {}),
    });
}

// Delete a product
export async function deleteProduct(
    id: number,
    options?: RequestOptions
): Promise<DeleteProductResponse> {
    return http<DeleteProductResponse>(`/api/v1/products/${id}`, {
        method: "DELETE",
        signal: options?.signal,
        baseUrl: options?.baseUrl,
        ...(options?.token ? { token: options.token } : {}),
    });
}

// Get product count for the current user
export async function getProductCount(
    options?: RequestOptions
): Promise<number> {
    return http<number>("/api/v1/products/count", {
        method: "GET",
        signal: options?.signal,
        baseUrl: options?.baseUrl,
        ...(options?.token ? { token: options.token } : {}),
    });
}

// Get products by HTS code
export async function getProductsByHtsCode(
    htsCodeId: number,
    options?: RequestOptions
): Promise<Product[]> {
    return http<Product[]>(`/api/v1/products/by-hts-code/${htsCodeId}`, {
        method: "GET",
        signal: options?.signal,
        baseUrl: options?.baseUrl,
        ...(options?.token ? { token: options.token } : {}),
    });
}

// ==================== Calculation History Types ====================

export interface CalculationInputParams {
    id: number;
    quantity: number;
    goodsValue: number;
    weightKg: number;
    volumeCubicMeters: number;
    isHazardous: boolean;
    isRefrigerated: boolean;
    isFragile: boolean;
    hasSpecialHandling: boolean;
    specialHandlingCount: number;
}

export interface CalculationBreakdown {
    id: number;
    goodsValue: number;
    adValorem: number;
    specificDuty: number;
    otherDuties: number;
    mpf: number;
    hmf: number;
    freightCost: number;
    insuranceCost: number;
    totalDuties: number;
    totalCustomsFees: number;
}

export interface CalculationScenario {
    id: number;
    scenarioName: string;
    exportCountryIso3: string;
    exportCountryName: string;
    shippingMethod: string;
    grandTotal: number;
    breakdown: CalculationBreakdown | null;
}

export interface SavedCalculation {
    id: number;
    calculationName: string;
    notes: string | null;
    productName: string | null;
    htsCode: string;
    importCountryIso3: string;
    importCountryName: string;
    scenarios: CalculationScenario[];
    bestScenarioId: number | null;
    inputParams: CalculationInputParams | null;
    createdAt: string;
    updatedAt: string;
}

export interface CalculationSummary {
    id: number;
    calculationName: string;
    productName: string | null;
    htsCode: string;
    importCountryIso3: string;
    importCountryName: string;
    bestScenarioName: string;
    bestScenarioTotal: number;
    scenarioCount: number;
    createdAt: string;
    updatedAt: string;
}

export interface CalculationStats {
    totalCalculations: number;
    calculationsChangePercent: number | null;
    totalDutiesCalculated: number;
    dutiesChangePercent: number | null;
    uniqueCountriesCount: number;
    countriesChangePercent: number | null;
    recentActivity: RecentActivityItem[];
    shippingMethodStats: Record<string, number>;
    topExportCountries: CountryUsageStat[];
}

export interface RecentActivityItem {
    id: number;
    action: string;
    productName: string | null;
    route: string;
    amount: number;
    timeAgo: string;
    status: string;
}

export interface CountryUsageStat {
    countryName: string;
    countryIso3: string;
    usageCount: number;
    avgCost: number;
}

export interface SaveCalculationRequest {
    calculationName: string;
    notes: string | null;
    productName: string | null;
    htsCode: string;
    importCountryIso3: string;
    inputParams: {
        quantity: number;
        goodsValue: number;
        weightKg: number;
        volumeCubicMeters: number;
        isHazardous: boolean;
        isRefrigerated: boolean;
        isFragile: boolean;
    };
    scenarios: {
        externalId: string;
        scenarioName: string;
        exportCountryIso3: string;
        shippingMethod: string;
        grandTotal: number;
        breakdown: {
            goodsValue: number;
            adValorem: number;
            specificDuty: number;
            otherDuties: number;
            mpf: number;
            hmf: number;
            freightCost: number;
            insuranceCost: number;
        };
    }[];
    bestScenarioExternalId: string;
}

export interface UpdateCalculationRequest {
    calculationName?: string;
    notes?: string;
}

export interface DeleteCalculationResponse {
    message: string;
    calculationId: number;
    deletedAt: string;
}

export interface PageResponse<T> {
    content: T[];
    pageable: {
        pageNumber: number;
        pageSize: number;
        sort: {
            empty: boolean;
            sorted: boolean;
            unsorted: boolean;
        };
        offset: number;
        paged: boolean;
        unpaged: boolean;
    };
    last: boolean;
    totalPages: number;
    totalElements: number;
    size: number;
    number: number;
    sort: {
        empty: boolean;
        sorted: boolean;
        unsorted: boolean;
    };
    first: boolean;
    numberOfElements: number;
    empty: boolean;
}

// ==================== Calculation History API Methods ====================

// Get user's calculation statistics for dashboard
export async function getCalculationStats(
    options?: RequestOptions
): Promise<CalculationStats> {
    return http<CalculationStats>("/api/v1/calculations/stats", {
        method: "GET",
        signal: options?.signal,
        baseUrl: options?.baseUrl,
        ...(options?.token ? { token: options.token } : {}),
    });
}

// Get all saved calculations (paginated)
export async function getSavedCalculations(
    page: number = 0,
    size: number = 20,
    options?: RequestOptions
): Promise<PageResponse<CalculationSummary>> {
    const params = new URLSearchParams({
        page: String(page),
        size: String(size),
        sort: "createdAt,desc",
    });

    return http<PageResponse<CalculationSummary>>(`/api/v1/calculations?${params}`, {
        method: "GET",
        signal: options?.signal,
        baseUrl: options?.baseUrl,
        ...(options?.token ? { token: options.token } : {}),
    });
}

// Get a specific calculation by ID
export async function getSavedCalculationById(
    id: number,
    options?: RequestOptions
): Promise<SavedCalculation> {
    return http<SavedCalculation>(`/api/v1/calculations/${id}`, {
        method: "GET",
        signal: options?.signal,
        baseUrl: options?.baseUrl,
        ...(options?.token ? { token: options.token } : {}),
    });
}

// Save a new calculation
export async function saveCalculation(
    data: SaveCalculationRequest,
    options?: RequestOptions
): Promise<{ message: string; calculation: SavedCalculation }> {
    return http<{ message: string; calculation: SavedCalculation }>("/api/v1/calculations", {
        method: "POST",
        body: JSON.stringify(data),
        signal: options?.signal,
        baseUrl: options?.baseUrl,
        ...(options?.token ? { token: options.token } : {}),
    });
}

// Update calculation metadata (name and notes)
export async function updateCalculation(
    id: number,
    data: UpdateCalculationRequest,
    options?: RequestOptions
): Promise<{ message: string; calculation: SavedCalculation }> {
    return http<{ message: string; calculation: SavedCalculation }>(`/api/v1/calculations/${id}`, {
        method: "PUT",
        body: JSON.stringify(data),
        signal: options?.signal,
        baseUrl: options?.baseUrl,
        ...(options?.token ? { token: options.token } : {}),
    });
}

// Delete a saved calculation
export async function deleteCalculation(
    id: number,
    options?: RequestOptions
): Promise<DeleteCalculationResponse> {
    return http<DeleteCalculationResponse>(`/api/v1/calculations/${id}`, {
        method: "DELETE",
        signal: options?.signal,
        baseUrl: options?.baseUrl,
        ...(options?.token ? { token: options.token } : {}),
    });
}


export const api = {
    calculateTariff,
    suggestHtsCodes,
    getCountries,
    getHtsDetails,
    getShippingInfo,
    getCustoms,
    getInsuranceInfo,
    assessRisk,
    // Tariff Measure CRUD operations
    getTariffMeasures,
    getTariffMeasureById,
    createTariffMeasure,
    updateTariffMeasure,
    deleteTariffMeasure,
    permanentlyDeleteTariffMeasure,
    // Agreement operations
    getAgreementNames,
    getRateTypeCodes,
    getAgreementsBetweenCountries,
    // HTS code operations
    lookupHtsCode,
    searchHtsCodes,
    discoverCheapestRoute,
    discoverCheapestRouteStream,
    // Newsroom operations
    getNewsArticles,
    getNewsArticleById,
    getNewsImpact,
    processNews,
    testPerplexity,
    // Product operations
    getProducts,
    getProductById,
    createProduct,
    updateProduct,
    deleteProduct,
    getProductCount,
    getProductsByHtsCode,
    // Calculation History operations
    getCalculationStats,
    getSavedCalculations,
    getSavedCalculationById,
    saveCalculation,
    updateCalculation,
    deleteCalculation,
};

