"use client";

import { useState } from 'react';
import { useNewsArticles } from '@/features/newsroom/api';
import { NewsArticle } from '@/lib/api-client';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import { AlertCircle, TrendingUp, TrendingDown, Minus, Eye, MessageSquare, ThumbsUp, ExternalLink, ChevronLeft, ChevronRight, MapPin } from 'lucide-react';
import Link from 'next/link';
import { format } from 'date-fns';

export default function NewsroomPage() {
    const [page, setPage] = useState(0);
    const { data, isLoading, error } = useNewsArticles(page, 20);

    if (isLoading) {
        return (
            <div className="container mx-auto py-8 space-y-4">
                <Skeleton className="h-12 w-64" />
                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                    {[...Array(6)].map((_, i) => (
                        <Skeleton key={i} className="h-96" />
                    ))}
                </div>
            </div>
        );
    }

    if (error) {
        return (
            <div className="container mx-auto py-8">
                <Card className="border-destructive">
                    <CardHeader>
                        <CardTitle className="flex items-center gap-2 text-destructive">
                            <AlertCircle className="h-5 w-5" />
                            Error Loading News
                        </CardTitle>
                    </CardHeader>
                    <CardContent>
                        <p>Failed to load trade news articles. Please try again later.</p>
                    </CardContent>
                </Card>
            </div>
        );
    }

    const articles = data?.content || [];
    const totalPages = data?.totalPages || 0;

    return (
        <div className="min-h-screen bg-white dark:bg-gray-900">
            <div className="container mx-auto py-8 space-y-6">
                {/* Header */}
                <div className="flex items-center justify-between">
                    <div>
                    <h1 className="text-4xl font-bold mb-2 text-cyan-500">Trade Newsroom</h1>
                        <p className="text-gray-600 dark:text-gray-400 mt-2">
                            Stay updated with the latest tariff changes and trade policy news
                        </p>
                    </div>
                </div>

                {/* News Grid */}
                {articles.length === 0 ? (
                    <Card className="bg-white dark:bg-gray-800 border-gray-200 dark:border-gray-600">
                        <CardContent className="py-12 text-center">
                            <p className="text-gray-600 dark:text-gray-400">No news articles available yet.</p>
                            <p className="text-sm text-gray-500 dark:text-gray-500 mt-2">
                                Check back later for the latest trade news updates.
                            </p>
                        </CardContent>
                    </Card>
                ) : (
                    <>
                        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                            {articles.map((article) => (
                                <NewsCard key={article.newsId} article={article} />
                            ))}
                        </div>

                        {/* Pagination */}
                        {totalPages > 1 && (
                            <div className="flex items-center justify-center gap-4 mt-8">
                                <Button
                                    variant="outline"
                                    size="sm"
                                    onClick={() => setPage((p) => Math.max(0, p - 1))}
                                    disabled={page === 0}
                                >
                                    <ChevronLeft className="h-4 w-4 mr-1" />
                                    Previous
                                </Button>
                                <span className="text-sm text-muted-foreground">
                                    Page {page + 1} of {totalPages}
                                </span>
                                <Button
                                    variant="outline"
                                    size="sm"
                                    onClick={() => setPage((p) => Math.min(totalPages - 1, p + 1))}
                                    disabled={page >= totalPages - 1}
                                >
                                    Next
                                    <ChevronRight className="h-4 w-4 ml-1" />
                                </Button>
                            </div>
                        )}
                    </>
                )}
            </div>
        </div>
    );
}

// News Card Component (daily.dev style)
function NewsCard({ article }: { article: NewsArticle }) {
    const urgencyColors = {
        low: 'bg-green-500/10 text-green-700 dark:text-green-400 border-green-500/20',
        medium: 'bg-yellow-500/10 text-yellow-700 dark:text-yellow-400 border-yellow-500/20',
        high: 'bg-orange-500/10 text-orange-700 dark:text-orange-400 border-orange-500/20',
        urgent: 'bg-red-500/10 text-red-700 dark:text-red-400 border-red-500/20',
    };

    const costBadgeColors = {
        POSITIVE: 'bg-green-500/10 text-green-700 dark:text-green-400 border-green-500/20',
        NEGATIVE: 'bg-red-500/10 text-red-700 dark:text-red-400 border-red-500/20',
    };

    const parsedTags = article.tags ? JSON.parse(article.tags) : [];

    return (
        <Link href={`/newsroom/${article.newsId}`} className="block h-full">
            <Card className="group h-full hover:shadow-lg hover:border-cyan-500/50 transition-all duration-200 flex flex-col bg-white dark:bg-gray-800 border-gray-200 dark:border-gray-600 hover:bg-gray-50 dark:hover:bg-gray-700 cursor-pointer">
                <CardHeader className="flex-none">
                    <div className="flex items-start justify-between gap-2 mb-2">
                        <div className="flex items-center gap-2 flex-wrap">
                            <Badge
                                variant="outline"
                                className={urgencyColors[article.urgencyLevel as keyof typeof urgencyColors] || ''}
                            >
                                {article.urgencyLevel?.toUpperCase()}
                            </Badge>
                            {article.affectedDirection && article.affectedPercentage !== 0 && (
                                <Badge 
                                    variant="outline" 
                                    className={`flex items-center gap-1.5 font-medium ${costBadgeColors[article.affectedDirection as keyof typeof costBadgeColors] || 'bg-gray-500/10 text-gray-700 dark:text-gray-400 border-gray-500/20'}`}
                                >
                                    {article.affectedDirection === 'POSITIVE' ? (
                                        <>
                                            <TrendingDown className="h-3.5 w-3.5" />
                                            <span>↓ {article.affectedPercentage}%</span>
                                        </>
                                    ) : article.affectedDirection === 'NEGATIVE' ? (
                                        <>
                                            <TrendingUp className="h-3.5 w-3.5" />
                                            <span>↑ {article.affectedPercentage}%</span>
                                        </>
                                    ) : null}
                                </Badge>
                            )}
                            {(article.importCountryIso3 || article.exportCountryIso3) && (
                                <Badge
                                    variant="outline"
                                    className="flex items-center gap-1.5 bg-blue-500/10 text-blue-700 dark:text-blue-400 border-blue-500/20"
                                >
                                    <MapPin className="h-3.5 w-3.5" />
                                    <span>
                                        {article.exportCountryIso3 || "N/A"} → {article.importCountryIso3 || "N/A"}
                                    </span>
                                </Badge>
                            )}
                        </div>
                    </div>
                    <CardTitle className="text-lg leading-tight line-clamp-2 text-gray-900 dark:text-white group-hover:text-cyan-500 transition-colors">
                        {article.headline}
                    </CardTitle>
                    <CardDescription className="text-xs text-gray-600 dark:text-gray-400">
                        {format(new Date(article.publishedAt ?? article.createdAt), 'MMM d, yyyy • h:mm a')}
                    </CardDescription>
                </CardHeader>

                <CardContent className="flex-1 flex flex-col justify-between space-y-4">
                    <div>
                        <p className="text-sm line-clamp-3 text-gray-600 dark:text-gray-400">
                            {article.summary}
                        </p>
                    </div>

                    {/* Tags */}
                    {parsedTags.length > 0 && (
                        <div className="flex flex-wrap gap-1">
                            {parsedTags.slice(0, 3).map((tag: string, i: number) => (
                                <Badge key={i} variant="secondary" className="text-xs bg-gray-100 dark:bg-gray-700 text-gray-700 dark:text-gray-300 border-gray-300 dark:border-gray-600">
                                    {tag}
                                </Badge>
                            ))}
                            {parsedTags.length > 3 && (
                                <Badge variant="secondary" className="text-xs bg-gray-100 dark:bg-gray-700 text-gray-700 dark:text-gray-300 border-gray-300 dark:border-gray-600">
                                    +{parsedTags.length - 3}
                                </Badge>
                            )}
                        </div>
                    )}

                    {/* Metadata Footer */}
                    <div className="flex items-center justify-between text-xs text-gray-600 dark:text-gray-400 border-t border-gray-200 dark:border-gray-600 pt-3">
                        <div className="flex items-center gap-3">
                            <span className="flex items-center gap-1">
                                <Eye className="h-3 w-3" />
                                {article.viewCount}
                            </span>
                            <span className="flex items-center gap-1">
                                <ThumbsUp className="h-3 w-3" />
                                {article.likeCount}
                            </span>
                            <span className="flex items-center gap-1">
                                <MessageSquare className="h-3 w-3" />
                                {article.commentCount}
                            </span>
                        </div>
                        {article.originalUrl && (
                            <span
                                onClick={(e) => {
                                    e.preventDefault();
                                    e.stopPropagation();
                                    window.open(article.originalUrl, '_blank');
                                }}
                                className="flex items-center gap-1 hover:text-cyan-500 transition-colors"
                            >
                                <ExternalLink className="h-3 w-3" />
                            </span>
                        )}
                    </div>
                </CardContent>
            </Card>
        </Link>
    );
}
