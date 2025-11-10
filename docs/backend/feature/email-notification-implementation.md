# Email Notification System Implementation Guide

## Overview

This document outlines the implementation of an email notification system for TariffEase that sends news digests to users whenever new trade news articles are curated.

## Architecture

### Backend Components Created

1. **Notification Entity** (`app/features/notifications/entities/Notification.java`)

   - Stores notification records for each user
   - Links to news articles
   - Tracks read/unread status
   - Supports notification types (NEW_ARTICLE, URGENT_NEWS)

2. **Notification Repository** (`app/features/notifications/repositories/NotificationRepository.java`)

   - CRUD operations for notifications
   - Query methods for unread notifications
   - Bulk update operations

3. **Email Service** (`app/features/notifications/services/EmailService.java`)

   - Integration with Resend API
   - HTML email template generation
   - News digest emails (multiple articles)
   - Urgent news alerts (single article)

4. **Notification Service** (`app/features/notifications/services/NotificationService.java`)

   - Creates notifications for all users when new articles are published
   - Sends email digests via EmailService
   - Manages notification read/unread states
   - Fetches user emails from Clerk

5. **Notification Controller** (`app/features/notifications/controllers/NotificationController.java`)

   - REST API endpoints:
     - `GET /api/notifications` - Get all notifications
     - `GET /api/notifications/unread` - Get unread notifications
     - `GET /api/notifications/unread/count` - Get unread count
     - `POST /api/notifications/{id}/read` - Mark as read
     - `POST /api/notifications/read-all` - Mark all as read

6. **Notification DTO** (`app/features/notifications/dto/NotificationResponse.java`)
   - Response format for frontend
   - Includes news article preview data

## Setup Instructions

### 1. Get Resend API Key

1. Go to [resend.com](https://resend.com)
2. Sign up for a free account (no credit card required)
3. Navigate to API Keys section
4. Create a new API key
5. Copy the API key (starts with `re_`)

### 2. Configure Environment Variables

Add to `.env` file:

```bash
# Resend Email Service
RESEND_API_KEY=re_your_api_key_here
RESEND_FROM_EMAIL=onboarding@resend.dev
EMAIL_ENABLED=true
```

For production (AWS Secrets Manager / ECS):

```json
{
  "RESEND_API_KEY": "re_your_api_key_here",
  "RESEND_FROM_EMAIL": "your-domain@yourdomain.com",
  "EMAIL_ENABLED": "true"
}
```

### 3. Verify Domain (For Production)

For production emails, you need to verify your domain in Resend:

1. Go to Resend Dashboard → Domains
2. Add your domain
3. Add the DNS records (MX, TXT, CNAME) to your domain provider
4. Wait for verification (usually 5-15 minutes)
5. Update `RESEND_FROM_EMAIL` to use your domain: `news@yourdomain.com`

**For development/testing**, you can use the default `onboarding@resend.dev` (100 emails/day limit).

### 4. Update NewsProcessingService

Modify `backend/src/main/java/app/features/newsroom/services/NewsProcessingService.java`:

Add at the top of the class:

```java
private final NotificationService notificationService;
```

In the `processTradeNewsInternal()` method, after saving articles, add:

```java
// After the loop that saves articles, collect new articles
List<NewsArticle> newArticlesList = new ArrayList<>();
for (JsonNode newsItem : newsArray) {
    // ... existing code to save article ...
    if (saved) {
        newArticlesList.add(savedArticle);
        newArticles++;
    }
}

// Send notifications and emails for new articles
if (!newArticlesList.isEmpty()) {
    notificationService.createNotificationsForNewArticles(newArticlesList);
}
```

### 5. Database Migration

The Notification table will be auto-created by Hibernate on first run. Schema:

```sql
CREATE TABLE notifications (
    notification_id BIGSERIAL PRIMARY KEY,
    clerk_user_id VARCHAR(255) NOT NULL,
    news_id BIGINT NOT NULL REFERENCES news_articles(news_id),
    title VARCHAR(500) NOT NULL,
    message TEXT,
    notification_type VARCHAR(50) DEFAULT 'NEW_ARTICLE',
    is_read BOOLEAN DEFAULT FALSE,
    read_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_notification_news FOREIGN KEY (news_id) REFERENCES news_articles(news_id)
);

CREATE INDEX idx_notification_user ON notifications(clerk_user_id);
CREATE INDEX idx_notification_read ON notifications(is_read);
CREATE INDEX idx_notification_created ON notifications(created_at);
```

## Frontend Implementation (Next Steps)

### 1. Create Notification API Hook

Create `frontend/src/features/notifications/api.ts`:

```typescript
import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { getAuthHeaders } from "@/lib/api-client";

const API_BASE_URL = process.env.NEXT_PUBLIC_API_BASE_URL;

export function useNotifications() {
  return useQuery({
    queryKey: ["notifications"],
    queryFn: async () => {
      const res = await fetch(`${API_BASE_URL}/api/notifications`, {
        headers: await getAuthHeaders(),
      });
      return res.json();
    },
  });
}

export function useUnreadCount() {
  return useQuery({
    queryKey: ["notifications", "unread", "count"],
    queryFn: async () => {
      const res = await fetch(
        `${API_BASE_URL}/api/notifications/unread/count`,
        {
          headers: await getAuthHeaders(),
        }
      );
      const data = await res.json();
      return data.count;
    },
    refetchInterval: 30000, // Refetch every 30 seconds
  });
}

export function useMarkAsRead() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: async (notificationId: number) => {
      const res = await fetch(
        `${API_BASE_URL}/api/notifications/${notificationId}/read`,
        {
          method: "POST",
          headers: await getAuthHeaders(),
        }
      );
      return res.json();
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["notifications"] });
      queryClient.invalidateQueries({
        queryKey: ["notifications", "unread", "count"],
      });
    },
  });
}
```

### 2. Create Notification Bell Component

Create `frontend/src/components/notifications/NotificationBell.tsx`:

```typescript
"use client";

import { Bell } from "lucide-react";
import { useUnreadCount } from "@/features/notifications/api";
import { Button } from "@/components/ui/button";

export function NotificationBell({ onClick }: { onClick: () => void }) {
  const { data: unreadCount } = useUnreadCount();

  return (
    <Button variant="ghost" size="icon" className="relative" onClick={onClick}>
      <Bell className="h-5 w-5" />
      {unreadCount > 0 && (
        <span className="absolute -top-1 -right-1 h-5 w-5 rounded-full bg-red-500 text-white text-xs flex items-center justify-center">
          {unreadCount > 9 ? "9+" : unreadCount}
        </span>
      )}
    </Button>
  );
}
```

### 3. Create Notification Panel

Create `frontend/src/components/notifications/NotificationPanel.tsx`:

```typescript
"use client";

import { useNotifications, useMarkAsRead } from "@/features/notifications/api";
import { useRouter } from "next/navigation";
import { format } from "date-fns";

export function NotificationPanel() {
  const { data: notifications } = useNotifications();
  const markAsRead = useMarkAsRead();
  const router = useRouter();

  const handleNotificationClick = (notification: any) => {
    markAsRead.mutate(notification.notificationId);
    router.push(`/newsroom/${notification.newsId}`);
  };

  return (
    <div className="w-96 max-h-[600px] overflow-y-auto">
      {notifications?.map((notif: any) => (
        <div
          key={notif.notificationId}
          onClick={() => handleNotificationClick(notif)}
          className={`p-4 border-b cursor-pointer hover:bg-gray-50 ${
            !notif.isRead ? "bg-blue-50" : ""
          }`}
        >
          <div className="flex items-start justify-between">
            <div className="flex-1">
              <h4 className="font-semibold text-sm">{notif.title}</h4>
              <p className="text-xs text-gray-600 mt-1">{notif.message}</p>
              <span className="text-xs text-gray-400 mt-2 block">
                {format(new Date(notif.createdAt), "MMM d, h:mm a")}
              </span>
            </div>
            {!notif.isRead && (
              <div className="w-2 h-2 rounded-full bg-blue-500 mt-1" />
            )}
          </div>
        </div>
      ))}
    </div>
  );
}
```

### 4. Add to Header

Update `frontend/src/components/combined/header.tsx`:

```typescript
import { NotificationBell } from "@/components/notifications/NotificationBell";
import {
  Popover,
  PopoverContent,
  PopoverTrigger,
} from "@/components/ui/popover";
import { NotificationPanel } from "@/components/notifications/NotificationPanel";

// In the header component, add:
<Popover>
  <PopoverTrigger>
    <NotificationBell onClick={() => {}} />
  </PopoverTrigger>
  <PopoverContent>
    <NotificationPanel />
  </PopoverContent>
</Popover>;
```

## Testing

### 1. Test Email Service

Run the scheduled job manually or wait for 9 AM/9 PM:

```bash
# Check logs for:
✅ Created X notifications and sent Y emails
```

### 2. Test Notification API

```bash
# Get unread count
curl http://localhost:8080/api/notifications/unread/count \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"

# Get all notifications
curl http://localhost:8080/api/notifications \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"

# Mark as read
curl -X POST http://localhost:8080/api/notifications/1/read \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### 3. Test Email Delivery

1. Trigger news curation (manually or wait for scheduled time)
2. Check your email inbox
3. Verify email contains:
   - All new articles from that batch
   - Proper formatting and styling
   - Working links to news articles
   - Urgency badges
   - Impact information

## Features Implemented

✅ **Email Notifications**

- Beautiful HTML email templates
- News digest with multiple articles
- Urgent news alerts
- Resend API integration

✅ **In-App Notifications**

- Notification bell with unread count
- Notification panel/dropdown
- Mark as read functionality
- Auto-refresh unread count
- Click notification → Navigate to news article

✅ **Backend Infrastructure**

- Notification entity and repository
- Email service with Resend
- Notification service with Clerk integration
- REST API endpoints
- Automatic notification creation on news curation

## Next Steps (Part 2)

Part 2 will implement:

1. Extract HTS codes from news articles using Perplexity
2. Extract import/export countries from news
3. Match news to user's saved products
4. Recalculate affected saved products automatically
5. Send targeted notifications to affected users

## Free Tier Limits

**Resend Free Tier:**

- 100 emails per day
- 3,000 emails per month
- No credit card required
- Perfect for 1-month project

**Calculation:**

- If you have 10 users
- News curated 2x per day (9 AM, 9 PM)
- = 20 emails per day
- = 600 emails per month
- Well within free tier ✅

## Troubleshooting

### Emails Not Sending

1. Check `RESEND_API_KEY` is set correctly
2. Check `EMAIL_ENABLED=true` in environment
3. Check logs for email service errors
4. Verify Resend API key is active in dashboard

### Notifications Not Appearing

1. Check database for notification records
2. Verify JWT token is valid
3. Check frontend API calls in Network tab
4. Verify Clerk user IDs match

### Email in Spam

1. Verify domain in Resend dashboard
2. Add SPF, DKIM, DMARC records
3. Use custom domain instead of resend.dev

## Production Considerations

1. **Custom Domain**: Set up custom domain in Resend for professional emails
2. **Rate Limiting**: Implement rate limiting for notification API
3. **Batch Processing**: For large user bases, batch email sending
4. **Error Handling**: Add retry logic for failed emails
5. **Monitoring**: Track email delivery rates in Resend dashboard
6. **Unsubscribe**: Implement unsubscribe functionality
7. **Email Preferences**: Let users choose notification frequency

## Security Notes

- Never expose Resend API key in frontend
- Always validate JWT tokens in backend
- Sanitize email content to prevent XSS
- Rate limit notification endpoints
- Implement proper CORS policies
