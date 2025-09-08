import React from "react";
import { useAuth } from "@clerk/clerk-react";
import { Link, useLocation } from "@tanstack/react-router";

const Layout = ({ children }) => {
  const { isSignedIn, user, signOut, isLoaded } = useAuth();
  const location = useLocation();

  const handleSignOut = async () => {
    try {
      await signOut();
      localStorage.removeItem("clerk-auth-token");
    } catch (error) {
      console.error("Sign out error:", error);
    }
  };

  const isActive = (path) => {
    return location.pathname === path;
  };

  // Show loading state while Clerk is initializing to prevent flash
  if (!isLoaded) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-center">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-500 mx-auto mb-4"></div>
          <p className="text-gray-600">Loading...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Fixed Navigation Header */}
      <nav className="bg-primary-500 shadow-lg border-b border-primary-600 sticky top-0 z-50">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex justify-between h-16">
            {/* Logo and main navigation */}
            <div className="flex items-center">
              <Link to="/" className="flex items-center space-x-3">
                {/* Logo Image */}
                <img
                  src="/tariffease.png"
                  alt="TariffEase Logo"
                  className="h-8 object-contain"
                  onError={(e) => {
                    // Fallback if image fails to load
                    e.target.style.display = "none";
                    e.target.nextSibling.style.display = "flex";
                  }}
                />
                {/* Fallback logo if image doesn't load */}
                <div className="w-8 h-8 bg-white rounded-lg items-center justify-center hidden">
                  <span className="text-primary-600 font-bold text-sm">TE</span>
                </div>
              </Link>

              {/* Navigation Links with Custom Active Color */}
              {isSignedIn && (
                <div className="ml-10 flex space-x-6">
                  <Link
                    to="/calculator"
                    className={`px-4 py-2 rounded-md text-sm font-medium transition-all duration-200 ${
                      isActive("/calculator")
                        ? "text-white shadow-lg"
                        : "text-gray-200 hover:text-white hover:bg-primary-600 hover:bg-opacity-50"
                    }`}
                    style={{
                      backgroundColor: isActive("/calculator")
                        ? "#267dff"
                        : "transparent",
                    }}
                  >
                    Calculator
                  </Link>
                  <Link
                    to="/history"
                    className={`px-4 py-2 rounded-md text-sm font-medium transition-all duration-200 ${
                      isActive("/history")
                        ? "text-white shadow-lg"
                        : "text-gray-200 hover:text-white hover:bg-primary-600 hover:bg-opacity-50"
                    }`}
                    style={{
                      backgroundColor: isActive("/history")
                        ? "#267dff"
                        : "transparent",
                    }}
                  >
                    History
                  </Link>
                </div>
              )}
            </div>

            {/* User menu */}
            <div className="flex items-center space-x-4">
              {isSignedIn ? (
                <div className="flex items-center space-x-4">
                  <div className="flex items-center space-x-2">
                    <div className="w-8 h-8 bg-white bg-opacity-20 rounded-full flex items-center justify-center">
                      <span className="text-white text-sm font-medium">
                        {user?.firstName?.[0] ||
                          user?.emailAddresses?.[0]?.emailAddress?.[0] ||
                          "U"}
                      </span>
                    </div>
                    <span className="text-sm text-gray-200">
                      {user?.firstName || "User"}
                    </span>
                  </div>
                  <button
                    onClick={handleSignOut}
                    className="bg-white text-primary-500 hover:bg-gray-100 font-medium py-2 px-4 rounded-lg transition-colors"
                  >
                    Sign Out
                  </button>
                </div>
              ) : (
                <div className="flex items-center space-x-3">
                  <Link
                    to="/sign-in"
                    className="bg-white bg-opacity-10 text-white hover:text-white font-medium py-2 px-4 rounded-lg transition-all duration-200 border border-white border-opacity-30"
                    style={{
                      ":hover": {
                        backgroundColor: "#267dff",
                      },
                    }}
                    onMouseEnter={(e) =>
                      (e.target.style.backgroundColor = "#267dff")
                    }
                    onMouseLeave={(e) =>
                      (e.target.style.backgroundColor = "rgba(255,255,255,0.1)")
                    }
                  >
                    Sign In
                  </Link>
                  <Link
                    to="/sign-up"
                    className="bg-white text-primary-500 font-medium py-2 px-4 rounded-lg transition-all duration-200"
                    style={{
                      ":hover": {
                        backgroundColor: "#267dff",
                        color: "white",
                      },
                    }}
                    onMouseEnter={(e) => {
                      e.target.style.backgroundColor = "#267dff";
                      e.target.style.color = "white";
                    }}
                    onMouseLeave={(e) => {
                      e.target.style.backgroundColor = "white";
                      e.target.style.color = "#10116b";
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
      <main className="max-w-7xl mx-auto py-6 px-4 sm:px-6 lg:px-8">
        {children}
      </main>

      {/* Footer */}
      <footer className="bg-white border-t mt-auto">
        <div className="max-w-7xl mx-auto py-8 px-4 sm:px-6 lg:px-8">
          <div className="text-center">
            <p className="text-gray-500 text-sm">
              © 2025 TariffEase by SinSinAlliance. Built for CS203 Project.
            </p>
          </div>
        </div>
      </footer>
    </div>
  );
};

export default Layout;
