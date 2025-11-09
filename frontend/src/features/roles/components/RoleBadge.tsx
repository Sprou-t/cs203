'use client'

import { Badge } from '@/components/ui/badge'
import { Shield, Crown, User } from 'lucide-react'

interface RoleBadgeProps {
    role: 'USER' | 'ADMIN' | 'SUPERADMIN'
    showIcon?: boolean
}

export function RoleBadge({ role, showIcon = true }: RoleBadgeProps) {
    const config = {
        USER: {
            label: 'User',
            className: 'bg-gray-100 text-gray-700 border-gray-300 dark:bg-gray-700 dark:text-gray-300 dark:border-gray-600',
            icon: User,
        },
        ADMIN: {
            label: 'Admin',
            className: 'bg-cyan-100 text-cyan-700 border-cyan-300 dark:bg-cyan-900 dark:text-cyan-300 dark:border-cyan-700',
            icon: Shield,
        },
        SUPERADMIN: {
            label: 'SuperAdmin',
            className: 'bg-purple-100 text-purple-700 border-purple-300 dark:bg-purple-900 dark:text-purple-300 dark:border-purple-700',
            icon: Crown,
        },
    }

    const { label, className, icon: Icon } = config[role]

    return (
        <Badge variant="outline" className={className}>
            {showIcon && <Icon className="h-3 w-3" />}
            {label}
        </Badge>
    )
}
