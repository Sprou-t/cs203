"use client";

import { CalculationHistoryTable } from "@/components/history/calculation-history-table";

export default function HistoryPage() {
  return (
    <div className="min-h-screen transition-all duration-300 bg-white dark:bg-gray-900">
      <div className="container mx-auto px-4 py-8 max-w-6xl">
        <CalculationHistoryTable />
      </div>
    </div>
  );
}
