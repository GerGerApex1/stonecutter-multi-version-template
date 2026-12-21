package com.example.modtemplate.platform.fabric;

//? if fabric {
import com.example.modtemplate.platform.Platform;
import java.nio.file.Path;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;

public class FabricPlatform implements Platform {
	private static volatile MinecraftServer server = null;

	public static void initialize() {
		ServerLifecycleEvents.SERVER_STARTING.register(srv -> FabricPlatform.server = srv);
		ServerLifecycleEvents.SERVER_STOPPED.register(srv -> FabricPlatform.server = null);
	}

	@Override
	public boolean isModLoaded(String modId) {
		return FabricLoader.getInstance().isModLoaded(modId);
	}

	@Override
	public ModLoader getPlatformName() {
		return ModLoader.FABRIC;
	}

	@Override
	public boolean isDevelopmentEnvironment() {
		return FabricLoader.getInstance().isDevelopmentEnvironment();
	}

	@Override
	public boolean isClientEnvironment() {
		return FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT;
	}

	@Override
	public Path getGameDirectory() {
		//? if ~1.16 {
		/*return FabricLoader.getInstance().getGameDirectory().toPath();
		*///? } else {
		return FabricLoader.getInstance().getGameDir();
		//? }
	}

	@Override
	public Path getConfigDirectory() {
		//? if ~1.16 {
		/*return FabricLoader.getInstance().getConfigDirectory().toPath();
		*///? } else {
		return FabricLoader.getInstance().getConfigDir();
		//? }
	}

	@Override
	public int getServerPort() {
		MinecraftServer current = server;
		return current != null ? current.getPort() : 25565;
	}

	@Override
	public String getLocalAddress() {
		MinecraftServer current = server;
		return current != null ? current.getLocalIp() : "0.0.0.0";
	}
}
//? }
