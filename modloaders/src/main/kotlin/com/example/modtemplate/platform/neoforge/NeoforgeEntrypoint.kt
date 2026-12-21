package com.example.modtemplate.platform.neoforge

//? if neoforge {
/*import com.example.modtemplate.Constants
import com.example.modtemplate.ModPlatformInstance
import com.example.modtemplate.ModTemplate
import com.example.modtemplate.platform.common.BrigadierCommand
import java.util.function.Consumer
import net.neoforged.fml.common.Mod
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.RegisterCommandsEvent
import net.neoforged.neoforge.event.server.ServerStartedEvent
import net.neoforged.neoforge.event.server.ServerStartingEvent
import net.neoforged.neoforge.event.server.ServerStoppingEvent

@Mod(Constants.MOD_ID)
class NeoforgeEntrypoint {
	init {
		val platform = NeoforgePlatform()
		ModPlatformInstance.setPlatform(platform)
		ModPlatformInstance.onInitialize()
		if (platform.isClientEnvironment()) {
			ModPlatformInstance.onInitializeClient()
		}
		NeoForge.EVENT_BUS.addListener(RegisterCommandsEvent::class.java, Consumer { event ->
			BrigadierCommand.register(event.getDispatcher())
		})
		NeoForge.EVENT_BUS.addListener(ServerStartingEvent::class.java, Consumer { event ->
			BrigadierCommand.bindServer(event.getServer())
			ModTemplate.onServerStarting()
		})
		NeoForge.EVENT_BUS.addListener(ServerStartedEvent::class.java, Consumer {
			ModTemplate.onServerStarted()
		})
		NeoForge.EVENT_BUS.addListener(ServerStoppingEvent::class.java, Consumer {
			ModTemplate.onServerStopping()
		})
	}
}
*///? }
