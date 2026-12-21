package com.example.modtemplate.platform.forge

//? if forge && legacy_forge {
/*import com.example.modtemplate.platform.Platform
import java.nio.file.Path
import net.minecraft.launchwrapper.Launch
import net.minecraft.server.MinecraftServer
import net.minecraftforge.fml.common.FMLCommonHandler
import net.minecraftforge.fml.common.Loader

class ForgeLegacyPlatform : Platform {
	@Volatile
	private var server: MinecraftServer? = null

	fun setServer(server: MinecraftServer?) {
		this.server = server
	}

	override fun isModLoaded(modId: String): Boolean = Loader.isModLoaded(modId)

	override fun isDevelopmentEnvironment(): Boolean {
		val deobf = Launch.blackboard?.get("fml.deobfuscatedEnvironment")
		return deobf == true
	}

	override fun isClientEnvironment(): Boolean = FMLCommonHandler.instance().getSide().isClient()

	override fun getPlatformName(): Platform.ModLoader = Platform.ModLoader.FORGE

	override fun getGameDirectory(): Path = Loader.instance().getConfigDir().getParentFile().toPath()

	override fun getConfigDirectory(): Path = Loader.instance().getConfigDir().toPath()

	override fun getServerPort(): Int = server?.getServerPort() ?: 25565

	override fun getLocalAddress(): String = server?.getServerHostname() ?: "0.0.0.0"
}
*///? }
