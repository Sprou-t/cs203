// Type definitions for newsroom features
export interface NewsArticle {
    newsId: number;
    headline: string;
    summary: string;
    adminImpact: string;
    userImpact: string;
    originalUrl: string;
    tags: string; // JSON array as string
    perplexityId: string;
    urgencyLevel: 'low' | 'medium' | 'high' | 'urgent';
    publishedAt?: string; // ISO timestamp when article was published
    htsCodes: string; // JSON array as string
    citations: string; // JSON array as string
    affectedPercentage?: number;
    affectedDirection?: 'POSITIVE' | 'NEGATIVE';
    effectiveDate?: string; // LocalDate as ISO string
    importCountry?: Country;
    exportCountry?: Country;
    viewCount: number;
    likeCount: number;
    commentCount: number;
    createdAt: string; // LocalDateTime as ISO string
    updatedAt: string;
}

export interface Country {
    countryId: number;
    name: string;
    iso3: string;
    iso2: string;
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
