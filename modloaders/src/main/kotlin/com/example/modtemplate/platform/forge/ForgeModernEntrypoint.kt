//~ forge_imports_modern
package com.example.modtemplate.platform.forge

//? if forge && !legacy_forge && <1.16 {
/*import com.example.modtemplate.Constants
import com.example.modtemplate.ModPlatformInstance
import com.example.modtemplate.ModTemplate
import com.example.modtemplate.platform.common.BrigadierCommand
import net.minecraftforge.common.MinecraftForge
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod
import net.minecraftforge.fml.event.server.FMLServerStartedEvent
import net.minecraftforge.fml.event.server.FMLServerStartingEvent
import net.minecraftforge.fml.event.server.FMLServerStoppingEvent

@Mod(Constants.MOD_ID)
class ForgeModernEntrypoint {
	init {
		val platform = ForgeModernPlatform()
		ModPlatformInstance.setPlatform(platform)
		ModPlatformInstance.onInitialize()
		if (platform.isClientEnvironment()) {
			ModPlatformInstance.onInitializeClient()
		}
		MinecraftForge.EVENT_BUS.register(this)
	}

	@SubscribeEvent
	fun serverStarting(event: FMLServerStartingEvent) {
		BrigadierCommand.register(event.getCommandDispatcher())
		BrigadierCommand.bindServer(event.getServer())
		ModTemplate.onServerStarting()
	}

	@SubscribeEvent
	fun serverStarted(event: FMLServerStartedEvent) {
		ModTemplate.onServerStarted()
	}

	@SubscribeEvent
	fun serverStopping(event: FMLServerStoppingEvent) {
		ModTemplate.onServerStopping()
	}
}
*///? }

//? if forge && !legacy_forge && >=1.16 {
/*import com.example.modtemplate.Constants
import com.example.modtemplate.ModPlatformInstance
import com.example.modtemplate.ModTemplate
import com.example.modtemplate.platform.common.BrigadierCommand
import net.minecraftforge.common.MinecraftForge
import net.minecraftforge.event.RegisterCommandsEvent
//$ fml_deobfuscated_subscribeevent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod
//$ fml_serverevents
import net.minecraftforge.event.server.*

@Mod(Constants.MOD_ID)
class ForgeModernEntrypoint {
	init {
		val platform = ForgeModernPlatform()
		ModPlatformInstance.setPlatform(platform)
		ModPlatformInstance.onInitialize()
		if (platform.isClientEnvironment()) {
			ModPlatformInstance.onInitializeClient()
		}
		MinecraftForge.EVENT_BUS.register(this)
	}

	@SubscribeEvent
	fun registerCommands(event: RegisterCommandsEvent) {
		BrigadierCommand.register(event.getDispatcher())
	}

	@SubscribeEvent
	fun serverStarting(event: ServerStartingEvent) {
		BrigadierCommand.bindServer(event.getServer())
		ModTemplate.onServerStarting()
	}

	@SubscribeEvent
	fun serverStarted(event: ServerStartedEvent) {
		ModTemplate.onServerStarted()
	}

	@SubscribeEvent
	fun serverStopping(event: ServerStoppingEvent) {
		ModTemplate.onServerStopping()
	}
}
*///? }
