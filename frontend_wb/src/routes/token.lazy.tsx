import { createLazyFileRoute } from '@tanstack/react-router'
import { useAuth } from '@clerk/clerk-react';
import { useState } from 'react';

export const Route = createLazyFileRoute('/token')({
  component: Token,
})

function Token() {
  const { getToken } = useAuth();
  const [token, setToken] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  const handleGetToken = async () => {
    try {
        const token = await getToken({ template: 'cs203' });
      setToken(token);
      console.log(token);
    } catch (e) {
      console.error(e);
      setError("Failed to get token. Are you signed in?");
    }
  };

  return (
    <div className="p-2 space-y-4">
      <h3 className="text-xl font-bold">Get Clerk Token</h3>
      <p>Click the button below to get the session token from Clerk.</p>
      <button 
        onClick={handleGetToken}
        className="px-4 py-2 font-bold text-white bg-blue-500 rounded hover:bg-blue-700"
      >
        Get Token
      </button>
      {token && (
        <div className="p-4 mt-4 bg-gray-100 rounded">
          <h4 className="font-semibold">Your JWT:</h4>
          <pre className="text-sm break-all whitespace-pre-wrap">{token}</pre>
        </div>
      )}
      {error && (
        <div className="p-4 mt-4 text-red-700 bg-red-100 rounded">
            <p>{error}</p>
        </div>
      )}
    </div>
  );
}
