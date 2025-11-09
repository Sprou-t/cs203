'use client'

import { useState, useMemo } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { useAuth } from '@clerk/nextjs'
import { useTheme } from 'next-themes'
import {
    Card,
    CardContent,
    CardDescription,
    CardHeader,
    CardTitle,
} from '@/components/ui/card'
import { Button } from '@/components/ui/button'
import { Badge } from '@/components/ui/badge'
import { Alert, AlertDescription } from '@/components/ui/alert'
import { Skeleton } from '@/components/ui/skeleton'
import {
    AlertDialog,
    AlertDialogAction,
    AlertDialogCancel,
    AlertDialogContent,
    AlertDialogDescription,
    AlertDialogFooter,
    AlertDialogHeader,
    AlertDialogTitle,
} from '@/components/ui/alert-dialog'
import { Textarea } from '@/components/ui/textarea'
import { Label } from '@/components/ui/label'
import { CheckCircle2, XCircle, Clock, User, AlertCircle } from 'lucide-react'
import { format } from 'date-fns'

interface Application {
    clerkUserId: string
    email: string
    name: string
    currentRole: string
    requestedRole: string
    reason: string
    status: string
    submittedAt: string
}

interface ApplicationsData {
    applications: {
        adminApplications: Application[]
        superadminApplications: Application[]
    }
    total: number
}

export function PendingApplicationsList() {
    const { getToken } = useAuth()
    const queryClient = useQueryClient()
    const { resolvedTheme } = useTheme()
    const isDark = useMemo(() => resolvedTheme === 'dark', [resolvedTheme])
    const [selectedApp, setSelectedApp] = useState<Application | null>(null)
    const [actionType, setActionType] = useState<'approve' | 'reject' | null>(null)
    const [rejectReason, setRejectReason] = useState('')

    const { data, isLoading, error } = useQuery<ApplicationsData>({
        queryKey: ['pending-applications'],
        queryFn: async () => {
            const token = await getToken()
            const response = await fetch('http://localhost:8080/api/roles/applications/pending', {
                headers: {
                    'Authorization': `Bearer ${token}`,
                    'Content-Type': 'application/json',
                },
            })

            if (!response.ok) {
                throw new Error('Failed to fetch applications')
            }

            return response.json()
        },
        refetchInterval: 30000, // Refetch every 30 seconds
    })

    const approveMutation = useMutation({
        mutationFn: async (clerkUserId: string) => {
            const token = await getToken()
            const response = await fetch(
                `http://localhost:8080/api/roles/applications/${clerkUserId}/approve`,
                {
                    method: 'POST',
                    headers: {
                        'Authorization': `Bearer ${token}`,
                        'Content-Type': 'application/json',
                    },
                }
            )

            if (!response.ok) {
                const errorData = await response.json()
                throw new Error(errorData.error || 'Failed to approve application')
            }

            return response.json()
        },
        onSuccess: () => {
            queryClient.invalidateQueries({ queryKey: ['pending-applications'] })
            setSelectedApp(null)
            setActionType(null)
        },
    })

    const rejectMutation = useMutation({
        mutationFn: async ({ clerkUserId, reason }: { clerkUserId: string; reason: string }) => {
            const token = await getToken()
            const response = await fetch(
                `http://localhost:8080/api/roles/applications/${clerkUserId}/reject`,
                {
                    method: 'POST',
                    headers: {
                        'Authorization': `Bearer ${token}`,
                        'Content-Type': 'application/json',
                    },
                    body: JSON.stringify({ reason }),
                }
            )

            if (!response.ok) {
                const errorData = await response.json()
                throw new Error(errorData.error || 'Failed to reject application')
            }

            return response.json()
        },
        onSuccess: () => {
            queryClient.invalidateQueries({ queryKey: ['pending-applications'] })
            setSelectedApp(null)
            setActionType(null)
            setRejectReason('')
        },
    })

    const handleApprove = (app: Application) => {
        setSelectedApp(app)
        setActionType('approve')
    }

    const handleReject = (app: Application) => {
        setSelectedApp(app)
        setActionType('reject')
    }

    const confirmApprove = () => {
        if (selectedApp) {
            approveMutation.mutate(selectedApp.clerkUserId)
        }
    }

    const confirmReject = () => {
        if (selectedApp && rejectReason.length >= 10) {
            rejectMutation.mutate({
                clerkUserId: selectedApp.clerkUserId,
                reason: rejectReason,
            })
        }
    }

    if (isLoading) {
        return (
            <div className="space-y-4">
                <Skeleton className="h-32 w-full" />
                <Skeleton className="h-32 w-full" />
            </div>
        )
    }

    if (error) {
        return (
            <Alert variant="destructive">
                <AlertCircle className="h-4 w-4" />
                <AlertDescription>Failed to load applications</AlertDescription>
            </Alert>
        )
    }

    const { adminApplications, superadminApplications } = data?.applications || {
        adminApplications: [],
        superadminApplications: [],
    }

    const renderApplication = (app: Application) => (
        <Card
            key={app.clerkUserId}
            className={`mb-4 ${isDark ? 'bg-gray-800 border-gray-600' : 'bg-white border-gray-200'}`}
        >
            <CardHeader className={isDark ? 'border-gray-600' : 'border-gray-200'}>
                <div className="flex items-start justify-between">
                    <div className="space-y-2 flex-1">
                        <div className="flex items-center gap-3">
                            <div className="w-10 h-10 rounded-full bg-cyan-500/10 flex items-center justify-center">
                                <User className="h-5 w-5 text-cyan-500" />
                            </div>
                            <div>
                                <CardTitle className={`text-lg ${isDark ? 'text-white' : 'text-gray-900'}`}>
                                    {app.name || 'Unknown User'}
                                </CardTitle>
                                <CardDescription className={`text-sm ${isDark ? 'text-gray-400' : 'text-gray-500'}`}>
                                    {app.email || 'No email provided'}
                                </CardDescription>
                            </div>
                        </div>
                    </div>
                    <Badge variant="outline" className="bg-cyan-100 text-cyan-700 border-cyan-300 dark:bg-cyan-900 dark:text-cyan-300">
                        <Clock className="h-3 w-3 mr-1" />
                        Pending
                    </Badge>
                </div>
            </CardHeader>
            <CardContent className="space-y-4">
                <div className="grid grid-cols-2 gap-4 text-sm">
                    <div>
                        <span className={`font-medium ${isDark ? 'text-white' : 'text-gray-900'}`}>Current Role:</span>
                        <Badge variant="outline" className="ml-2">
                            {app.currentRole}
                        </Badge>
                    </div>
                    <div>
                        <span className={`font-medium ${isDark ? 'text-white' : 'text-gray-900'}`}>Requested Role:</span>
                        <Badge variant="outline" className="ml-2 bg-cyan-100 text-cyan-700 dark:bg-cyan-900 dark:text-cyan-300">
                            {app.requestedRole}
                        </Badge>
                    </div>
                </div>

                <div>
                    <span className={`font-medium text-sm ${isDark ? 'text-white' : 'text-gray-900'}`}>Reason:</span>
                    <p className={`mt-1 text-sm whitespace-pre-wrap ${isDark ? 'text-gray-400' : 'text-gray-600'}`}>
                        {app.reason}
                    </p>
                </div>

                <div className={`text-sm ${isDark ? 'text-gray-400' : 'text-gray-500'}`}>
                    Submitted: {format(new Date(app.submittedAt), 'PPp')}
                </div>

                <div className="flex gap-2">
                    <Button
                        onClick={() => handleApprove(app)}
                        variant="default"
                        size="sm"
                        className="bg-green-600 hover:bg-green-700"
                        disabled={approveMutation.isPending || rejectMutation.isPending}
                    >
                        <CheckCircle2 className="h-4 w-4 mr-1" />
                        Approve
                    </Button>
                    <Button
                        onClick={() => handleReject(app)}
                        variant="destructive"
                        size="sm"
                        disabled={approveMutation.isPending || rejectMutation.isPending}
                    >
                        <XCircle className="h-4 w-4 mr-1" />
                        Reject
                    </Button>
                </div>
            </CardContent>
        </Card>
    )

    return (
        <>
            <div className="space-y-6">
                {/* Admin Applications */}
                <div>
                    <h3 className={`text-lg font-semibold mb-4 ${isDark ? 'text-white' : 'text-gray-900'}`}>
                        Admin Applications ({adminApplications.length})
                    </h3>
                    {adminApplications.length === 0 ? (
                        <Card className={`${isDark ? 'bg-gray-800 border-gray-600' : 'bg-white border-gray-200'}`}>
                            <CardContent className={`py-8 text-center ${isDark ? 'text-gray-400' : 'text-gray-500'}`}>
                                No pending admin applications
                            </CardContent>
                        </Card>
                    ) : (
                        adminApplications.map(renderApplication)
                    )}
                </div>

                {/* SuperAdmin Applications */}
                <div>
                    <h3 className={`text-lg font-semibold mb-4 ${isDark ? 'text-white' : 'text-gray-900'}`}>
                        SuperAdmin Applications ({superadminApplications.length})
                    </h3>
                    {superadminApplications.length === 0 ? (
                        <Card className={`${isDark ? 'bg-gray-800 border-gray-600' : 'bg-white border-gray-200'}`}>
                            <CardContent className={`py-8 text-center ${isDark ? 'text-gray-400' : 'text-gray-500'}`}>
                                No pending superadmin applications
                            </CardContent>
                        </Card>
                    ) : (
                        superadminApplications.map(renderApplication)
                    )}
                </div>
            </div>

            {/* Approve Confirmation Dialog */}
            <AlertDialog open={actionType === 'approve'} onOpenChange={() => setActionType(null)}>
                <AlertDialogContent>
                    <AlertDialogHeader>
                        <AlertDialogTitle>Approve Application</AlertDialogTitle>
                        <AlertDialogDescription>
                            Are you sure you want to approve {selectedApp?.name}'s application for {selectedApp?.requestedRole}?
                            This action cannot be undone.
                        </AlertDialogDescription>
                    </AlertDialogHeader>
                    <AlertDialogFooter>
                        <AlertDialogCancel>Cancel</AlertDialogCancel>
                        <AlertDialogAction
                            onClick={confirmApprove}
                            className="bg-green-600 hover:bg-green-700"
                        >
                            Approve
                        </AlertDialogAction>
                    </AlertDialogFooter>
                </AlertDialogContent>
            </AlertDialog>

            {/* Reject Confirmation Dialog */}
            <AlertDialog open={actionType === 'reject'} onOpenChange={() => {
                setActionType(null)
                setRejectReason('')
            }}>
                <AlertDialogContent>
                    <AlertDialogHeader>
                        <AlertDialogTitle>Reject Application</AlertDialogTitle>
                        <AlertDialogDescription>
                            Please provide a reason for rejecting {selectedApp?.name}'s application.
                        </AlertDialogDescription>
                    </AlertDialogHeader>
                    <div className="py-4 space-y-2">
                        <Label htmlFor="reject-reason">Rejection Reason</Label>
                        <Textarea
                            id="reject-reason"
                            placeholder="Provide a clear reason for rejection..."
                            value={rejectReason}
                            onChange={(e) => setRejectReason(e.target.value)}
                            rows={4}
                        />
                        <p className="text-sm text-gray-500 dark:text-gray-400">
                            {rejectReason.length} / 10 characters minimum
                        </p>
                    </div>
                    <AlertDialogFooter>
                        <AlertDialogCancel onClick={() => setRejectReason('')}>
                            Cancel
                        </AlertDialogCancel>
                        <AlertDialogAction
                            onClick={confirmReject}
                            disabled={rejectReason.length < 10}
                            className="bg-red-600 hover:bg-red-700"
                        >
                            Reject
                        </AlertDialogAction>
                    </AlertDialogFooter>
                </AlertDialogContent>
            </AlertDialog>
        </>
    )
}
