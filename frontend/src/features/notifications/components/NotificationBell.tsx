'use client';

import { Bell } from 'lucide-react';
import { useState, useRef, useEffect } from 'react';
import { useRouter } from 'next/navigation';
import { useTheme } from 'next-themes';
import { useNotifications } from '../hooks/useNotifications';
import { formatDistanceToNow } from 'date-fns';

export function NotificationBell() {
    const router = useRouter();
    const { theme } = useTheme();
    const isDark = theme === 'dark';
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
                return isDark ? 'text-red-400 bg-red-950/50' : 'text-red-600 bg-red-50';
            case 'high':
                return isDark ? 'text-orange-400 bg-orange-950/50' : 'text-orange-600 bg-orange-50';
            case 'medium':
                return isDark ? 'text-yellow-400 bg-yellow-950/50' : 'text-yellow-600 bg-yellow-50';
            default:
                return isDark ? 'text-green-400 bg-green-950/50' : 'text-green-600 bg-green-50';
        }
    };

    return (
        <div className="relative" ref={dropdownRef}>
            {/* Bell Icon Button */}
            <button
                onClick={() => setIsOpen(!isOpen)}
                className={`relative p-2 rounded-full transition-colors ${isDark
                        ? 'text-gray-300 hover:text-cyan-400 hover:bg-gray-800'
                        : 'text-gray-600 hover:text-cyan-500 hover:bg-gray-100'
                    }`}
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
                <div className={`absolute right-0 mt-2 w-96 rounded-lg shadow-lg border z-50 ${isDark
                        ? 'bg-gray-900 border-gray-700'
                        : 'bg-white border-gray-200'
                    }`}>
                    {/* Header */}
                    <div className={`px-4 py-3 border-b flex items-center justify-between ${isDark ? 'border-gray-700' : 'border-gray-200'
                        }`}>
                        <h3 className={`text-lg font-semibold ${isDark ? 'text-gray-100' : 'text-gray-900'
                            }`}>
                            Notifications
                        </h3>
                        {unreadCount > 0 && (
                            <button
                                onClick={markAllAsRead}
                                className={`text-sm font-medium ${isDark
                                        ? 'text-cyan-400 hover:text-cyan-300'
                                        : 'text-blue-600 hover:text-blue-800'
                                    }`}
                            >
                                Mark all as read
                            </button>
                        )}
                    </div>

                    {/* Notifications List - removed scrollbar */}
                    <div className="max-h-96 overflow-y-auto scrollbar-hide">
                        {loading ? (
                            <div className={`px-4 py-8 text-center ${isDark ? 'text-gray-400' : 'text-gray-500'
                                }`}>
                                Loading notifications...
                            </div>
                        ) : !notifications || notifications.length === 0 ? (
                            <div className={`px-4 py-8 text-center ${isDark ? 'text-gray-400' : 'text-gray-500'
                                }`}>
                                <Bell className={`w-12 h-12 mx-auto mb-2 ${isDark ? 'text-gray-600' : 'text-gray-300'
                                    }`} />
                                <p>No notifications yet</p>
                                <p className="text-sm mt-1">We'll notify you when there's trade news</p>
                            </div>
                        ) : (
                            <div className={`divide-y ${isDark ? 'divide-gray-700' : 'divide-gray-100'
                                }`}>
                                {notifications.map((notification) => (
                                    <button
                                        key={notification.notificationId}
                                        onClick={() => handleNotificationClick(
                                            notification.notificationId,
                                            notification.newsId
                                        )}
                                        className={`w-full px-4 py-3 text-left transition-colors ${!notification.isRead
                                                ? isDark ? 'bg-gray-800/50' : 'bg-blue-50'
                                                : ''
                                            } ${isDark
                                                ? 'hover:bg-gray-800'
                                                : 'hover:bg-gray-50'
                                            }`}
                                    >
                                        <div className="flex items-start gap-3">
                                            {/* Unread Indicator */}
                                            {!notification.isRead && (
                                                <div className={`w-2 h-2 rounded-full mt-2 flex-shrink-0 ${isDark ? 'bg-cyan-400' : 'bg-blue-600'
                                                    }`} />
                                            )}

                                            <div className="flex-1 min-w-0">
                                                {/* Urgency Badge */}
                                                <span className={`inline-block px-2 py-1 text-xs font-semibold rounded mb-1 ${getUrgencyColor(notification.urgencyLevel)}`}>
                                                    {notification.urgencyLevel?.toUpperCase()}
                                                </span>

                                                {/* Title */}
                                                <h4 className={`text-sm font-medium truncate ${isDark ? 'text-gray-100' : 'text-gray-900'
                                                    }`}>
                                                    {notification.newsHeadline}
                                                </h4>

                                                {/* Message */}
                                                <p className={`text-xs mt-1 line-clamp-2 ${isDark ? 'text-gray-400' : 'text-gray-600'
                                                    }`}>
                                                    {notification.message}
                                                </p>

                                                {/* Time */}
                                                <p className={`text-xs mt-1 ${isDark ? 'text-gray-500' : 'text-gray-400'
                                                    }`}>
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
                        <div className={`px-4 py-3 border-t ${isDark ? 'border-gray-700' : 'border-gray-200'
                            }`}>
                            <button
                                onClick={() => {
                                    setIsOpen(false);
                                    router.push('/newsroom');
                                }}
                                className={`w-full text-center text-sm font-medium ${isDark
                                        ? 'text-cyan-400 hover:text-cyan-300'
                                        : 'text-blue-600 hover:text-blue-800'
                                    }`}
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
