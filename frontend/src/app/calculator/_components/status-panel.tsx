type StatusPanelProps = {
	isDark: boolean;
	loading: boolean;
	error: string | null;
	fieldErrors: Record<string, string> | null;
};

export function StatusPanel({
	isDark,
	loading,
	error,
	fieldErrors,
}: StatusPanelProps) {
	if (!loading && !error && !fieldErrors) {
		return null;
	}

	return (
		<div
			className={`p-4 mt-6 rounded-xl border shadow-sm ${
				isDark ? "bg-gray-800 border-gray-600" : "bg-white border-gray-200"
			}`}
		>
			{loading && (
				<div className={`flex items-center gap-3 ${isDark ? "text-white" : "text-gray-900"}`}>
					<div className="w-5 h-5 border-2 border-cyan-500 border-t-transparent rounded-full animate-spin" />
					Calculating tariff with optimal duty selection...
				</div>
			)}
			{error && (
				<div className="flex items-center gap-2 text-red-500">
					<span className="text-xl">⚠️</span>
					{error}
				</div>
			)}
			{fieldErrors && (
				<div className="mt-2">
					<div className={`font-semibold ${isDark ? "text-red-300" : "text-red-700"}`}>
						Validation errors:
					</div>
					<ul className={`mt-2 pl-4 ${isDark ? "text-red-300" : "text-red-700"}`}>
						{Object.entries(fieldErrors).map(([field, msg]) => (
							<li key={field} className="mb-1">
								<strong>{field}</strong>: {msg}
							</li>
						))}
					</ul>
				</div>
			)}
		</div>
	);
}
