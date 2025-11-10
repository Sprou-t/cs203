"use client";

import { useState } from "react";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert";
import { Loader2, CheckCircle2, XCircle, Radio, Mail, Zap } from "lucide-react";

interface HealthCheckResponse {
    service: string;
    status: string;
    message: string;
    details: {
        responseTimeMs?: number;
        articleCount?: number;
        recipient?: string;
        error?: string;
    };
}

export default function HealthCheckPage() {
    const [perplexityResult, setPerplexityResult] = useState<HealthCheckResponse | null>(null);
    const [resendResult, setResendResult] = useState<HealthCheckResponse | null>(null);
    const [perplexityLoading, setPerplexityLoading] = useState(false);
    const [resendLoading, setResendLoading] = useState(false);
    const [testingAll, setTestingAll] = useState(false);

    const API_BASE_URL = process.env.NEXT_PUBLIC_API_BASE_URL || "http://localhost:8080";

    const testPerplexity = async () => {
        setPerplexityLoading(true);
        setPerplexityResult(null);

        try {
            const response = await fetch(`${API_BASE_URL}/api/health/perplexity`);
            const data = await response.json();
            setPerplexityResult(data);
        } catch (error) {
            setPerplexityResult({
                service: "perplexity",
                status: "error",
                message: "Failed to connect to backend",
                details: {
                    error: error instanceof Error ? error.message : "Unknown error",
                },
            });
        } finally {
            setPerplexityLoading(false);
        }
    };

    const testResend = async () => {
        setResendLoading(true);
        setResendResult(null);

        try {
            const response = await fetch(`${API_BASE_URL}/api/health/resend`);
            const data = await response.json();
            setResendResult(data);
        } catch (error) {
            setResendResult({
                service: "resend",
                status: "error",
                message: "Failed to connect to backend",
                details: {
                    error: error instanceof Error ? error.message : "Unknown error",
                },
            });
        } finally {
            setResendLoading(false);
        }
    };

    const testAll = async () => {
        setTestingAll(true);
        setPerplexityResult(null);
        setResendResult(null);

        // Test both in parallel for faster results
        await Promise.all([
            testPerplexity(),
            testResend()
        ]);

        setTestingAll(false);
    };

    const renderResult = (result: HealthCheckResponse | null) => {
        if (!result) return null;

        const isSuccess = result.status === "success";

        return (
            <Alert variant={isSuccess ? "default" : "destructive"} className="mt-4">
                <div className="flex items-start gap-3">
                    {isSuccess ? (
                        <CheckCircle2 className="h-5 w-5 text-green-600 dark:text-green-400 mt-0.5 flex-shrink-0" />
                    ) : (
                        <XCircle className="h-5 w-5 text-red-600 dark:text-red-400 mt-0.5 flex-shrink-0" />
                    )}
                    <div className="flex-1 min-w-0">
                        <AlertTitle className="font-semibold text-base">
                            {isSuccess ? "✅ Success" : "❌ Error"}
                        </AlertTitle>
                        <AlertDescription className="mt-2 space-y-2">
                            <p className="text-sm break-words">{result.message}</p>
                            {result.details && (
                                <div className="text-xs space-y-1 mt-2 border-t pt-2 dark:border-gray-700">
                                    {result.details.responseTimeMs !== undefined && (
                                        <p className="flex items-center justify-between">
                                            <span className="font-medium">Response Time:</span>
                                            <span className="font-mono">{result.details.responseTimeMs}ms</span>
                                        </p>
                                    )}
                                    {result.details.articleCount !== undefined && (
                                        <p className="flex items-center justify-between">
                                            <span className="font-medium">Articles Found:</span>
                                            <span className="font-mono text-blue-600 dark:text-blue-400">{result.details.articleCount}</span>
                                        </p>
                                    )}
                                    {result.details.recipient && (
                                        <p className="flex items-center justify-between">
                                            <span className="font-medium">Sent To:</span>
                                            <span className="font-mono text-sm break-all">{result.details.recipient}</span>
                                        </p>
                                    )}
                                    {result.details.error && (
                                        <p className="text-red-600 dark:text-red-400 mt-2 break-words">
                                            <span className="font-medium block mb-1">Error Details:</span>
                                            <span className="font-mono text-xs bg-red-50 dark:bg-red-950 p-2 rounded block">
                                                {result.details.error}
                                            </span>
                                        </p>
                                    )}
                                </div>
                            )}
                        </AlertDescription>
                    </div>
                </div>
            </Alert>
        );
    };

    return (
        <div className="container mx-auto py-8 px-4 max-w-4xl">
            <div className="mb-8">
                <h1 className="text-3xl font-bold mb-2">🧪 Production Health Check</h1>
                <p className="text-muted-foreground">
                    Test your Perplexity Sonar API and Resend email service in production
                </p>
            </div>

            {/* Test All Button - Prominent at the top */}
            <Card className="mb-6 border-2 border-primary/20">
                <CardContent className="pt-6">
                    <div className="flex flex-col sm:flex-row items-center gap-4">
                        <Button
                            onClick={testAll}
                            disabled={testingAll || perplexityLoading || resendLoading}
                            size="lg"
                            className="w-full sm:w-auto text-lg py-6 px-8"
                            variant="default"
                        >
                            {testingAll ? (
                                <>
                                    <Loader2 className="mr-2 h-5 w-5 animate-spin" />
                                    Testing Both APIs...
                                </>
                            ) : (
                                <>
                                    <Zap className="mr-2 h-5 w-5" />
                                    🚀 Test All APIs
                                </>
                            )}
                        </Button>
                        <div className="text-sm text-muted-foreground text-center sm:text-left">
                            <p className="font-medium">Quick test both services at once</p>
                            <p className="text-xs">Tests Perplexity + Resend in parallel</p>
                        </div>
                    </div>
                </CardContent>
            </Card>

            <div className="grid md:grid-cols-2 gap-6">
                {/* Perplexity Test Card */}
                <Card>
                    <CardHeader>
                        <CardTitle className="flex items-center gap-2">
                            <Radio className="h-5 w-5" />
                            Perplexity Sonar API
                        </CardTitle>
                        <CardDescription>
                            Fetch recent trade news articles from Perplexity API
                        </CardDescription>
                    </CardHeader>
                    <CardContent className="space-y-4">
                        <Button
                            onClick={testPerplexity}
                            disabled={perplexityLoading}
                            className="w-full"
                            variant="default"
                        >
                            {perplexityLoading && <Loader2 className="mr-2 h-4 w-4 animate-spin" />}
                            {perplexityLoading ? "Testing..." : "Test Perplexity API"}
                        </Button>

                        {renderResult(perplexityResult)}
                    </CardContent>
                </Card>

                {/* Resend Test Card */}
                <Card>
                    <CardHeader>
                        <CardTitle className="flex items-center gap-2">
                            <Mail className="h-5 w-5" />
                            Resend Email API
                        </CardTitle>
                        <CardDescription>
                            Send a test email to lauweibin77@gmail.com
                        </CardDescription>
                    </CardHeader>
                    <CardContent className="space-y-4">
                        <Button
                            onClick={testResend}
                            disabled={resendLoading}
                            className="w-full"
                            variant="default"
                        >
                            {resendLoading && <Loader2 className="mr-2 h-4 w-4 animate-spin" />}
                            {resendLoading ? "Sending..." : "Send Test Email"}
                        </Button>

                        {renderResult(resendResult)}
                    </CardContent>
                </Card>
            </div>

            {/* Info Card */}
            <Card className="mt-6">
                <CardHeader>
                    <CardTitle className="text-lg">ℹ️ About This Page</CardTitle>
                </CardHeader>
                <CardContent className="text-sm text-muted-foreground space-y-2">
                    <p>
                        This page helps you verify that your production APIs are working correctly:
                    </p>
                    <ul className="list-disc list-inside space-y-1 ml-2">
                        <li>
                            <strong>Perplexity Test:</strong> Fetches trade news from the last 24 hours
                        </li>
                        <li>
                            <strong>Resend Test:</strong> Sends an email to your hardcoded test address
                        </li>
                    </ul>
                    <p className="mt-4 text-xs">
                        <strong>Note:</strong> These endpoints are publicly accessible for easy production testing.
                    </p>
                </CardContent>
            </Card>
        </div>
    );
}
