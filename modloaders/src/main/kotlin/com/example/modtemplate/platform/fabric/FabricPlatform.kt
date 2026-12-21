package com.example.modtemplate.platform.fabric

//? if fabric {
import com.example.modtemplate.platform.Platform
import java.nio.file.Path
import net.fabricmc.api.EnvType
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.server.MinecraftServer

class FabricPlatform : Platform {
	override fun isModLoaded(modId: String): Boolean =
		FabricLoader.getInstance().isModLoaded(modId)

	override fun getPlatformName(): Platform.ModLoader = Platform.ModLoader.FABRIC

	override fun isDevelopmentEnvironment(): Boolean =
		FabricLoader.getInstance().isDevelopmentEnvironment()

	override fun isClientEnvironment(): Boolean =
		FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT

	override fun getGameDirectory(): Path {
		//? if ~1.16 {
		/*return FabricLoader.getInstance().getGameDirectory().toPath()
		*///? } else {
		return FabricLoader.getInstance().getGameDir()
		//? }
	}

	override fun getConfigDirectory(): Path {
		//? if ~1.16 {
		/*return FabricLoader.getInstance().getConfigDirectory().toPath()
		*///? } else {
		return FabricLoader.getInstance().getConfigDir()
		//? }
	}

	override fun getServerPort(): Int = server?.getPort() ?: 25565

	override fun getLocalAddress(): String = server?.getLocalIp() ?: "0.0.0.0"

	companion object {
		@Volatile
		private var server: MinecraftServer? = null

		@JvmStatic
		fun initialize() {
			ServerLifecycleEvents.SERVER_STARTING.register(ServerLifecycleEvents.ServerStarting { srv -> server = srv })
			ServerLifecycleEvents.SERVER_STOPPED.register(ServerLifecycleEvents.ServerStopped { server = null })
		}
	}
}
//? }
