package com.example.modtemplate.platform.neoforge;

//? if neoforge {
/*import com.example.modtemplate.platform.Platform;
import java.nio.file.Path;
import net.minecraft.server.MinecraftServer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

public class NeoforgePlatform implements Platform {
	@Override
	public boolean isModLoaded(String modId) {
		return ModList.get().isLoaded(modId);
	}

	@Override
	public ModLoader getPlatformName() {
		return ModLoader.NEOFORGE;
	}

	@Override
	public boolean isDevelopmentEnvironment() {
		//$ neoforge_isDevelopmentEnvironment
		return !FMLLoader.isProduction();
	}

	@Override
	public boolean isClientEnvironment() {
		//$ neoforge_isClientEnvironment
		return FMLLoader.getDist().isClient();
	}

	@Override
	public Path getGameDirectory() {
		return FMLPaths.GAMEDIR.get();
	}

	@Override
	public Path getConfigDirectory() {
		return FMLPaths.CONFIGDIR.get();
	}

	@Override
	public int getServerPort() {
		MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
		return server != null ? server.getPort() : 25565;
	}

	@Override
	public String getLocalAddress() {
		MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
		return server != null ? server.getLocalIp() : "0.0.0.0";
	}
}
*///? }
