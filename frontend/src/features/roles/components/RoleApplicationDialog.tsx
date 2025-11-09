"use client";

import { useState } from "react";
import {
    Dialog,
    DialogContent,
    DialogDescription,
    DialogFooter,
    DialogHeader,
    DialogTitle,
} from "@/components/ui/dialog";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Textarea } from "@/components/ui/textarea";
import { Label } from "@/components/ui/label";
import { Alert } from "@/components/ui/alert";
import { useRole } from "../hooks/useRole";

interface RoleApplicationDialogProps {
    open: boolean;
    onOpenChange: (open: boolean) => void;
    targetRole: "ADMIN" | "SUPERADMIN";
}

export function RoleApplicationDialog({
    open,
    onOpenChange,
    targetRole,
}: RoleApplicationDialogProps) {
    const [name, setName] = useState("");
    const [reason, setReason] = useState("");
    const {
        applyForAdmin,
        applyForSuperAdmin,
        isApplyingForAdmin,
        isApplyingForSuperAdmin,
        applyAdminError,
        applySuperAdminError,
    } = useRole();

    const isSubmitting = targetRole === "ADMIN" ? isApplyingForAdmin : isApplyingForSuperAdmin;
    const error = targetRole === "ADMIN" ? applyAdminError : applySuperAdminError;

    const handleSubmit = () => {
        if (!name.trim() || !reason.trim()) {
            return;
        }

        const onSuccess = () => {
            setName("");
            setReason("");
            onOpenChange(false);
        };

        if (targetRole === "ADMIN") {
            applyForAdmin({ name, reason }, { onSuccess });
        } else {
            applyForSuperAdmin({ name, reason }, { onSuccess });
        }
    };

    return (
        <Dialog open={open} onOpenChange={onOpenChange}>
            <DialogContent className="sm:max-w-[525px]">
                <DialogHeader>
                    <DialogTitle>Apply for {targetRole} Role</DialogTitle>
                    <DialogDescription>
                        {targetRole === "ADMIN"
                            ? "Admins can manage tariff data and perform CRUD operations on HTS codes and tariff measures."
                            : "SuperAdmins can approve applications, manage users, and perform system maintenance tasks."}
                    </DialogDescription>
                </DialogHeader>

                <div className="grid gap-4 py-4">
                    <div className="grid gap-2">
                        <Label htmlFor="name">
                            Your Name / Title <span className="text-destructive">*</span>
                        </Label>
                        <Input
                            id="name"
                            placeholder="e.g., Trade Compliance Officer, John Smith"
                            value={name}
                            onChange={(e) => setName(e.target.value)}
                            disabled={isSubmitting}
                            maxLength={100}
                        />
                        <p className="text-xs text-muted-foreground">
                            Maximum 100 characters
                        </p>
                    </div>

                    <div className="grid gap-2">
                        <Label htmlFor="reason">
                            Reason for Application <span className="text-destructive">*</span>
                        </Label>
                        <Textarea
                            id="reason"
                            placeholder={`Explain why you should be granted ${targetRole} access...`}
                            value={reason}
                            onChange={(e) => setReason(e.target.value)}
                            rows={6}
                            className="resize-none"
                            disabled={isSubmitting}
                            maxLength={2000}
                        />
                        <p className="text-xs text-muted-foreground">
                            {reason.length}/2000 characters (minimum 50 required)
                        </p>
                    </div>

                    {error && (
                        <Alert variant="destructive">
                            <p className="text-sm">{error.message}</p>
                        </Alert>
                    )}
                </div>

                <DialogFooter>
                    <Button
                        type="button"
                        variant="outline"
                        onClick={() => onOpenChange(false)}
                        disabled={isSubmitting}
                    >
                        Cancel
                    </Button>
                    <Button
                        type="button"
                        onClick={handleSubmit}
                        disabled={isSubmitting || name.trim().length === 0 || reason.trim().length < 50}
                    >
                        {isSubmitting ? "Submitting..." : "Submit Application"}
                    </Button>
                </DialogFooter>
            </DialogContent>
        </Dialog>
    );
}
