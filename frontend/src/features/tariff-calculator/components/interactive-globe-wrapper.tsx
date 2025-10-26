"use client";

import dynamic from 'next/dynamic';

const InteractiveGlobe = dynamic(
  () => import('./interactive-globe').then((mod) => ({ default: mod.InteractiveGlobe })),
  { 
    ssr: false,
    loading: () => (
      <div className="w-full h-[420px] flex items-center justify-center">
        <div className="flex flex-col items-center gap-3">
          <div className="animate-spin rounded-full h-10 w-10 border-4 border-transparent border-t-cyan-500"></div>
          <p className="text-sm text-gray-400">Loading globe...</p>
        </div>
      </div>
    )
  }
);

export default InteractiveGlobe;
