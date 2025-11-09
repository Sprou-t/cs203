'use client'

import { useState } from 'react'
import { useMutation } from '@tanstack/react-query'
import { useAuth, useUser } from '@clerk/nextjs'
import { useRole } from '../hooks/useRole'
import {
    Dialog,
    DialogContent,
    DialogDescription,
    DialogFooter,
    DialogHeader,
    DialogTitle,
} from '@/components/ui/dialog'
import { Button } from '@/components/ui/button'
import { Textarea } from '@/components/ui/textarea'
import { Label } from '@/components/ui/label'
import { Alert, AlertDescription } from '@/components/ui/alert'
import { Loader2, AlertCircle, CheckCircle2 } from 'lucide-react'

interface RoleApplicationDialogProps {
    open: boolean
    onOpenChange: (open: boolean) => void
    targetRole: 'ADMIN' | 'SUPERADMIN' | null
}

export function RoleApplicationDialog({
    open,
    onOpenChange,
    targetRole,
}: RoleApplicationDialogProps) {
    const { getToken } = useAuth()
    const { user } = useUser()
    const { refetch } = useRole()
    const [name, setName] = useState('')
    const [reason, setReason] = useState('')
    const [error, setError] = useState<string | null>(null)
    const [success, setSuccess] = useState(false)

    const applyMutation = useMutation({
        mutationFn: async () => {
            if (!targetRole) throw new Error('No role selected')
            if (!name.trim()) throw new Error('Name is required')
            if (reason.length < 50) throw new Error('Reason must be at least 50 characters')

            const token = await getToken()
            const endpoint = targetRole === 'ADMIN'
                ? 'http://localhost:8080/api/roles/apply/admin'
                : 'http://localhost:8080/api/roles/apply/superadmin'

            const payload = {
                name: name.trim(),
                reason: reason.trim(),
            }

            const response = await fetch(endpoint, {
                method: 'POST',
                headers: {
                    'Authorization': `Bearer ${token}`,
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify(payload),
            })

            if (!response.ok) {
                const errorData = await response.json()
                throw new Error(errorData.error || 'Failed to submit application')
            }

            return response.json()
        },
        onSuccess: () => {
            setSuccess(true)
            setError(null)
            setName('')
            setReason('')
            refetch() // Refresh role data
            setTimeout(() => {
                onOpenChange(false)
                setSuccess(false)
            }, 2000)
        },
        onError: (error: Error) => {
            setError(error.message)
            setSuccess(false)
        },
    })

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault()
        setError(null)
        applyMutation.mutate()
    }

    const handleClose = () => {
        if (!applyMutation.isPending) {
            onOpenChange(false)
            setName('')
            setReason('')
            setError(null)
            setSuccess(false)
        }
    }

    return (
        <Dialog open={open} onOpenChange={handleClose}>
            <DialogContent className="sm:max-w-[525px]">
                <DialogHeader>
                    <DialogTitle>
                        Apply for {targetRole} Role
                    </DialogTitle>
                    <DialogDescription>
                        Please provide a detailed reason for your application. Minimum 50 characters required.
                    </DialogDescription>
                </DialogHeader>

                <form onSubmit={handleSubmit}>
                    <div className="space-y-4 py-4">
                        <div className="space-y-2">
                            <Label htmlFor="name">Full Name</Label>
                            <input
                                id="name"
                                type="text"
                                placeholder="Enter your full name..."
                                value={name}
                                onChange={(e) => setName(e.target.value)}
                                className="flex h-10 w-full rounded-md border border-input bg-background px-3 py-2 text-sm ring-offset-background file:border-0 file:bg-transparent file:text-sm file:font-medium placeholder:text-muted-foreground focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 disabled:cursor-not-allowed disabled:opacity-50"
                                disabled={applyMutation.isPending || success}
                                required
                            />
                        </div>

                        <div className="space-y-2">
                            <Label htmlFor="reason">Reason for Application</Label>
                            <Textarea
                                id="reason"
                                placeholder="Explain why you need this role and how you plan to use it..."
                                value={reason}
                                onChange={(e) => setReason(e.target.value)}
                                rows={6}
                                className="resize-none"
                                disabled={applyMutation.isPending || success}
                            />
                            <p className="text-sm text-gray-500 dark:text-gray-400">
                                {reason.length} / 50 characters minimum
                            </p>
                        </div>

                        {error && (
                            <Alert variant="destructive">
                                <AlertCircle className="h-4 w-4" />
                                <AlertDescription>{error}</AlertDescription>
                            </Alert>
                        )}

                        {success && (
                            <Alert className="border-green-500 bg-green-50 dark:bg-green-950">
                                <CheckCircle2 className="h-4 w-4 text-green-600 dark:text-green-400" />
                                <AlertDescription className="text-green-600 dark:text-green-400">
                                    Application submitted successfully!
                                </AlertDescription>
                            </Alert>
                        )}
                    </div>

                    <DialogFooter>
                        <Button
                            type="button"
                            variant="outline"
                            onClick={handleClose}
                            disabled={applyMutation.isPending || success}
                        >
                            Cancel
                        </Button>
                        <Button
                            type="submit"
                            disabled={applyMutation.isPending || success || !name.trim() || reason.length < 50}
                        >
                            {applyMutation.isPending && (
                                <Loader2 className="mr-2 h-4 w-4 animate-spin" />
                            )}
                            Submit Application
                        </Button>
                    </DialogFooter>
                </form>
            </DialogContent>
        </Dialog>
    )
}
