"use client";

import { useState, useMemo } from "react";
import { useRole } from "../hooks/useRole";
import { useTheme } from "next-themes";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { Alert, AlertDescription } from "@/components/ui/alert";
import { Loader2, CheckCircle2, XCircle, User, FileText } from "lucide-react";
import {
    AlertDialog,
    AlertDialogAction,
    AlertDialogCancel,
    AlertDialogContent,
    AlertDialogDescription,
    AlertDialogFooter,
    AlertDialogHeader,
    AlertDialogTitle,
} from "@/components/ui/alert-dialog";
import { format } from "date-fns";

export function PendingApplicationsList() {
    const {
        pendingApplications,
        isPendingApplicationsLoading,
        pendingApplicationsError,
        approveApplication,
        rejectApplication,
        isApprovingApplication,
        isRejectingApplication,
    } = useRole();

    const { resolvedTheme } = useTheme();
    const isDark = useMemo(() => resolvedTheme === 'dark', [resolvedTheme]);

    const [selectedAppId, setSelectedAppId] = useState<string | null>(null);
    const [actionType, setActionType] = useState<"approve" | "reject" | null>(null);

    const handleApprove = (applicationId: string) => {
        setSelectedAppId(applicationId);
        setActionType("approve");
    };

    const handleReject = (applicationId: string) => {
        setSelectedAppId(applicationId);
        setActionType("reject");
    };

    const confirmAction = () => {
        if (!selectedAppId) return;

        const onSuccess = () => {
            setSelectedAppId(null);
            setActionType(null);
        };

        if (actionType === "approve") {
            approveApplication(selectedAppId, { onSuccess });
        } else if (actionType === "reject") {
            rejectApplication(selectedAppId, { onSuccess });
        }
    };

    const cancelAction = () => {
        setSelectedAppId(null);
        setActionType(null);
    };

    if (isPendingApplicationsLoading) {
        return (
            <div className="flex items-center justify-center py-8">
                <Loader2 className="h-8 w-8 animate-spin text-muted-foreground" />
            </div>
        );
    }

    if (pendingApplicationsError) {
        return (
            <Alert variant="destructive">
                <AlertDescription>
                    Failed to load pending applications: {pendingApplicationsError.message}
                </AlertDescription>
            </Alert>
        );
    }

    if (!pendingApplications) {
        return null;
    }

    const allApplications = [
        ...(pendingApplications.adminApplications || []),
        ...(pendingApplications.superadminApplications || []),
    ];

    if (allApplications.length === 0) {
        return (
            <Card className={`${isDark ? 'bg-gray-800 border-gray-700' : 'bg-white border-gray-200'}`}>
                <CardContent className="flex flex-col items-center justify-center py-12 text-center">
                    <CheckCircle2 className={`h-12 w-12 mb-4 ${isDark ? 'text-gray-400' : 'text-gray-500'}`} />
                    <p className={`text-lg font-medium ${isDark ? 'text-white' : 'text-gray-900'}`}>
                        No Pending Applications
                    </p>
                    <p className={`text-sm mt-2 ${isDark ? 'text-gray-400' : 'text-gray-500'}`}>
                        All role applications have been processed
                    </p>
                </CardContent>
            </Card>
        );
    }

    return (
        <>
            <div className="space-y-3">
                {allApplications.map((application) => (
                    <Card
                        key={application.id}
                        className={`${isDark ? 'bg-gray-800 border-gray-700' : 'bg-white border-gray-200'}`}
                    >
                        <CardContent className="py-4 px-4">
                            <div className="flex items-start justify-between gap-4 mb-3">
                                <div className="flex items-center gap-3 flex-1 min-w-0">
                                    <div className="w-10 h-10 rounded-full bg-cyan-500/10 flex items-center justify-center flex-shrink-0">
                                        <User className="h-5 w-5 text-cyan-500" />
                                    </div>
                                    <div className="flex-1 min-w-0">
                                        <h3 className={`text-base font-semibold truncate ${isDark ? 'text-white' : 'text-gray-900'}`}>
                                            {application.applicantName}
                                        </h3>
                                        <p className={`text-xs truncate ${isDark ? 'text-gray-400' : 'text-gray-500'}`}>
                                            {format(new Date(application.submittedAt), 'MMM dd, yyyy · hh:mm a')}
                                        </p>
                                    </div>
                                </div>
                                <Badge
                                    variant="outline"
                                    className="text-xs px-2 py-0.5 h-5 bg-cyan-100 text-cyan-700 border-cyan-300 dark:bg-cyan-900/30 dark:text-cyan-300 dark:border-cyan-700 flex-shrink-0"
                                >
                                    {application.requestedRole}
                                </Badge>
                            </div>

                            <div className={`mb-3 p-3 rounded-md ${isDark ? 'bg-gray-900/50' : 'bg-gray-50'}`}>
                                <div className="flex items-center gap-2 mb-1.5">
                                    <FileText className={`h-3.5 w-3.5 ${isDark ? 'text-gray-400' : 'text-gray-500'}`} />
                                    <span className={`text-xs font-medium ${isDark ? 'text-gray-300' : 'text-gray-700'}`}>
                                        Reason:
                                    </span>
                                </div>
                                <p className={`text-sm ${isDark ? 'text-gray-400' : 'text-gray-600'} line-clamp-2`}>
                                    {application.reason}
                                </p>
                            </div>

                            <div className="flex gap-2">
                                <Button
                                    onClick={() => handleApprove(application.id)}
                                    disabled={isApprovingApplication || isRejectingApplication}
                                    className="flex-1 h-8 text-xs bg-green-600 hover:bg-green-700 text-white"
                                    size="sm"
                                >
                                    {isApprovingApplication && selectedAppId === application.id ? (
                                        <>
                                            <Loader2 className="mr-1.5 h-3.5 w-3.5 animate-spin" />
                                            Approving...
                                        </>
                                    ) : (
                                        <>
                                            <CheckCircle2 className="mr-1.5 h-3.5 w-3.5" />
                                            Approve
                                        </>
                                    )}
                                </Button>
                                <Button
                                    onClick={() => handleReject(application.id)}
                                    disabled={isApprovingApplication || isRejectingApplication}
                                    className="flex-1 h-8 text-xs"
                                    variant="destructive"
                                    size="sm"
                                >
                                    {isRejectingApplication && selectedAppId === application.id ? (
                                        <>
                                            <Loader2 className="mr-1.5 h-3.5 w-3.5 animate-spin" />
                                            Rejecting...
                                        </>
                                    ) : (
                                        <>
                                            <XCircle className="mr-1.5 h-3.5 w-3.5" />
                                            Reject
                                        </>
                                    )}
                                </Button>
                            </div>
                        </CardContent>
                    </Card>
                ))}
            </div>

            <AlertDialog open={!!actionType} onOpenChange={(open) => !open && cancelAction()}>
                <AlertDialogContent>
                    <AlertDialogHeader>
                        <AlertDialogTitle>
                            {actionType === "approve" ? "Approve Application?" : "Reject Application?"}
                        </AlertDialogTitle>
                        <AlertDialogDescription>
                            {actionType === "approve"
                                ? "This will grant the user the requested role. They will immediately gain access to the associated permissions."
                                : "This will reject the application. The user can submit a new application in the future."}
                        </AlertDialogDescription>
                    </AlertDialogHeader>
                    <AlertDialogFooter>
                        <AlertDialogCancel onClick={cancelAction}>Cancel</AlertDialogCancel>
                        <AlertDialogAction
                            onClick={confirmAction}
                            className={actionType === "reject" ? "bg-destructive text-destructive-foreground hover:bg-destructive/90" : "bg-green-600 hover:bg-green-700"}
                        >
                            {actionType === "approve" ? "Approve" : "Reject"}
                        </AlertDialogAction>
                    </AlertDialogFooter>
                </AlertDialogContent>
            </AlertDialog>
        </>
    );
}
