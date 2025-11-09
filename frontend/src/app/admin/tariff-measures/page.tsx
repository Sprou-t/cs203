'use client'

import { useState, useEffect } from 'react';
import Link from 'next/link';
import { useTheme } from 'next-themes';
import { useRouter } from 'next/navigation';
import { TariffMeasure } from '@/lib/api-client';
import { TariffMeasuresTable } from '@/components/admin/tariff-measures-table';
import { TariffMeasureForm } from '@/components/admin/tariff-measure-form';
import { ArrowLeft, AlertCircle } from 'lucide-react';
import { useRole } from '@/features/roles/hooks/useRole';
import { Alert, AlertDescription } from '@/components/ui/alert';
import { Skeleton } from '@/components/ui/skeleton';

export default function TariffMeasuresPage() {
    const [selectedMeasure, setSelectedMeasure] = useState<TariffMeasure | undefined>(undefined);
    const [isFormOpen, setIsFormOpen] = useState(false);
    const [refreshKey, setRefreshKey] = useState(0);
    const router = useRouter();
    const { isAdmin, isLoading } = useRole();

    const { resolvedTheme } = useTheme();
    const isDark = resolvedTheme === 'dark';

    // Redirect non-admin users to dashboard
    useEffect(() => {
        if (!isLoading && !isAdmin) {
            router.push('/dashboard');
        }
    }, [isAdmin, isLoading, router]);

    // Show loading state while checking permissions
    if (isLoading) {
        return (
            <div className={`min-h-screen transition-colors ${isDark ? 'bg-gray-900 text-white' : 'bg-gray-50 text-gray-900'}`}>
                <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-6">
                    <Skeleton className="h-16 w-full" />
                    <Skeleton className="h-96 w-full" />
                </div>
            </div>
        );
    }

    // Show access denied if not admin
    if (!isAdmin) {
        return (
            <div className={`min-h-screen transition-colors ${isDark ? 'bg-gray-900 text-white' : 'bg-gray-50 text-gray-900'}`}>
                <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
                    <Alert variant="destructive">
                        <AlertCircle className="h-4 w-4" />
                        <AlertDescription>
                            You don't have permission to access this page. Redirecting...
                        </AlertDescription>
                    </Alert>
                </div>
            </div>
        );
    }

    const handleEdit = (measure: TariffMeasure) => {
        setSelectedMeasure(measure);
        setIsFormOpen(true);
    };

    const handleAdd = () => {
        setSelectedMeasure(undefined);
        setIsFormOpen(true);
    };

    const handleFormClose = () => {
        setIsFormOpen(false);
        setSelectedMeasure(undefined);
    };

    const handleFormSave = () => {
        // Trigger table refresh by updating key
        setRefreshKey(prev => prev + 1);
    };

    return (
        <div className={`min-h-screen transition-colors ${isDark ? 'bg-gray-900 text-white' : 'bg-gray-50 text-gray-900'}`}>
            {/* Header */}
            <div className={`border-b transition-colors ${isDark ? 'border-gray-700 bg-gray-800' : 'border-gray-200 bg-white'}`}>
                <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
                    <div className="flex items-center justify-between h-16">
                        <div className="flex items-center space-x-4">
                            <Link
                                href="/admin"
                                className={`p-2 rounded-lg transition-colors hover:bg-opacity-80 ${isDark ? 'text-gray-300 hover:bg-gray-700' : 'text-gray-600 hover:bg-gray-100'}`}
                            >
                                <ArrowLeft className="w-5 h-5" />
                            </Link>
                            <div>
                                <h1 className="text-2xl font-bold">Tariff Measures</h1>
                                <p className={`text-sm ${isDark ? 'text-gray-400' : 'text-gray-600'}`}>
                                    Manage trade tariff measures and classifications
                                </p>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            {/* Main Content */}
            <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
                <TariffMeasuresTable
                    key={refreshKey}
                    onEdit={handleEdit}
                    onAdd={handleAdd}
                />

                <TariffMeasureForm
                    measure={selectedMeasure}
                    isOpen={isFormOpen}
                    onClose={handleFormClose}
                    onSave={handleFormSave}
                />
            </div>
        </div>
    );
}