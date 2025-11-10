import { auth } from "@clerk/nextjs/server";

export interface UserRoleInfo {
	isSignedIn: boolean;
	isAdmin: boolean;
	isSuperAdmin: boolean;
	role: string | null;
}

/**
 * Get user role information server-side from Clerk session claims
 */
export async function getUserRoleInfo(): Promise<UserRoleInfo> {
	const { userId, sessionClaims } = await auth();

	if (!userId) {
		return {
			isSignedIn: false,
			isAdmin: false,
			isSuperAdmin: false,
			role: null,
		};
	}

	// Get role from Clerk public metadata (stored in session claims)
	const publicMetadata = (sessionClaims as any)?.public_metadata || sessionClaims?.publicMetadata;
	const role = publicMetadata?.role || "USER";

	return {
		isSignedIn: true,
		isAdmin: role === "ADMIN" || role === "SUPERADMIN",
		isSuperAdmin: role === "SUPERADMIN",
		role,
	};
}

