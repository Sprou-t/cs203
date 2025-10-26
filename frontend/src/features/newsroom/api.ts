// API hooks for newsroom features
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useAuthorizedApi } from '@/lib/use-authorized-api';
import { NewsArticle, NewsProcessingResponse, PaginatedNewsResponse } from '@/lib/api-client';

/**
 * Fetch paginated news articles
 */
export function useNewsArticles(page: number = 0, size: number = 20) {
    const { fetchNewsArticles } = useAuthorizedApi();

    return useQuery<PaginatedNewsResponse>({
        queryKey: ['news-articles', page, size],
        queryFn: () => fetchNewsArticles(page, size),
    });
}

/**
 * Fetch single news article by ID
 */
export function useNewsArticle(newsId: number) {
    const { fetchNewsArticleById } = useAuthorizedApi();

    return useQuery<NewsArticle>({
        queryKey: ['news-article', newsId],
        queryFn: () => fetchNewsArticleById(newsId),
        enabled: !!newsId,
    });
}

/**
 * Admin: Manually trigger news processing
 */
export function useProcessNews() {
    const { processNews } = useAuthorizedApi();
    const queryClient = useQueryClient();

    return useMutation<NewsProcessingResponse>({
        mutationFn: () => processNews(),
        onSuccess: () => {
            // Invalidate news articles to refetch with new data
            queryClient.invalidateQueries({ queryKey: ['news-articles'] });
        },
    });
}

/**
 * Admin: Test Perplexity API connection
 */
export function useTestPerplexity() {
    const { testPerplexity } = useAuthorizedApi();

    return useMutation<{ status: string; message: string; response: string }>({
        mutationFn: () => testPerplexity(),
    });
}
