package com.example.modtemplate.platform.neoforge;

//? if neoforge {
/*import com.example.modtemplate.Constants;
import com.example.modtemplate.ModPlatformInstance;
import com.example.modtemplate.ModTemplate;
import com.example.modtemplate.platform.common.BrigadierCommand;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

@Mod(Constants.MOD_ID)
public class NeoforgeEntrypoint {
	public NeoforgeEntrypoint() {
		NeoforgePlatform platform = new NeoforgePlatform();
		ModPlatformInstance.setPlatform(platform);
		ModPlatformInstance.onInitialize();
		if (platform.isClientEnvironment()) {
			ModPlatformInstance.onInitializeClient();
		}
		NeoForge.EVENT_BUS.addListener(NeoforgeEntrypoint::registerCommands);
		NeoForge.EVENT_BUS.addListener(NeoforgeEntrypoint::serverStarting);
		NeoForge.EVENT_BUS.addListener(NeoforgeEntrypoint::serverStarted);
		NeoForge.EVENT_BUS.addListener(NeoforgeEntrypoint::serverStopping);
	}

	private static void registerCommands(RegisterCommandsEvent event) {
		BrigadierCommand.register(event.getDispatcher());
	}

	private static void serverStarting(ServerStartingEvent event) {
		BrigadierCommand.bindServer(event.getServer());
		ModTemplate.onServerStarting();
	}

	private static void serverStarted(ServerStartedEvent event) {
		ModTemplate.onServerStarted();
	}

	private static void serverStopping(ServerStoppingEvent event) {
		ModTemplate.onServerStopping();
	}
}
*///? }
