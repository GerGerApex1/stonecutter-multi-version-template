//~ forge_imports_modern
package com.example.modtemplate.platform.forge

//? if forge && !legacy_forge {
/*import com.example.modtemplate.platform.Platform
import java.nio.file.Path
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.fml.ModList
import net.minecraftforge.fml.loading.FMLEnvironment
import net.minecraftforge.fml.loading.FMLLoader
import net.minecraftforge.fml.loading.FMLPaths
//$ fml_serverlifecyclehooks_1_18
import net.minecraftforge.server.ServerLifecycleHooks

class ForgeModernPlatform : Platform {
	override fun isModLoaded(modId: String): Boolean {
		//$ fml_deobfuscated_isModLoaded
		return ModList.get().isLoaded(modId)
	}

	override fun isDevelopmentEnvironment(): Boolean {
		//$ fml_deobfuscated_isDevelopmentEnvironment
		return !FMLLoader.isProduction()
	}

	override fun isClientEnvironment(): Boolean = FMLEnvironment.dist == Dist.CLIENT

	override fun getGameDirectory(): Path = FMLPaths.GAMEDIR.get()

	override fun getPlatformName(): Platform.ModLoader = Platform.ModLoader.FORGE

	override fun getConfigDirectory(): Path = FMLPaths.CONFIGDIR.get()

	override fun getServerPort(): Int =
		ServerLifecycleHooks.getCurrentServer()?.getPort() ?: 25565

	override fun getLocalAddress(): String =
		ServerLifecycleHooks.getCurrentServer()?.getLocalIp() ?: "0.0.0.0"
}
*///? }
