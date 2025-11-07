"use client";

import { useParams } from 'next/navigation';
import { useNewsArticle } from '@/features/newsroom/api';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import { Separator } from '@/components/ui/separator';
import { AlertCircle, TrendingUp, TrendingDown, ExternalLink, Eye, Calendar, MapPin } from 'lucide-react';
import Link from 'next/link';
import { format } from 'date-fns';

export default function NewsArticleDetailPage() {
    const params = useParams();
    const newsId = parseInt(params.newsId as string);
    const { data: article, isLoading, error } = useNewsArticle(newsId);

    if (isLoading) {
        return (
            <div className="container mx-auto py-8 max-w-4xl space-y-6">
                <Skeleton className="h-12 w-3/4" />
                <Skeleton className="h-64" />
                <Skeleton className="h-32" />
            </div>
        );
    }

    if (error || !article) {
        return (
            <div className="container mx-auto py-8 max-w-4xl">
                <Card className="border-destructive">
                    <CardHeader>
                        <CardTitle className="flex items-center gap-2 text-destructive">
                            <AlertCircle className="h-5 w-5" />
                            Article Not Found
                        </CardTitle>
                    </CardHeader>
                    <CardContent>
                        <p>The requested news article could not be found.</p>
                        <Link href="/newsroom">
                            <Button variant="outline" className="mt-4">
                                Back to Newsroom
                            </Button>
                        </Link>
                    </CardContent>
                </Card>
            </div>
        );
    }

    const parsedTags = article.tags ? JSON.parse(article.tags) : [];
    const parsedHtsCodes = article.htsCodes ? JSON.parse(article.htsCodes) : [];
    const parsedCitations = article.citations ? JSON.parse(article.citations) : [];

    const urgencyColors = {
        low: 'bg-green-500/10 text-green-700 dark:text-green-400 border-green-500/20',
        medium: 'bg-yellow-500/10 text-yellow-700 dark:text-yellow-400 border-yellow-500/20',
        high: 'bg-orange-500/10 text-orange-700 dark:text-orange-400 border-orange-500/20',
        urgent: 'bg-red-500/10 text-red-700 dark:text-red-400 border-red-500/20',
    };

    return (
        <div className="min-h-screen bg-white dark:bg-gray-900">
            <div className="container mx-auto py-8 max-w-4xl space-y-6">
                {/* Back Button */}
                <Link href="/newsroom">
                    <Button variant="ghost" size="sm">
                        ← Back to Newsroom
                    </Button>
                </Link>

                {/* Article Header */}
                <Card className="bg-white dark:bg-gray-800 border-gray-200 dark:border-gray-600">
                    <CardHeader>
                        <div className="flex flex-wrap items-center gap-2 mb-4">
                            <Badge
                                variant="outline"
                                className={urgencyColors[article.urgencyLevel as keyof typeof urgencyColors] || ''}
                            >
                                {article.urgencyLevel?.toUpperCase()}
                            </Badge>
                            {article.affectedDirection && (
                                <Badge variant="outline" className="flex items-center gap-1 border-gray-300 dark:border-gray-600">
                                    {article.affectedDirection === 'POSITIVE' ? (
                                        <>
                                            <TrendingUp className="h-3 w-3" />
                                            <span>Cost Decrease</span>
                                        </>
                                    ) : (
                                        <>
                                            <TrendingDown className="h-3 w-3" />
                                            <span>Cost Increase</span>
                                        </>
                                    )}
                                    {article.affectedPercentage && ` ${article.affectedPercentage}%`}
                                </Badge>
                            )}
                            <Badge variant="secondary" className="flex items-center gap-1 bg-gray-100 dark:bg-gray-700 text-gray-700 dark:text-gray-300 border-gray-300 dark:border-gray-600">
                                <Eye className="h-3 w-3" />
                                {article.viewCount} views
                            </Badge>
                        </div>

                        <CardTitle className="text-3xl font-bold leading-tight text-gray-900 dark:text-white">
                            {article.headline}
                        </CardTitle>

                        <div className="flex flex-wrap items-center gap-4 text-sm text-gray-600 dark:text-gray-400 mt-4">
                            <span className="flex items-center gap-1">
                                <Calendar className="h-4 w-4" />
                                {format(new Date(article.createdAt), 'MMMM d, yyyy • h:mm a')}
                            </span>
                            {article.effectiveDate && (
                                <span className="flex items-center gap-1">
                                    <Calendar className="h-4 w-4" />
                                    Effective: {format(new Date(article.effectiveDate), 'MMM d, yyyy')}
                                </span>
                            )}
                            {(article.importCountry || article.exportCountry) && (
                                <span className="flex items-center gap-1">
                                    <MapPin className="h-4 w-4" />
                                    {article.exportCountry?.iso3 || 'N/A'} → {article.importCountry?.iso3 || 'N/A'}
                                </span>
                            )}
                        </div>
                    </CardHeader>

                    <CardContent className="space-y-6">
                        {/* Summary */}
                        <div>
                            <h3 className="text-lg font-semibold mb-2 text-gray-900 dark:text-white">Summary</h3>
                            <p className="text-gray-600 dark:text-gray-400 leading-relaxed whitespace-pre-line">
                                {article.summary}
                            </p>
                        </div>

                        <Separator className="bg-gray-200 dark:bg-gray-600" />

                        {/* Admin Impact */}
                        {article.adminImpact && (
                            <div className="bg-blue-500/10 p-4 rounded-lg border border-blue-500/20">
                                <h3 className="text-lg font-semibold mb-2 flex items-center gap-2 text-gray-900 dark:text-white">
                                    <span className="text-blue-600 dark:text-blue-400">👔</span>
                                    Impact for Administrators
                                </h3>
                                <p className="text-sm leading-relaxed whitespace-pre-line text-gray-600 dark:text-gray-400">
                                    {article.adminImpact}
                                </p>
                            </div>
                        )}

                        {/* User Impact */}
                        {article.userImpact && (
                            <div className="bg-green-500/10 p-4 rounded-lg border border-green-500/20">
                                <h3 className="text-lg font-semibold mb-2 flex items-center gap-2 text-gray-900 dark:text-white">
                                    <span className="text-green-600 dark:text-green-400">👤</span>
                                    Impact for Importers/Exporters
                                </h3>
                                <p className="text-sm leading-relaxed whitespace-pre-line text-gray-600 dark:text-gray-400">
                                    {article.userImpact}
                                </p>
                            </div>
                        )}

                        <Separator className="bg-gray-200 dark:bg-gray-600" />

                        {/* HTS Codes */}
                        {parsedHtsCodes.length > 0 && (
                            <div>
                                <h3 className="text-lg font-semibold mb-3 text-gray-900 dark:text-white">Affected HTS Codes</h3>
                                <div className="flex flex-wrap gap-2">
                                    {parsedHtsCodes.map((code: string, i: number) => (
                                        <Badge key={i} variant="outline" className="font-mono border-gray-300 dark:border-gray-600 text-gray-700 dark:text-gray-300">
                                            {code}
                                        </Badge>
                                    ))}
                                </div>
                            </div>
                        )}

                        {/* Tags */}
                        {parsedTags.length > 0 && (
                            <div>
                                <h3 className="text-lg font-semibold mb-3 text-gray-900 dark:text-white">Tags</h3>
                                <div className="flex flex-wrap gap-2">
                                    {parsedTags.map((tag: string, i: number) => (
                                        <Badge key={i} variant="secondary" className="bg-gray-100 dark:bg-gray-700 text-gray-700 dark:text-gray-300 border-gray-300 dark:border-gray-600">
                                            {tag}
                                        </Badge>
                                    ))}
                                </div>
                            </div>
                        )}

                        <Separator className="bg-gray-200 dark:bg-gray-600" />

                        {/* Citations */}
                        {parsedCitations.length > 0 && (
                            <div>
                                <h3 className="text-lg font-semibold mb-3 text-gray-900 dark:text-white">Sources & Citations</h3>
                                <ul className="space-y-2">
                                    {parsedCitations.map((citation: string, i: number) => (
                                        <li key={i}>
                                            <a
                                                href={citation}
                                                target="_blank"
                                                rel="noopener noreferrer"
                                                className="text-sm text-cyan-500 hover:text-cyan-400 flex items-center gap-2"
                                            >
                                                <ExternalLink className="h-3 w-3" />
                                                {citation}
                                            </a>
                                        </li>
                                    ))}
                                </ul>
                            </div>
                        )}

                        {/* Original Source */}
                        {article.originalUrl && (
                            <div className="pt-4">
                                <a
                                    href={article.originalUrl}
                                    target="_blank"
                                    rel="noopener noreferrer"
                                >
                                    <Button variant="outline" className="w-full bg-white dark:bg-gray-700 border-gray-300 dark:border-gray-600 text-gray-900 dark:text-white hover:bg-gray-50 dark:hover:bg-gray-600 hover:text-cyan-500">
                                        <ExternalLink className="h-4 w-4 mr-2" />
                                        Read Full Article
                                    </Button>
                                </a>
                            </div>
                        )}
                    </CardContent>
                </Card>
            </div>
        </div>
    );
}
