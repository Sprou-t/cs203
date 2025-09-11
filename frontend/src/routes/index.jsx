import React from 'react';
import {
    createRootRoute,
    createRoute,
    createRouter,
    Outlet
} from '@tanstack/react-router';
import { SignIn, SignUp } from '@clerk/clerk-react';
import Layout from '../components/layout/Layout';
import Home from '../pages/Home';
import Calculator from '../pages/Calculator';
import Token from './Token';
import Token from './Token';

// Root route with layout
const rootRoute = createRootRoute({
    component: () => (
        <Layout>
            <Outlet />
        </Layout>
    ),
});

// Home route
const indexRoute = createRoute({
    getParentRoute: () => rootRoute,
    path: '/',
    component: Home,
});

// Calculator route
const calculatorRoute = createRoute({
    getParentRoute: () => rootRoute,
    path: '/calculator',
    component: Calculator,
});

// Auth routes
const signInRoute = createRoute({
    getParentRoute: () => rootRoute,
    path: '/sign-in',
    component: () => (
        <div className="max-w-md mx-auto">
            <div className="mb-8 text-center">
                <h1 className="text-2xl font-bold text-gray-900">Sign In to TariffEase</h1>
                <p className="mt-2 text-gray-600">Access your saved calculations and history</p>
            </div>
            <SignIn
                routing="path"
                path="/sign-in"
                signUpUrl="/sign-up"
                appearance={{
                    elements: {
                        formButtonPrimary: 'bg-primary-600 hover:bg-primary-700',
                        footerActionLink: 'text-primary-600 hover:text-primary-700'
                    }
                }}
            />
        </div>
    ),
});

const signUpRoute = createRoute({
    getParentRoute: () => rootRoute,
    path: '/sign-up',
    component: () => (
        <div className="max-w-md mx-auto">
            <div className="mb-8 text-center">
                <h1 className="text-2xl font-bold text-gray-900">Join TariffEase</h1>
                <p className="mt-2 text-gray-600">Start calculating tariffs for free</p>
            </div>
            <SignUp
                routing="path"
                path="/sign-up"
                signInUrl="/sign-in"
                appearance={{
                    elements: {
                        formButtonPrimary: 'bg-primary-600 hover:bg-primary-700',
                        footerActionLink: 'text-primary-600 hover:text-primary-700'
                    }
                }}
            />
        </div>
    ),
});

// History route (placeholder)
const historyRoute = createRoute({
    getParentRoute: () => rootRoute,
    path: '/history',
    component: () => (
        <div className="py-12 text-center">
            <div className="mb-4 text-6xl">📋</div>
            <h1 className="mb-2 text-2xl font-bold text-gray-900">Calculation History</h1>
            <p className="text-gray-600">Your saved calculations will appear here</p>
            <div className="mt-8">
                <button className="btn-primary" onClick={() => window.history.back()}>
                    ← Back to Calculator
                </button>
            </div>
        </div>
    ),
});

// Token route
const tokenRoute = createRoute({
    getParentRoute: () => rootRoute,
    path: '/token',
    component: Token,
});

// Create route tree
const routeTree = rootRoute.addChildren([
    indexRoute,
    calculatorRoute,
    signInRoute,
    signUpRoute,
    historyRoute,
    tokenRoute,
]);

// Create and export router
export const router = createRouter({
    routeTree,
    defaultPreload: 'intent',
});
