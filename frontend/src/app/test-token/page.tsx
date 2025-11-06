"use client";

// CLERK TEMPORARILY DISABLED - Uncomment to re-enable authentication
// import { useAuth } from "@clerk/nextjs";
import { useState } from "react";

export default function TestTokenPage() {
    // CLERK TEMPORARILY DISABLED - Uncomment to re-enable authentication
    // const { getToken } = useAuth();
    const getToken = async () => null;  // Stubbed for testing

    const [token, setToken] = useState<string | null>(null);
    const [loading, setLoading] = useState(false);

    const handleGetToken = async () => {
        setLoading(true);
        try {
            const jwtToken = await getToken();
            setToken(jwtToken);
            console.log('JWT Token:', jwtToken);
        } catch (error) {
            console.error('Error getting token:', error);
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="container mx-auto p-8">
            <h1 className="text-2xl font-bold mb-4">JWT Token Test</h1>

            <button
                onClick={handleGetToken}
                disabled={loading}
                className="bg-blue-500 text-white px-4 py-2 rounded hover:bg-blue-600 disabled:opacity-50"
            >
                {loading ? 'Getting Token...' : 'Get JWT Token'}
            </button>

            {token && (
                <div className="mt-4">
                    <h2 className="text-lg font-semibold mb-2">Your JWT Token:</h2>
                    <div className="bg-gray-100 p-4 rounded break-all text-sm">
                        {token}
                    </div>
                    <button
                        onClick={() => navigator.clipboard.writeText(token)}
                        className="mt-2 bg-green-500 text-white px-3 py-1 rounded text-sm hover:bg-green-600"
                    >
                        Copy to Clipboard
                    </button>
                </div>
            )}
        </div>
    );
}

