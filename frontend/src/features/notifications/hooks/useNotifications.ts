import { useState, useEffect, useCallback } from 'react';
import { useAuth } from '@clerk/nextjs';

export interface Notification {
    notificationId: number;
    newsId: number;
    title: string;
    message: string;
    notificationType: string;
    isRead: boolean;
    createdAt: string;
    readAt: string | null;
    newsHeadline: string;
    urgencyLevel: string;
}

const API_BASE_URL = process.env.NEXT_PUBLIC_API_BASE_URL || 'http://localhost:8080';

/**
 * Hook to manage notifications for the current user.
 * Automatically polls for new notifications every 30 seconds.
 */
export function useNotifications(pollInterval: number = 30000) {
    const { getToken } = useAuth();
    const [notifications, setNotifications] = useState<Notification[]>([]);
    const [unreadCount, setUnreadCount] = useState(0);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);

    // Fetch notifications
    const fetchNotifications = useCallback(async (unreadOnly: boolean = false) => {
        try {
            const token = await getToken();
            if (!token) return;

            const url = unreadOnly
                ? `${API_BASE_URL}/api/notifications?unreadOnly=true`
                : `${API_BASE_URL}/api/notifications`;

            const response = await fetch(url, {
                headers: {
                    'Authorization': `Bearer ${token}`,
                },
            });

            if (!response.ok) {
                throw new Error('Failed to fetch notifications');
            }

            const data: Notification[] = await response.json();
            setNotifications(data || []);
            setError(null);
        } catch (err) {
            setError(err instanceof Error ? err.message : 'Unknown error');
            console.error('Error fetching notifications:', err);
        } finally {
            setLoading(false);
        }
    }, [getToken]);

    // Fetch unread count
    const fetchUnreadCount = useCallback(async () => {
        try {
            const token = await getToken();
            if (!token) return;

            const response = await fetch(`${API_BASE_URL}/api/notifications/unread/count`, {
                headers: {
                    'Authorization': `Bearer ${token}`,
                },
            });

            if (!response.ok) return;

            const data = await response.json();
            setUnreadCount(data.count);
        } catch (err) {
            console.error('Error fetching unread count:', err);
        }
    }, [getToken]);

    // Mark single notification as read
    const markAsRead = useCallback(async (notificationId: number) => {
        try {
            const token = await getToken();
            if (!token) return;

            const response = await fetch(`${API_BASE_URL}/api/notifications/${notificationId}/read`, {
                method: 'POST',
                headers: {
                    'Authorization': `Bearer ${token}`,
                },
            });

            if (!response.ok) {
                throw new Error('Failed to mark notification as read');
            }

            // Update local state
            setNotifications(prev =>
                prev.map(notif =>
                    notif.notificationId === notificationId
                        ? { ...notif, isRead: true, readAt: new Date().toISOString() }
                        : notif
                )
            );
            setUnreadCount(prev => Math.max(0, prev - 1));
        } catch (err) {
            console.error('Error marking notification as read:', err);
        }
    }, [getToken]);

    // Mark all notifications as read
    const markAllAsRead = useCallback(async () => {
        try {
            const token = await getToken();
            if (!token) return;

            const response = await fetch(`${API_BASE_URL}/api/notifications/read-all`, {
                method: 'POST',
                headers: {
                    'Authorization': `Bearer ${token}`,
                },
            });

            if (!response.ok) {
                throw new Error('Failed to mark all as read');
            }

            // Update local state
            setNotifications(prev =>
                prev.map(notif => ({ ...notif, isRead: true, readAt: new Date().toISOString() }))
            );
            setUnreadCount(0);
        } catch (err) {
            console.error('Error marking all as read:', err);
        }
    }, [getToken]);

    // Initial fetch
    useEffect(() => {
        fetchNotifications();
    }, [fetchNotifications]);

    // Polling for new notifications
    useEffect(() => {
        if (pollInterval <= 0) return;

        const interval = setInterval(() => {
            fetchUnreadCount();
        }, pollInterval);

        return () => clearInterval(interval);
    }, [pollInterval, fetchUnreadCount]);

    return {
        notifications,
        unreadCount,
        loading,
        error,
        fetchNotifications,
        markAsRead,
        markAllAsRead,
        refresh: fetchNotifications,
    };
}
