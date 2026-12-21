package com.example.modtemplate.platform.neoforge

//? if neoforge {
/*import com.example.modtemplate.platform.Platform
import java.nio.file.Path
import net.neoforged.fml.ModList
import net.neoforged.fml.loading.FMLLoader
import net.neoforged.fml.loading.FMLPaths
import net.neoforged.neoforge.server.ServerLifecycleHooks

class NeoforgePlatform : Platform {
	override fun isModLoaded(modId: String): Boolean = ModList.get().isLoaded(modId)

	override fun getPlatformName(): Platform.ModLoader = Platform.ModLoader.NEOFORGE

	override fun isDevelopmentEnvironment(): Boolean {
		//$ neoforge_isDevelopmentEnvironment
		return !FMLLoader.isProduction()
	}

	override fun isClientEnvironment(): Boolean {
		//$ neoforge_isClientEnvironment
		return FMLLoader.getDist().isClient
	}

	override fun getGameDirectory(): Path = FMLPaths.GAMEDIR.get()

	override fun getConfigDirectory(): Path = FMLPaths.CONFIGDIR.get()

	override fun getServerPort(): Int =
		ServerLifecycleHooks.getCurrentServer()?.getPort() ?: 25565

	override fun getLocalAddress(): String =
		ServerLifecycleHooks.getCurrentServer()?.getLocalIp() ?: "0.0.0.0"
}
*///? }
