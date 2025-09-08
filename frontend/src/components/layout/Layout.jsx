import React from 'react';
import { useAuth } from '@clerk/clerk-react';
import { Link, useLocation } from '@tanstack/react-router';

const Layout = ({ children }) => {
    const { isSignedIn, user, signOut } = useAuth();
    const location = useLocation();

    const handleSignOut = async () => {
        try {
            await signOut();
            localStorage.removeItem('clerk-auth-token');
        } catch (error) {
            console.error('Sign out error:', error);
        }
    };

    const isActive = (path) => {
        return location.pathname === path;
    };

    return (
        <div className="min-h-screen bg-gray-50">
            {/* Fixed Navigation Header */}
            <nav className="sticky top-0 z-50 border-b shadow-lg bg-primary-500 border-primary-600">
                <div className="px-4 mx-auto max-w-7xl sm:px-6 lg:px-8">
                    <div className="flex justify-between h-16">
                        {/* Logo and main navigation */}
                        <div className="flex items-center">
                            <Link to="/" className="flex items-center space-x-3">
                                {/* Logo Image */}
                                <img
                                    src="/tariffease.png"
                                    alt="TariffEase Logo"
                                    className="object-contain h-8"
                                    onError={(e) => {
                                        // Fallback if image fails to load
                                        e.target.style.display = 'none';
                                        e.target.nextSibling.style.display = 'flex';
                                    }}
                                />
                                {/* Fallback logo if image doesn't load */}
                                <div className="items-center justify-center hidden w-8 h-8 bg-white rounded-lg">
                                    <span className="text-sm font-bold text-primary-600">TE</span>
                                </div>
                            </Link>

                            {/* Navigation Links with Custom Active Color */}
                            {isSignedIn && (
                                <div className="flex ml-10 space-x-6">
                                    <Link
                                        to="/calculator"
                                        className={`px-4 py-2 rounded-md text-sm font-medium transition-all duration-200 ${isActive('/calculator')
                                                ? 'text-white shadow-lg'
                                                : 'text-gray-200 hover:text-white hover:bg-primary-600 hover:bg-opacity-50'
                                            }`}
                                        style={{
                                            backgroundColor: isActive('/calculator') ? '#267dff' : 'transparent'
                                        }}
                                    >
                                        Calculator
                                    </Link>
                                    <Link
                                        to="/history"
                                        className={`px-4 py-2 rounded-md text-sm font-medium transition-all duration-200 ${isActive('/history')
                                                ? 'text-white shadow-lg'
                                                : 'text-gray-200 hover:text-white hover:bg-primary-600 hover:bg-opacity-50'
                                            }`}
                                        style={{
                                            backgroundColor: isActive('/history') ? '#267dff' : 'transparent'
                                        }}
                                    >
                                        History
                                    </Link>
                                    <Link
                                        to="/token"
                                        className={`px-4 py-2 rounded-md text-sm font-medium transition-all duration-200 ${isActive('/token')
                                            ? 'text-white shadow-lg'
                                            : 'text-gray-200 hover:text-white hover:bg-primary-600 hover:bg-opacity-50'
                                            }`}
                                        style={{
                                            backgroundColor: isActive('/token') ? '#267dff' : 'transparent'
                                        }}
                                    >
                                        Token
                                    </Link>
                                </div>
                            )}
                        </div>

                        {/* User menu */}
                        <div className="flex items-center space-x-4">
                            {isSignedIn ? (
                                <div className="flex items-center space-x-4">
                                    <div className="flex items-center space-x-2">
                                        <div className="flex items-center justify-center w-8 h-8 bg-white rounded-full bg-opacity-20">
                                            <span className="text-sm font-medium text-white">
                                                {user?.firstName?.[0] || user?.emailAddresses?.[0]?.emailAddress?.[0] || 'U'}
                                            </span>
                                        </div>
                                        <span className="text-sm text-gray-200">
                                            {user?.firstName || 'User'}
                                        </span>
                                    </div>
                                    <button
                                        onClick={handleSignOut}
                                        className="px-4 py-2 font-medium transition-colors bg-white rounded-lg text-primary-500 hover:bg-gray-100"
                                    >
                                        Sign Out
                                    </button>
                                </div>
                            ) : (
                                <div className="flex items-center space-x-3">
                                    <Link
                                        to="/sign-in"
                                        className="px-4 py-2 font-medium text-white transition-all duration-200 bg-white border border-white rounded-lg bg-opacity-10 hover:text-white border-opacity-30"
                                        style={{
                                            ':hover': {
                                                backgroundColor: '#267dff'
                                            }
                                        }}
                                        onMouseEnter={(e) => e.target.style.backgroundColor = '#267dff'}
                                        onMouseLeave={(e) => e.target.style.backgroundColor = 'rgba(255,255,255,0.1)'}
                                    >
                                        Sign In
                                    </Link>
                                    <Link
                                        to="/sign-up"
                                        className="px-4 py-2 font-medium transition-all duration-200 bg-white rounded-lg text-primary-500"
                                        style={{
                                            ':hover': {
                                                backgroundColor: '#267dff',
                                                color: 'white'
                                            }
                                        }}
                                        onMouseEnter={(e) => {
                                            e.target.style.backgroundColor = '#267dff';
                                            e.target.style.color = 'white';
                                        }}
                                        onMouseLeave={(e) => {
                                            e.target.style.backgroundColor = 'white';
                                            e.target.style.color = '#10116b';
                                        }}
                                    >
                                        Sign Up
                                    </Link>
                                </div>
                            )}
                        </div>
                    </div>
                </div>
            </nav>

            {/* Main Content */}
            <main className="px-4 py-6 mx-auto max-w-7xl sm:px-6 lg:px-8">
                {children}
            </main>

            {/* Footer */}
            <footer className="mt-auto bg-white border-t">
                <div className="px-4 py-8 mx-auto max-w-7xl sm:px-6 lg:px-8">
                    <div className="text-center">
                        <p className="text-sm text-gray-500">
                            © 2025 TariffEase by SinSinAlliance. Built for CS203 Project.
                        </p>
                    </div>
                </div>
            </footer>
        </div>
    );
};

export default Layout;
