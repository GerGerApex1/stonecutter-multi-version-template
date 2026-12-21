//~ forge_imports_modern
package com.example.modtemplate.platform.forge;

//? if forge && !legacy_forge {
/*import com.example.modtemplate.platform.Platform;
import java.nio.file.Path;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.fml.loading.FMLPaths;
//$ fml_serverlifecyclehooks_1_18
import net.minecraftforge.server.ServerLifecycleHooks;

public class ForgeModernPlatform implements Platform {
	@Override
	public boolean isModLoaded(String modId) {
		//$ fml_deobfuscated_isModLoaded
		return ModList.get().isLoaded(modId);
	}

	@Override
	public boolean isDevelopmentEnvironment() {
		//$ fml_deobfuscated_isDevelopmentEnvironment
		return !FMLLoader.isProduction();
	}

	@Override
	public boolean isClientEnvironment() {
		return FMLEnvironment.dist == Dist.CLIENT;
	}

	@Override
	public Path getGameDirectory() {
		return FMLPaths.GAMEDIR.get();
	}

	@Override
	public ModLoader getPlatformName() {
		return ModLoader.FORGE;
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
