import Link from "next/link";
import { History } from "lucide-react";

type PageHeaderProps = {
	isDark: boolean;
	title: string;
	subtitle: string;
	historyHref?: string;
};

export function PageHeader({
	isDark,
	title,
	subtitle,
	historyHref = "/calculator/history",
}: PageHeaderProps) {
	return (
		<div className="flex justify-between items-center mb-8">
			<div className="text-left">
				<h1 className="mb-2 text-4xl font-bold text-cyan-500">{title}</h1>
				<p className={`text-lg max-w-2xl ${isDark ? "text-gray-400" : "text-gray-500"}`}>
					{subtitle}
				</p>
			</div>
			<Link
				href={historyHref}
				className={`flex items-center gap-2 px-4 py-2 text-sm font-semibold rounded-lg transition-colors ${
					isDark ? "bg-gray-700 hover:bg-gray-600" : "bg-gray-200 hover:bg-gray-300"
				}`}
			>
				<History className="w-4 h-4" />
				View History
			</Link>
		</div>
	);
}
