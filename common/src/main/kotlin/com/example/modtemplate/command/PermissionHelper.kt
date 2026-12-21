package com.example.modtemplate.command

import java.util.UUID

object PermissionHelper {
	/**
	 * Checks LuckPerms via reflection if present on the server.
	 */
	@JvmStatic
	fun checkLuckPerms(playerUuid: UUID?, node: String?): Boolean? {
		if (playerUuid == null || node == null) return null
		return try {
			val providerClass = Class.forName("net.luckperms.api.LuckPermsProvider")
			val luckPerms = providerClass.getMethod("get").invoke(null)
			val userManager = luckPerms.javaClass.getMethod("getUserManager").invoke(luckPerms)
			val user = userManager.javaClass.getMethod("getUser", UUID::class.java).invoke(userManager, playerUuid)
				?: return null
			val cachedData = user.javaClass.getMethod("getCachedData").invoke(user)
			val permissionData = cachedData.javaClass.getMethod("getPermissionData").invoke(cachedData)
			val tristate = permissionData.javaClass.getMethod("checkPermission", String::class.java).invoke(permissionData, node)
			when {
				tristate == null -> null
				tristate.toString().equals("TRUE", ignoreCase = true) -> true
				tristate.toString().equals("FALSE", ignoreCase = true) -> false
				else -> null
			}
		} catch (_: Throwable) {
			// LuckPerms not installed or not loaded
			null
		}
	}

	/**
	 * Checks Fabric Permissions API (me.lucko.fabric.api.permissions.v0.Permissions) via reflection if present.
	 */
	@JvmStatic
	fun checkFabricPermissionsApi(sourceOrEntity: Any?, node: String?, defaultOpLevel: Int): Boolean? {
		if (sourceOrEntity == null || node == null) return null
		return try {
			val permissionsClass = Class.forName("me.lucko.fabric.api.permissions.v0.Permissions")
			for (method in permissionsClass.methods) {
				if (method.name == "check" && method.parameterCount == 3) {
					val params = method.parameterTypes
					if (params[0].isAssignableFrom(sourceOrEntity.javaClass)
						&& params[1] == String::class.java
						&& params[2] == Int::class.javaPrimitiveType
					) {
						val res = method.invoke(null, sourceOrEntity, node, defaultOpLevel)
						if (res is Boolean) return res
					}
				}
			}
			null
		} catch (_: Throwable) {
			// fabric-permissions-api not present
			null
		}
	}
}
