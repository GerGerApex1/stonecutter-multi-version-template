package com.example.modtemplate.platform.fabric

//? if fabric {
import com.example.modtemplate.ModPlatformInstance
import com.example.modtemplate.ModTemplate
import com.example.modtemplate.platform.common.BrigadierCommand
import net.fabricmc.api.ModInitializer
//? if >=1.19 {
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback
//? } else {
/*import net.fabricmc.fabric.api.command.v1.CommandRegistrationCallback
*///? }
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents

class FabricEntrypoint : ModInitializer {
	override fun onInitialize() {
		ModPlatformInstance.setPlatform(FabricPlatform())
		ModPlatformInstance.onInitialize()
		FabricPlatform.initialize()

		//? if >=1.19 {
		CommandRegistrationCallback.EVENT.register(CommandRegistrationCallback { dispatcher, _, _ ->
			BrigadierCommand.register(dispatcher)
		})
		//? } else {
		/*CommandRegistrationCallback.EVENT.register(CommandRegistrationCallback { dispatcher, _ ->
			BrigadierCommand.register(dispatcher)
		})
		*///? }

		ServerLifecycleEvents.SERVER_STARTING.register(ServerLifecycleEvents.ServerStarting { server ->
			BrigadierCommand.bindServer(server)
			ModTemplate.onServerStarting()
		})
		ServerLifecycleEvents.SERVER_STARTED.register(ServerLifecycleEvents.ServerStarted {
			ModTemplate.onServerStarted()
		})
		ServerLifecycleEvents.SERVER_STOPPING.register(ServerLifecycleEvents.ServerStopping {
			ModTemplate.onServerStopping()
		})
	}
}
//? }
