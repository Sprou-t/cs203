'use client';

import { Bell } from 'lucide-react';
import { useState, useRef, useEffect } from 'react';
import { useRouter } from 'next/navigation';
import { useNotifications } from '../hooks/useNotifications';
import { formatDistanceToNow } from 'date-fns';

export function NotificationBell() {
    const router = useRouter();
    const [isOpen, setIsOpen] = useState(false);
    const dropdownRef = useRef<HTMLDivElement>(null);

    const {
        notifications,
        unreadCount,
        loading,
        markAsRead,
        markAllAsRead,
        refresh
    } = useNotifications();

    // Close dropdown when clicking outside
    useEffect(() => {
        function handleClickOutside(event: MouseEvent) {
            if (dropdownRef.current && !dropdownRef.current.contains(event.target as Node)) {
                setIsOpen(false);
            }
        }

        document.addEventListener('mousedown', handleClickOutside);
        return () => document.removeEventListener('mousedown', handleClickOutside);
    }, []);

    const handleNotificationClick = async (notificationId: number, newsId: number) => {
        await markAsRead(notificationId);
        setIsOpen(false);
        router.push(`/newsroom/${newsId}`);
    };

    const getUrgencyColor = (urgencyLevel: string) => {
        switch (urgencyLevel?.toLowerCase()) {
            case 'urgent':
                return 'text-red-600 dark:text-red-400 bg-red-50 dark:bg-red-950/50';
            case 'high':
                return 'text-orange-600 dark:text-orange-400 bg-orange-50 dark:bg-orange-950/50';
            case 'medium':
                return 'text-yellow-600 dark:text-yellow-400 bg-yellow-50 dark:bg-yellow-950/50';
            default:
                return 'text-green-600 dark:text-green-400 bg-green-50 dark:bg-green-950/50';
        }
    };

    return (
        <div className="relative" ref={dropdownRef}>
            {/* Bell Icon Button */}
            <button
                onClick={() => setIsOpen(!isOpen)}
                className="relative p-2 rounded-full transition-colors text-gray-600 dark:text-gray-300 hover:text-cyan-500 dark:hover:text-cyan-400 hover:bg-gray-100 dark:hover:bg-gray-800"
                aria-label="Notifications"
            >
                <Bell className="w-6 h-6" />

                {/* Unread Badge */}
                {unreadCount > 0 && (
                    <span className="absolute top-0 right-0 inline-flex items-center justify-center px-2 py-1 text-xs font-bold leading-none text-white transform translate-x-1/2 -translate-y-1/2 bg-red-600 rounded-full">
                        {unreadCount > 99 ? '99+' : unreadCount}
                    </span>
                )}
            </button>

            {/* Dropdown */}
            {isOpen && (
                <div className="absolute right-0 mt-2 w-96 rounded-lg shadow-lg border z-50 bg-white dark:bg-gray-900 border-gray-200 dark:border-gray-700">
                    {/* Header */}
                    <div className="px-4 py-3 border-b flex items-center justify-between border-gray-200 dark:border-gray-700">
                        <h3 className="text-lg font-semibold text-gray-900 dark:text-gray-100">
                            Notifications
                        </h3>
                        {unreadCount > 0 && (
                            <button
                                onClick={markAllAsRead}
                                className="text-sm font-medium text-blue-600 dark:text-cyan-400 hover:text-blue-800 dark:hover:text-cyan-300"
                            >
                                Mark all as read
                            </button>
                        )}
                    </div>

                    {/* Notifications List - removed scrollbar. */}
                    <div className="max-h-96 overflow-y-auto scrollbar-hide">
                        {loading ? (
                            <div className="px-4 py-8 text-center text-gray-500 dark:text-gray-400">
                                Loading notifications...
                            </div>
                        ) : !notifications || notifications.length === 0 ? (
                            <div className="px-4 py-8 text-center text-gray-500 dark:text-gray-400">
                                <Bell className="w-12 h-12 mx-auto mb-2 text-gray-300 dark:text-gray-600" />
                                <p>No notifications yet</p>
                                <p className="text-sm mt-1">We'll notify you when there's trade news</p>
                            </div>
                        ) : (
                            <div className="divide-y divide-gray-100 dark:divide-gray-700">
                                {notifications.map((notification) => (
                                    <button
                                        key={notification.notificationId}
                                        onClick={() => handleNotificationClick(
                                            notification.notificationId,
                                            notification.newsId
                                        )}
                                        className={`w-full px-4 py-3 text-left transition-colors ${
                                            !notification.isRead
                                                ? 'bg-blue-50 dark:bg-gray-800/50'
                                                : ''
                                        } hover:bg-gray-50 dark:hover:bg-gray-800`}
                                    >
                                        <div className="flex items-start gap-3">
                                            {/* Unread Indicator */}
                                            {!notification.isRead && (
                                                <div className="w-2 h-2 rounded-full mt-2 flex-shrink-0 bg-blue-600 dark:bg-cyan-400" />
                                            )}

                                            <div className="flex-1 min-w-0">
                                                {/* Urgency Badge */}
                                                <span className={`inline-block px-2 py-1 text-xs font-semibold rounded mb-1 ${getUrgencyColor(notification.urgencyLevel)}`}>
                                                    {notification.urgencyLevel?.toUpperCase()}
                                                </span>

                                                {/* Title */}
                                                <h4 className="text-sm font-medium truncate text-gray-900 dark:text-gray-100">
                                                    {notification.newsHeadline}
                                                </h4>

                                                {/* Message */}
                                                <p className="text-xs mt-1 line-clamp-2 text-gray-600 dark:text-gray-400">
                                                    {notification.message}
                                                </p>

                                                {/* Time */}
                                                <p className="text-xs mt-1 text-gray-400 dark:text-gray-500">
                                                    {formatDistanceToNow(new Date(notification.createdAt), { addSuffix: true })}
                                                </p>
                                            </div>
                                        </div>
                                    </button>
                                ))}
                            </div>
                        )}
                    </div>

                    {/* Footer */}
                    {notifications && notifications.length > 0 && (
                        <div className="px-4 py-3 border-t border-gray-200 dark:border-gray-700">
                            <button
                                onClick={() => {
                                    setIsOpen(false);
                                    router.push('/newsroom');
                                }}
                                className="w-full text-center text-sm font-medium text-blue-600 dark:text-cyan-400 hover:text-blue-800 dark:hover:text-cyan-300"
                            >
                                View all news →
                            </button>
                        </div>
                    )}
                </div>
            )}
        </div>
    );
}
