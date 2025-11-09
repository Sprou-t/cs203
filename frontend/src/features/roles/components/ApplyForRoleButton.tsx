'use client'

import { useState } from 'react'
import { useRole } from '../hooks/useRole'
import { RoleBadge } from './RoleBadge'
import { Button } from '@/components/ui/button'
import { Badge } from '@/components/ui/badge'
import {
    DropdownMenu,
    DropdownMenuContent,
    DropdownMenuItem,
    DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu'
import { ChevronDown, Loader2 } from 'lucide-react'
import { RoleApplicationDialog } from './RoleApplicationDialog'

export function ApplyForRoleButton() {
    const { role, isLoading, permissions, hasPendingApplication, pendingApplication } = useRole()
    const [dialogOpen, setDialogOpen] = useState(false)
    const [selectedRole, setSelectedRole] = useState<'ADMIN' | 'SUPERADMIN' | null>(null)

    if (isLoading) {
        return (
            <div className="flex items-center gap-2">
                <Loader2 className="h-4 w-4 animate-spin" />
                <span className="text-sm text-gray-500 dark:text-gray-400">Loading role...</span>
            </div>
        )
    }

    const handleApplyClick = (targetRole: 'ADMIN' | 'SUPERADMIN') => {
        setSelectedRole(targetRole)
        setDialogOpen(true)
    }

    return (
        <>
            <div className="flex items-center gap-2">
                <RoleBadge role={role} />

                {!hasPendingApplication && (
                    <DropdownMenu>
                        <DropdownMenuTrigger asChild>
                            <Button variant="outline" size="sm" className="gap-1">
                                Apply for Role
                                <ChevronDown className="h-4 w-4" />
                            </Button>
                        </DropdownMenuTrigger>
                        <DropdownMenuContent align="end">
                            {permissions.canApplyForAdmin && (
                                <DropdownMenuItem onClick={() => handleApplyClick('ADMIN')}>
                                    Apply for Admin
                                </DropdownMenuItem>
                            )}
                            {permissions.canApplyForSuperAdmin && (
                                <DropdownMenuItem onClick={() => handleApplyClick('SUPERADMIN')}>
                                    Apply for SuperAdmin
                                </DropdownMenuItem>
                            )}
                            {!permissions.canApplyForAdmin && !permissions.canApplyForSuperAdmin && (
                                <DropdownMenuItem disabled>
                                    No roles available to apply for
                                </DropdownMenuItem>
                            )}
                        </DropdownMenuContent>
                    </DropdownMenu>
                )}

                {hasPendingApplication && pendingApplication && (
                    <Badge variant="outline" className="bg-amber-100 text-amber-700 border-amber-300 dark:bg-amber-900 dark:text-amber-300 dark:border-amber-700">
                        Pending: {pendingApplication.requestedRole}
                    </Badge>
                )}
            </div>

            <RoleApplicationDialog
                open={dialogOpen}
                onOpenChange={setDialogOpen}
                targetRole={selectedRole}
            />
        </>
    )
}
