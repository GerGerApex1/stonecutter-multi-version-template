package com.example.modtemplate.platform.fabric;

//? if fabric {
import com.example.modtemplate.ModPlatformInstance;
import com.example.modtemplate.ModTemplate;
import com.example.modtemplate.platform.common.BrigadierCommand;
import net.fabricmc.api.ModInitializer;
//? if >=1.19 {
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
//? } else {
/*import net.fabricmc.fabric.api.command.v1.CommandRegistrationCallback;
*///? }
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

public class FabricEntrypoint implements ModInitializer {
	@Override
	public void onInitialize() {
		ModPlatformInstance.setPlatform(new FabricPlatform());
		ModPlatformInstance.onInitialize();
		FabricPlatform.initialize();

		//? if >=1.19 {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
			BrigadierCommand.register(dispatcher)
		);
		//? } else {
		/*CommandRegistrationCallback.EVENT.register((dispatcher, dedicated) ->
			BrigadierCommand.register(dispatcher)
		);
		*///? }

		ServerLifecycleEvents.SERVER_STARTING.register(server -> {
			BrigadierCommand.bindServer(server);
			ModTemplate.onServerStarting();
		});
		ServerLifecycleEvents.SERVER_STARTED.register(server -> ModTemplate.onServerStarted());
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> ModTemplate.onServerStopping());
	}
}
//? }
