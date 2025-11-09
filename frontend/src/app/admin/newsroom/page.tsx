"use client";

import { useProcessNews, useTestPerplexity } from '@/features/newsroom/api';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Alert, AlertDescription } from '@/components/ui/alert';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Loader2, CheckCircle2, AlertCircle, Newspaper, Zap } from 'lucide-react';
import { useState, useEffect } from 'react';
import { useRouter } from 'next/navigation';
import { useRole } from '@/features/roles/hooks/useRole';

export default function AdminNewsroomPage() {
    const processNews = useProcessNews();
    const testPerplexity = useTestPerplexity();
    const [testResult, setTestResult] = useState<string | null>(null);
    const router = useRouter();
    const { isAdmin, isLoading } = useRole();

    // Redirect non-admin users to dashboard
    useEffect(() => {
        if (!isLoading && !isAdmin) {
            router.push('/dashboard');
        }
    }, [isAdmin, isLoading, router]);

    // Show loading state while checking permissions
    if (isLoading) {
        return (
            <div className="container mx-auto py-8 max-w-4xl space-y-6">
                <Skeleton className="h-20 w-full" />
                <Skeleton className="h-64 w-full" />
                <Skeleton className="h-64 w-full" />
            </div>
        );
    }

    // Show access denied if not admin
    if (!isAdmin) {
        return (
            <div className="container mx-auto py-8 max-w-4xl">
                <Alert variant="destructive">
                    <AlertCircle className="h-4 w-4" />
                    <AlertDescription>
                        You don't have permission to access this page. Redirecting...
                    </AlertDescription>
                </Alert>
            </div>
        );
    }

    const handleProcessNews = () => {
        processNews.mutate();
    };

    const handleTestPerplexity = () => {
        testPerplexity.mutate(undefined, {
            onSuccess: (data) => {
                setTestResult(JSON.stringify(data, null, 2));
            },
        });
    };

    return (
        <div className="container mx-auto py-8 max-w-4xl space-y-6">
            <div>
                <h1 className="text-4xl font-bold">Newsroom Admin</h1>
                <p className="text-muted-foreground mt-2">
                    Manage news processing and test API connections
                </p>
            </div>

            {/* Process News Card */}
            <Card>
                <CardHeader>
                    <CardTitle className="flex items-center gap-2">
                        <Newspaper className="h-5 w-5" />
                        Manual News Processing
                    </CardTitle>
                    <CardDescription>
                        Manually trigger news fetching from Perplexity API. The scheduled job runs automatically every 12 hours at 9 AM and 9 PM.
                    </CardDescription>
                </CardHeader>
                <CardContent className="space-y-4">
                    <Button
                        onClick={handleProcessNews}
                        disabled={processNews.isPending}
                        size="lg"
                        className="w-full"
                    >
                        {processNews.isPending ? (
                            <>
                                <Loader2 className="mr-2 h-4 w-4 animate-spin" />
                                Processing News...
                            </>
                        ) : (
                            <>
                                <Zap className="mr-2 h-4 w-4" />
                                Fetch Latest Trade News
                            </>
                        )}
                    </Button>

                    {processNews.isSuccess && processNews.data && (
                        <Alert className="border-green-500 bg-green-50 dark:bg-green-950/20">
                            <CheckCircle2 className="h-4 w-4 text-green-600" />
                            <AlertDescription className="ml-2 space-y-2">
                                <p className="font-semibold text-green-800 dark:text-green-200">
                                    News processing completed successfully!
                                </p>
                                <div className="flex flex-wrap gap-2 text-sm">
                                    <Badge variant="secondary">
                                        ✅ {processNews.data.newArticles} new articles
                                    </Badge>
                                    <Badge variant="outline">
                                        🔄 {processNews.data.duplicates} duplicates
                                    </Badge>
                                    <Badge variant="outline">
                                        ❌ {processNews.data.errors} errors
                                    </Badge>
                                    <Badge variant="outline">
                                        ⏱️ {processNews.data.durationMs}ms
                                    </Badge>
                                </div>
                            </AlertDescription>
                        </Alert>
                    )}

                    {processNews.isError && (
                        <Alert variant="destructive">
                            <AlertCircle className="h-4 w-4" />
                            <AlertDescription className="ml-2">
                                Failed to process news. Please check your Perplexity API key and try again.
                            </AlertDescription>
                        </Alert>
                    )}
                </CardContent>
            </Card>

            {/* Test Perplexity API Card */}
            <Card>
                <CardHeader>
                    <CardTitle className="flex items-center gap-2">
                        <Zap className="h-5 w-5" />
                        Test Perplexity API
                    </CardTitle>
                    <CardDescription>
                        Verify that your Perplexity API key is working correctly
                    </CardDescription>
                </CardHeader>
                <CardContent className="space-y-4">
                    <Button
                        onClick={handleTestPerplexity}
                        disabled={testPerplexity.isPending}
                        variant="outline"
                        className="w-full"
                    >
                        {testPerplexity.isPending ? (
                            <>
                                <Loader2 className="mr-2 h-4 w-4 animate-spin" />
                                Testing Connection...
                            </>
                        ) : (
                            'Test API Connection'
                        )}
                    </Button>

                    {testPerplexity.isSuccess && testResult && (
                        <Alert className="border-green-500 bg-green-50 dark:bg-green-950/20">
                            <CheckCircle2 className="h-4 w-4 text-green-600" />
                            <AlertDescription className="ml-2">
                                <p className="font-semibold text-green-800 dark:text-green-200 mb-2">
                                    API connection successful!
                                </p>
                                <pre className="text-xs bg-white dark:bg-gray-900 p-2 rounded overflow-auto max-h-48">
                                    {testResult}
                                </pre>
                            </AlertDescription>
                        </Alert>
                    )}

                    {testPerplexity.isError && (
                        <Alert variant="destructive">
                            <AlertCircle className="h-4 w-4" />
                            <AlertDescription className="ml-2">
                                API connection failed. Please verify your PERPLEXITY_API_KEY in the backend .env file.
                            </AlertDescription>
                        </Alert>
                    )}
                </CardContent>
            </Card>

            {/* Instructions Card */}
            <Card>
                <CardHeader>
                    <CardTitle>Scheduled Job Information</CardTitle>
                </CardHeader>
                <CardContent className="space-y-2 text-sm">
                    <p>
                        <strong>Cron Schedule:</strong> <code className="bg-muted px-2 py-1 rounded">0 0 9,21 * * *</code>
                    </p>
                    <p>
                        <strong>Runs At:</strong> 9:00 AM and 9:00 PM (every 12 hours)
                    </p>
                    <p>
                        <strong>Cost:</strong> ~$0.30/month ($0.005 per API call × 2 calls/day × 30 days)
                    </p>
                    <p className="text-muted-foreground">
                        The news processing job automatically fetches trade news, deduplicates articles using MD5 hashing, and stores them in the database.
                    </p>
                </CardContent>
            </Card>
        </div>
    );
}
