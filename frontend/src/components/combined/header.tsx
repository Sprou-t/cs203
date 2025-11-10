"use client";

import Link from "next/link";
import { useUser } from "@clerk/nextjs";
import { ThemeToggle } from "@/components/custom/theme-toggle";
import { ThemeAwareUserButton } from "@/components/custom/theme-aware-clerk";
import { NotificationBell } from "@/features/notifications/components/NotificationBell";
import { usePathname } from "next/navigation";
import { LineShadowText } from "@/components/ui/line-shadow-text";
import { useEffect, useState } from "react";
import { useRole } from "@/features/roles/hooks/useRole";
import {
	NavigationMenu,
	NavigationMenuContent,
	NavigationMenuItem,
	NavigationMenuLink,
	NavigationMenuList,
	NavigationMenuTrigger,
} from "@/components/ui/navigation-menu";
import { cn } from "@/lib/utils";

export function Header() {
	const { isSignedIn, isLoaded } = useUser();
	const pathname = usePathname();
	const [mounted, setMounted] = useState(false);
	const { isSuperAdmin, isAdmin } = useRole();

	useEffect(() => {
		setMounted(true);
	}, []);

	// Debug logging
	useEffect(() => {
		console.log("Header - isSignedIn:", isSignedIn);
		console.log("Header - isLoaded:", isLoaded);
	}, [isSignedIn, isLoaded]);

	// Prevent hydration mismatch
	if (!mounted) {
		return (
			<header className="sticky top-0 z-50 border-b bg-white dark:bg-gray-900 dark:border-gray-600 border-gray-200">
				<div className="container mx-auto flex h-16 items-center justify-between px-4 max-w-6xl">
					<Link href="/" className="text-xl font-bold text-cyan-500">
						TariffEase
					</Link>
					<div className="flex items-center space-x-4">
						<div className="w-10 h-10" /> {/* Theme toggle placeholder */}
						<div className="w-17 h-10" /> {/* User button placeholder */}
					</div>
				</div>
			</header>
		);
	}

	const isActiveLink = (path: string) => pathname === path;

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

				<NavigationMenu className="hidden md:flex" viewport={false}>
					<NavigationMenuList className="space-x-1">
						<NavigationMenuItem>
							<NavigationMenuLink asChild>
								<Link
									href="/calculator"
									className={cn(
										"transition-all duration-300 px-3 py-2 rounded-md text-sm font-medium",
										isActiveLink("/calculator")
											? "text-cyan-500 bg-cyan-500/10 font-semibold"
											: "text-gray-500 dark:text-gray-300 hover:text-cyan-500 dark:hover:text-cyan-400 hover:bg-gray-100 dark:hover:bg-gray-800",
									)}
								>
									Calculator
								</Link>
							</NavigationMenuLink>
						</NavigationMenuItem>
						<NavigationMenuItem>
							<NavigationMenuLink asChild>
								<Link
									href="/products"
									className={cn(
										"transition-all duration-300 px-3 py-2 rounded-md text-sm font-medium",
										isActiveLink("/products") ||
											pathname?.startsWith("/products/")
											? "text-cyan-500 bg-cyan-500/10 font-semibold"
											: "text-gray-500 dark:text-gray-300 hover:text-cyan-500 dark:hover:text-cyan-400 hover:bg-gray-100 dark:hover:bg-gray-800",
									)}
								>
									Products
								</Link>
							</NavigationMenuLink>
						</NavigationMenuItem>
						<NavigationMenuItem>
							<NavigationMenuLink asChild>
								<Link
									href="/dashboard"
									className={cn(
										"transition-all duration-300 px-3 py-2 rounded-md text-sm font-medium",
										isActiveLink("/dashboard")
											? "text-cyan-500 bg-cyan-500/10 font-semibold"
											: "text-gray-500 dark:text-gray-300 hover:text-cyan-500 dark:hover:text-cyan-400 hover:bg-gray-100 dark:hover:bg-gray-800",
									)}
								>
									Dashboard
								</Link>
							</NavigationMenuLink>
						</NavigationMenuItem>
						<NavigationMenuItem>
							<NavigationMenuLink asChild>
								<Link
									href="/newsroom"
									className={cn(
										"transition-all duration-300 px-3 py-2 rounded-md text-sm font-medium",
										isActiveLink("/newsroom") ||
											pathname?.startsWith("/newsroom/")
											? "text-cyan-500 bg-cyan-500/10 font-semibold"
											: "text-gray-500 dark:text-gray-300 hover:text-cyan-500 dark:hover:text-cyan-400 hover:bg-gray-100 dark:hover:bg-gray-800",
									)}
								>
									News
								</Link>
							</NavigationMenuLink>
						</NavigationMenuItem>
						{(isAdmin || isSuperAdmin) && (
							<NavigationMenuItem>
								<NavigationMenuTrigger
									className={cn(
										"bg-transparent transition-all duration-300 px-3 py-2 rounded-md text-sm font-medium h-auto border-0 shadow-none focus-visible:ring-0 focus-visible:outline-none",
										isActiveLink("/admin") ||
											isActiveLink("/superadmin/applications") ||
											isActiveLink("/superadmin/admins")
											? "text-cyan-500 bg-cyan-500/10 font-semibold data-[state=open]:bg-cyan-500/10 data-[state=open]:text-cyan-500"
											: "text-gray-500 dark:text-gray-300 hover:text-cyan-500 dark:hover:text-cyan-400 hover:bg-gray-100 dark:hover:bg-gray-800 data-[state=open]:bg-transparent data-[state=open]:text-gray-500 dark:data-[state=open]:text-gray-300",
									)}
								>
									Admin
								</NavigationMenuTrigger>
								<NavigationMenuContent>
									<ul className="grid w-[220px] gap-1 p-2">
										{isAdmin && (
											<li>
												<NavigationMenuLink asChild>
													<Link
														href="/admin"
														className={cn(
															"block select-none space-y-1 rounded-md p-3 leading-none no-underline outline-none transition-colors hover:bg-gray-100 dark:hover:bg-gray-800 hover:text-cyan-500 dark:hover:text-cyan-400 focus:bg-gray-100 dark:focus:bg-gray-800 focus:text-cyan-500 dark:focus:text-cyan-400",
															isActiveLink("/admin")
																? "bg-cyan-500/10 dark:bg-cyan-500/20 text-cyan-500 dark:text-cyan-400 font-semibold"
																: "text-gray-700 dark:text-gray-300",
														)}
													>
														<div className="text-sm font-medium leading-none">
															Admin Panel
														</div>
														<p className="line-clamp-2 text-xs leading-snug text-gray-500 dark:text-gray-400 mt-1">
															Manage tariff measures and settings
														</p>
													</Link>
												</NavigationMenuLink>
											</li>
										)}
										{isSuperAdmin && (
											<>
												<li>
													<NavigationMenuLink asChild>
														<Link
															href="/superadmin/applications"
															className={cn(
																"block select-none space-y-1 rounded-md p-3 leading-none no-underline outline-none transition-colors hover:bg-gray-100 dark:hover:bg-gray-800 hover:text-cyan-500 dark:hover:text-cyan-400 focus:bg-gray-100 dark:focus:bg-gray-800 focus:text-cyan-500 dark:focus:text-cyan-400",
																isActiveLink("/superadmin/applications")
																	? "bg-cyan-500/10 dark:bg-cyan-500/20 text-cyan-500 dark:text-cyan-400 font-semibold"
																	: "text-gray-700 dark:text-gray-300",
															)}
														>
															<div className="text-sm font-medium leading-none">
																Applications
															</div>
															<p className="line-clamp-2 text-xs leading-snug text-gray-500 dark:text-gray-400 mt-1">
																Review role applications
															</p>
														</Link>
													</NavigationMenuLink>
												</li>
												<li>
													<NavigationMenuLink asChild>
														<Link
															href="/superadmin/admins"
															className={cn(
																"block select-none space-y-1 rounded-md p-3 leading-none no-underline outline-none transition-colors hover:bg-gray-100 dark:hover:bg-gray-800 hover:text-cyan-500 dark:hover:text-cyan-400 focus:bg-gray-100 dark:focus:bg-gray-800 focus:text-cyan-500 dark:focus:text-cyan-400",
																isActiveLink("/superadmin/admins")
																	? "bg-cyan-500/10 dark:bg-cyan-500/20 text-cyan-500 dark:text-cyan-400 font-semibold"
																	: "text-gray-700 dark:text-gray-300",
															)}
														>
															<div className="text-sm font-medium leading-none">
																Manage Admins
															</div>
															<p className="line-clamp-2 text-xs leading-snug text-gray-500 dark:text-gray-400 mt-1">
																View and manage admin users
															</p>
														</Link>
													</NavigationMenuLink>
												</li>
											</>
										)}
									</ul>
								</NavigationMenuContent>
							</NavigationMenuItem>
						)}
					</NavigationMenuList>
				</NavigationMenu>

				<div className="flex items-center space-x-4">
					<ThemeToggle />
					{isLoaded ? (
						isSignedIn ? (
							<div className="flex items-center space-x-3">
								<NotificationBell />
								<ThemeAwareUserButton />
							</div>
						) : (
							<Link
								href="/sign-in"
								className="px-4 py-2 text-sm font-medium border rounded-md transition-all duration-300 border-gray-300 dark:border-gray-600 text-gray-500 dark:text-gray-300 hover:border-cyan-500 hover:text-cyan-500 dark:hover:text-cyan-400"
							>
								Sign In
							</Link>
						)
					) : (
						<div className="w-17 h-10" />
					)}
				</div>
			</div>
		</header>
	);
}
