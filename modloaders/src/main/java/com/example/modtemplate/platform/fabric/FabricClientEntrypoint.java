package com.example.modtemplate.platform.fabric;

//? if fabric && client_enabled {
import com.example.modtemplate.ModPlatformInstance;
import net.fabricmc.api.ClientModInitializer;

public class FabricClientEntrypoint implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		if (!ModPlatformInstance.isInitialized()) {
			ModPlatformInstance.setPlatform(new FabricPlatform());
			ModPlatformInstance.onInitialize();
		}
		ModPlatformInstance.onInitializeClient();
	}
}
//? }
