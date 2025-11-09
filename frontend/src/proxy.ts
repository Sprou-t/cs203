import { clerkMiddleware, createRouteMatcher } from "@clerk/nextjs/server";
import { NextResponse } from 'next/server';

// Public routes that don't require authentication
const isPublicRoute = createRouteMatcher([
    "/",
    "/sign-in(.*)",
    "/sign-up(.*)",
    "/demo(.*)",
    "/test-env(.*)",
    "/api/v1/tariffs/calculate",
    "/api/v1/hts/search",
    "/api/v1/countries",
]);

export default clerkMiddleware(async (auth, req) => {
    const { userId, sessionClaims } = await auth();

    // Allow public routes without authentication
    if (isPublicRoute(req)) {
        return NextResponse.next();
    }

    // For protected routes, ensure user is authenticated
    if (!userId) {
        const signInUrl = new URL('/sign-in', req.url);
        signInUrl.searchParams.set('redirect_url', req.url);
        return NextResponse.redirect(signInUrl);
    }

    // Get user role from Clerk metadata
    // Note: Clerk uses 'public_metadata' (underscore) in JWT, not 'publicMetadata' (camelCase)
    const publicMetadata = (sessionClaims as any)?.public_metadata || sessionClaims?.publicMetadata;
    const role = publicMetadata?.role || 'USER';

    // Debug logging for admin routes
    if (req.nextUrl.pathname.startsWith('/superadmin') || req.nextUrl.pathname.startsWith('/admin')) {
        console.log('🔍 Middleware Check:', {
            path: req.nextUrl.pathname,
            role: role,
            publicMetadata: publicMetadata,
            hasMetadata: !!publicMetadata,
        });
    }

    // Protect /admin/* routes - require ADMIN or SUPERADMIN
    if (req.nextUrl.pathname.startsWith('/admin')) {
        if (role !== 'ADMIN' && role !== 'SUPERADMIN') {
            console.log('❌ Admin access denied, role:', role);
            return NextResponse.redirect(new URL('/dashboard', req.url));
        }
    }

    // Protect /superadmin/* routes - require SUPERADMIN only
    if (req.nextUrl.pathname.startsWith('/superadmin')) {
        if (role !== 'SUPERADMIN') {
            console.log('❌ SuperAdmin access denied, role:', role);
            return NextResponse.redirect(new URL('/dashboard', req.url));
        }
    }

    return NextResponse.next();
});

export const config = {
    matcher: [
        // Skip Next.js internals and all static files, unless found in search params
        "/((?!_next|[^?]*\\.(?:html?|css|js(?!on)|jpe?g|webp|png|gif|svg|ttf|woff2?|ico|csv|docx?|xlsx?|zip|webmanifest)).*)",
        // Always run for API routes
        "/(api|trpc)(.*)",
    ],
};
