"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import {
	NavigationMenu,
	NavigationMenuContent,
	NavigationMenuItem,
	NavigationMenuLink,
	NavigationMenuList,
	NavigationMenuTrigger,
} from "@/components/ui/navigation-menu";
import { cn } from "@/lib/utils";
import type { UserRoleInfo } from "@/lib/server-auth";

interface HeaderNavProps {
	roleInfo: UserRoleInfo;
}

export function HeaderNav({ roleInfo }: HeaderNavProps) {
	const pathname = usePathname();
	const { isSuperAdmin, isAdmin } = roleInfo;

	const isActiveLink = (path: string) => pathname === path;

	return (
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
	);
}

