package com.example.modtemplate.platform.forge

//? if forge && legacy_forge {
/*import com.example.modtemplate.Constants
import com.example.modtemplate.ModPlatformInstance
import com.example.modtemplate.ModTemplate
import net.minecraftforge.fml.common.Mod
import net.minecraftforge.fml.common.Mod.EventHandler
import net.minecraftforge.fml.common.event.FMLInitializationEvent
import net.minecraftforge.fml.common.event.FMLServerStartedEvent
import net.minecraftforge.fml.common.event.FMLServerStartingEvent
import net.minecraftforge.fml.common.event.FMLServerStoppingEvent

@Mod(
	modid = Constants.MOD_ID,
	name = Constants.MOD_FRIENDLY_NAME,
	version = Constants.MOD_VERSION,
	acceptableRemoteVersions = "*"
)
class ForgeLegacyEntrypoint {
	private var platform: ForgeLegacyPlatform? = null

	@EventHandler
	fun init(event: FMLInitializationEvent) {
		val created = ForgeLegacyPlatform()
		platform = created
		ModPlatformInstance.setPlatform(created)
		ModPlatformInstance.onInitialize()
		if (event.getSide().isClient()) {
			ModPlatformInstance.onInitializeClient()
		}
	}

	@EventHandler
	fun onServerStarting(event: FMLServerStartingEvent) {
		platform?.setServer(event.getServer())
		event.registerServerCommand(ForgeLegacyCommand())
		ModTemplate.onServerStarting()
	}

	@EventHandler
	fun onServerStarted(event: FMLServerStartedEvent) {
		ModTemplate.onServerStarted()
	}

	@EventHandler
	fun onServerStopping(event: FMLServerStoppingEvent) {
		ModTemplate.onServerStopping()
		platform?.setServer(null)
	}
}
*///? }
