package com.example.modtemplate.platform.forge;

//? if forge && legacy_forge {
/*import com.example.modtemplate.Constants;
import com.example.modtemplate.ModPlatformInstance;
import com.example.modtemplate.ModTemplate;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartedEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppingEvent;

@Mod(modid = Constants.MOD_ID, name = Constants.MOD_FRIENDLY_NAME, version = Constants.MOD_VERSION, acceptableRemoteVersions = "*")
public class ForgeLegacyEntrypoint {
	private ForgeLegacyPlatform platform;

	@EventHandler
	public void init(FMLInitializationEvent event) {
		platform = new ForgeLegacyPlatform();
		ModPlatformInstance.setPlatform(platform);
		ModPlatformInstance.onInitialize();
		if (event.getSide().isClient()) {
			ModPlatformInstance.onInitializeClient();
		}
	}

	@EventHandler
	public void onServerStarting(FMLServerStartingEvent event) {
		if (platform != null) {
			platform.setServer(event.getServer());
		}
		event.registerServerCommand(new ForgeLegacyCommand());
		ModTemplate.onServerStarting();
	}

	@EventHandler
	public void onServerStarted(FMLServerStartedEvent event) {
		ModTemplate.onServerStarted();
	}

	@EventHandler
	public void onServerStopping(FMLServerStoppingEvent event) {
		ModTemplate.onServerStopping();
		if (platform != null) {
			platform.setServer(null);
		}
	}
}
*///? }
