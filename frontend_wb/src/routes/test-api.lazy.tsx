import { createLazyFileRoute } from '@tanstack/react-router'
import { useAuth, useUser } from '@clerk/clerk-react';
import { useState } from 'react';

export const Route = createLazyFileRoute('/test-api')({
    component: TestApi,
})

function TestApi() {
    const { getToken, isSignedIn } = useAuth();
    const { user } = useUser();
    const [result, setResult] = useState<string>('');
    const [loading, setLoading] = useState(false);

    const testHealthEndpoint = async () => {
        setLoading(true);
        try {
            const response = await fetch('http://localhost:8080/api/test/health');
            const data = await response.text();
            setResult(`Health check: ${response.status} - ${data}`);
        } catch (error) {
            setResult(`Error: ${error}`);
        }
        setLoading(false);
    };

    const testUsersEndpoint = async () => {
        setLoading(true);
        try {
            const token = await getToken();
            const response = await fetch('http://localhost:8080/api/users', {
                headers: {
                    'Authorization': `Bearer ${token}`,
                    'Content-Type': 'application/json',
                },
            });

            if (response.ok) {
                const data = await response.json();
                setResult(`Users: ${JSON.stringify(data, null, 2)}`);
            } else {
                setResult(`Error: ${response.status} - ${response.statusText}`);
            }
        } catch (error) {
            setResult(`Error: ${error}`);
        }
        setLoading(false);
    };

    return (
        <div className="p-4 space-y-4">
            <h1 className="text-2xl font-bold">Test Backend API</h1>

            <div className="space-y-2">
                <p><strong>Signed In:</strong> {isSignedIn ? 'Yes' : 'No'}</p>
                {user && <p><strong>User:</strong> {user.primaryEmailAddress?.emailAddress}</p>}
            </div>

            <div className="space-x-4">
                <button
                    onClick={testHealthEndpoint}
                    disabled={loading}
                    className="bg-green-500 hover:bg-green-700 text-white font-bold py-2 px-4 rounded disabled:opacity-50"
                >
                    Test Health (No Auth)
                </button>

                <button
                    onClick={testUsersEndpoint}
                    disabled={loading || !isSignedIn}
                    className="bg-blue-500 hover:bg-blue-700 text-white font-bold py-2 px-4 rounded disabled:opacity-50"
                >
                    Test Users (With Auth)
                </button>
            </div>

            {result && (
                <div className="mt-4 p-4 bg-gray-100 rounded">
                    <pre className="whitespace-pre-wrap text-sm">{result}</pre>
                </div>
            )}
        </div>
    );
}
