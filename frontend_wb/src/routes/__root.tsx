import { createRootRoute, Link, Outlet } from '@tanstack/react-router'
import { ClerkProvider, SignedIn, SignedOut, SignInButton, UserButton } from '@clerk/clerk-react'

const PUBLISHABLE_KEY = import.meta.env.VITE_CLERK_PUBLISHABLE_KEY

if (!PUBLISHABLE_KEY) {
    throw new Error("Missing Publishable Key")
}

export function RootComponent() {
    return (
        <ClerkProvider publishableKey={PUBLISHABLE_KEY}>
            <div className='flex flex-col min-h-screen'>
                <header className='flex items-center gap-10 p-4 text-white bg-red-500'>
                    <Link to="/" className="[&.active]:font-bold">
                        Home
                    </Link>
                    <Link to="/about" className="[&.active]:font-bold">
                        About
                    </Link>
                    <Link to="/token" className="[&.active]:font-bold">
                        Token
                    </Link>

                    <div className="ml-auto">
                        <SignedIn>
                            <UserButton />
                        </SignedIn>
                        <SignedOut>
                            <SignInButton />
                        </SignedOut>
                    </div>
                </header>
                <main className="flex-grow p-6">
                    <Outlet />
                </main>
            </div>
        </ClerkProvider>
    )
}

export const Route = createRootRoute({
    component: RootComponent,
})