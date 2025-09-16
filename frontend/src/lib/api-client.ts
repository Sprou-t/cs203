// Lightweight API client for calling backend calculation endpoints

export interface CalculateTariffRequest {
  importIso3: string
  exportIso3: string
  htsCode: string
  customsValue: number
  quantity: number
  quantity2?: number
  agreementName?: string
  rateTypeCode?: string
}

export interface CalculateTariffResponse {
  htsCode: string
  agreement: string
  rateTypeCode: string
  customsValue: number
  quantity: number
  adValPortion: number
  specificPortion: number
  otherPortion: number
  mpfPortion: number
  totalDuty: number
}

export interface HtsSuggestionRequest {
  productName: string
  productDescription?: string
  destinationCountry: string
  originCountry?: string
  limit?: number
}

export interface HtsSuggestion {
  htsCode: string
  description: string
  matchScore: number
  matchReason: string
  countryCode: string
}

export interface HtsSuggestionResponse {
  suggestions: HtsSuggestion[]
}

export class ApiError extends Error {
  public readonly status: number
  public readonly details?: unknown
  public readonly fieldErrors?: Record<string, string>

  constructor(message: string, status: number, details?: unknown, fieldErrors?: Record<string, string>) {
    super(message)
    this.name = 'ApiError'
    this.status = status
    this.details = details
    this.fieldErrors = fieldErrors
  }
}

type RequestOptions = {
  token?: string
  signal?: AbortSignal
  baseUrl?: string
  headers?: Record<string, string>
}

const getBaseUrl = () => {
  return process.env.NEXT_PUBLIC_API_BASE_URL || 'http://localhost:8080'
}

async function http<TResponse>(
  path: string,
  init: RequestInit & { token?: string; baseUrl?: string } = {}
): Promise<TResponse> {
  const baseUrl = init.baseUrl ?? getBaseUrl()
  const url = `${baseUrl}${path}`

  const headers: HeadersInit = {
    'Content-Type': 'application/json',
    ...(init.headers || {}),
  }

  if ((init as any).token) {
    ;(headers as Record<string, string>)['Authorization'] = `Bearer ${(init as any).token}`
  }

  const response = await fetch(url, {
    ...init,
    headers,
  })

  const contentType = response.headers.get('content-type') || ''
  const isJson = contentType.includes('application/json')

  if (!response.ok) {
    let details: unknown
    let fieldErrors: Record<string, string> | undefined
    try {
      details = isJson ? await response.json() : await response.text()
      if (isJson && details && typeof details === 'object' && 'errors' in (details as any)) {
        const errObj = (details as any).errors
        if (errObj && typeof errObj === 'object') {
          fieldErrors = errObj as Record<string, string>
        }
      }
    } catch {
      details = undefined
    }
    const message = typeof details === 'string' && details.length > 0
      ? details
      : (typeof details === 'object' && details && 'message' in (details as any)
        ? String((details as any).message)
        : `Request failed with status ${response.status}`)
    throw new ApiError(message, response.status, details, fieldErrors)
  }

  if (response.status === 204) {
    return undefined as unknown as TResponse
  }

  return (isJson ? await response.json() : (await response.text())) as TResponse
}

export async function calculateTariff(
  data: CalculateTariffRequest,
  options?: RequestOptions
): Promise<CalculateTariffResponse> {
  return http<CalculateTariffResponse>('/api/tariffs/calculate', {
    method: 'POST',
    body: JSON.stringify(data),
    signal: options?.signal,
    baseUrl: options?.baseUrl,
    // Custom option consumed by http() to attach Authorization header
    ...(options?.token ? { token: options.token } : {}),
  })
}

export async function suggestHtsCodes(
  data: HtsSuggestionRequest,
  options?: RequestOptions
): Promise<HtsSuggestionResponse> {
  return http<HtsSuggestionResponse>('/api/tariffs/hts-suggestions', {
    method: 'POST',
    body: JSON.stringify(data),
    signal: options?.signal,
    baseUrl: options?.baseUrl,
    // Custom option consumed by http() to attach Authorization header
    ...(options?.token ? { token: options.token } : {}),
  })
}

export const api = {
  calculateTariff,
  suggestHtsCodes,
}


