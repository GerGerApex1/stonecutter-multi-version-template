package com.example.modtemplate.platform.fabric

//? if fabric && client_enabled {
import com.example.modtemplate.ModPlatformInstance
import net.fabricmc.api.ClientModInitializer

class FabricClientEntrypoint : ClientModInitializer {
	override fun onInitializeClient() {
		if (!ModPlatformInstance.isInitialized()) {
			ModPlatformInstance.setPlatform(FabricPlatform())
			ModPlatformInstance.onInitialize()
		}
		ModPlatformInstance.onInitializeClient()
	}
}
//? }
