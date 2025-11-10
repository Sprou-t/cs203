import Link from "next/link";
import { LineShadowText } from "@/components/ui/line-shadow-text";
import { HeaderNav } from "./header-nav";
import { HeaderActions } from "./header-actions";
import { getUserRoleInfo } from "@/lib/server-auth";

export async function Header() {
	const roleInfo = await getUserRoleInfo();

	return (
		<header
			suppressHydrationWarning
			className="sticky top-0 z-50 border-b transition-all duration-300 bg-white dark:bg-gray-900 border-gray-200 dark:border-gray-600"
		>
			<div className="container mx-auto flex h-16 items-center justify-between px-4 max-w-6xl">
				<Link
					href="/"
					className="text-xl font-bold text-cyan-500 hover:text-cyan-400 transition-colors"
				>
					Tariff
					<LineShadowText
						className="italic"
						shadowColor="#06b6d4"
						darkShadowColor="#0891b2"
					>
						Ease
					</LineShadowText>
				</Link>

				<HeaderNav roleInfo={roleInfo} />

				<HeaderActions />
			</div>
		</header>
	);
}
