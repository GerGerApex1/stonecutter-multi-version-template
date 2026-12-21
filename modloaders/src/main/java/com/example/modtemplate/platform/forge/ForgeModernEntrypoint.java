//~ forge_imports_modern
package com.example.modtemplate.platform.forge;

//? if forge && !legacy_forge && <1.16 {
/*import com.example.modtemplate.Constants;
import com.example.modtemplate.ModPlatformInstance;
import com.example.modtemplate.ModTemplate;
import com.example.modtemplate.platform.common.BrigadierCommand;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.server.FMLServerStartedEvent;
import net.minecraftforge.fml.event.server.FMLServerStartingEvent;
import net.minecraftforge.fml.event.server.FMLServerStoppingEvent;

@Mod(Constants.MOD_ID)
public class ForgeModernEntrypoint {
	public ForgeModernEntrypoint() {
		ForgeModernPlatform platform = new ForgeModernPlatform();
		ModPlatformInstance.setPlatform(platform);
		ModPlatformInstance.onInitialize();
		if (platform.isClientEnvironment()) {
			ModPlatformInstance.onInitializeClient();
		}
		MinecraftForge.EVENT_BUS.register(this);
	}

	@SubscribeEvent
	public void serverStarting(FMLServerStartingEvent event) {
		BrigadierCommand.register(event.getCommandDispatcher());
		BrigadierCommand.bindServer(event.getServer());
		ModTemplate.onServerStarting();
	}

	@SubscribeEvent
	public void serverStarted(FMLServerStartedEvent event) {
		ModTemplate.onServerStarted();
	}

	@SubscribeEvent
	public void serverStopping(FMLServerStoppingEvent event) {
		ModTemplate.onServerStopping();
	}
}
*///? }

//? if forge && !legacy_forge && >=1.16 {
/*import com.example.modtemplate.Constants;
import com.example.modtemplate.ModPlatformInstance;
import com.example.modtemplate.ModTemplate;
import com.example.modtemplate.platform.common.BrigadierCommand;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
//$ fml_deobfuscated_subscribeevent
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
//$ fml_serverevents
import net.minecraftforge.event.server.*;

@Mod(Constants.MOD_ID)
public class ForgeModernEntrypoint {
	public ForgeModernEntrypoint() {
		ForgeModernPlatform platform = new ForgeModernPlatform();
		ModPlatformInstance.setPlatform(platform);
		ModPlatformInstance.onInitialize();
		if (platform.isClientEnvironment()) {
			ModPlatformInstance.onInitializeClient();
		}
		MinecraftForge.EVENT_BUS.register(this);
	}

	@SubscribeEvent
	public void registerCommands(RegisterCommandsEvent event) {
		BrigadierCommand.register(event.getDispatcher());
	}

	@SubscribeEvent
	public void serverStarting(ServerStartingEvent event) {
		BrigadierCommand.bindServer(event.getServer());
		ModTemplate.onServerStarting();
	}

	@SubscribeEvent
	public void serverStarted(ServerStartedEvent event) {
		ModTemplate.onServerStarted();
	}

	@SubscribeEvent
	public void serverStopping(ServerStoppingEvent event) {
		ModTemplate.onServerStopping();
	}
}
*///? }
