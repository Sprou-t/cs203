"use client";

import { useState } from "react";
import { useRole } from "../hooks/useRole";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { Alert, AlertDescription } from "@/components/ui/alert";
import { Loader2, CheckCircle2, XCircle, Calendar, User, FileText } from "lucide-react";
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
            <Card>
                <CardContent className="flex items-center justify-center py-12">
                    <Loader2 className="h-8 w-8 animate-spin text-muted-foreground" />
                </CardContent>
            </Card>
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
            <Card>
                <CardContent className="flex flex-col items-center justify-center py-12 text-center">
                    <CheckCircle2 className="h-12 w-12 text-muted-foreground mb-4" />
                    <p className="text-lg font-medium">No Pending Applications</p>
                    <p className="text-sm text-muted-foreground mt-2">
                        All role applications have been processed
                    </p>
                </CardContent>
            </Card>
        );
    }

    return (
        <>
            <div className="grid gap-4">
                {allApplications.map((application) => (
                    <Card key={application.id}>
                        <CardHeader>
                            <div className="flex items-start justify-between">
                                <div className="space-y-1">
                                    <CardTitle className="text-xl flex items-center gap-2">
                                        <User className="h-5 w-5" />
                                        {application.applicantName}
                                    </CardTitle>
                                    <CardDescription className="flex items-center gap-2">
                                        <Calendar className="h-4 w-4" />
                                        Applied on {new Date(application.submittedAt).toLocaleDateString("en-US", {
                                            year: "numeric",
                                            month: "long",
                                            day: "numeric",
                                            hour: "2-digit",
                                            minute: "2-digit",
                                        })}
                                    </CardDescription>
                                </div>
                                <Badge variant="outline" className="text-base px-3 py-1">
                                    Requesting: <span className="font-bold ml-1">{application.requestedRole}</span>
                                </Badge>
                            </div>
                        </CardHeader>
                        <CardContent className="space-y-4">
                            <div>
                                <div className="flex items-center gap-2 mb-2">
                                    <FileText className="h-4 w-4 text-muted-foreground" />
                                    <span className="text-sm font-medium">Reason for Application:</span>
                                </div>
                                <div className="bg-muted/50 p-4 rounded-md">
                                    <p className="text-sm whitespace-pre-wrap">{application.reason}</p>
                                </div>
                            </div>

                            <div className="flex gap-3 pt-2">
                                <Button
                                    onClick={() => handleApprove(application.id)}
                                    disabled={isApprovingApplication || isRejectingApplication}
                                    className="flex-1"
                                    variant="default"
                                >
                                    {isApprovingApplication && selectedAppId === application.id ? (
                                        <>
                                            <Loader2 className="mr-2 h-4 w-4 animate-spin" />
                                            Approving...
                                        </>
                                    ) : (
                                        <>
                                            <CheckCircle2 className="mr-2 h-4 w-4" />
                                            Approve
                                        </>
                                    )}
                                </Button>
                                <Button
                                    onClick={() => handleReject(application.id)}
                                    disabled={isApprovingApplication || isRejectingApplication}
                                    className="flex-1"
                                    variant="destructive"
                                >
                                    {isRejectingApplication && selectedAppId === application.id ? (
                                        <>
                                            <Loader2 className="mr-2 h-4 w-4 animate-spin" />
                                            Rejecting...
                                        </>
                                    ) : (
                                        <>
                                            <XCircle className="mr-2 h-4 w-4" />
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
                            className={actionType === "reject" ? "bg-destructive text-destructive-foreground hover:bg-destructive/90" : ""}
                        >
                            {actionType === "approve" ? "Approve" : "Reject"}
                        </AlertDialogAction>
                    </AlertDialogFooter>
                </AlertDialogContent>
            </AlertDialog>
        </>
    );
}
