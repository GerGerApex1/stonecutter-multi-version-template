package com.example.modtemplate.platform.forge;

//? if forge && legacy_forge {
/*import com.example.modtemplate.platform.Platform;
import java.nio.file.Path;
import net.minecraft.launchwrapper.Launch;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Loader;

public class ForgeLegacyPlatform implements Platform {
	private volatile MinecraftServer server;

	public void setServer(MinecraftServer server) {
		this.server = server;
	}

	@Override
	public boolean isModLoaded(String modId) {
		return Loader.isModLoaded(modId);
	}

	@Override
	public boolean isDevelopmentEnvironment() {
		Object deobf = Launch.blackboard != null ? Launch.blackboard.get("fml.deobfuscatedEnvironment") : null;
		return Boolean.TRUE.equals(deobf);
	}

	@Override
	public boolean isClientEnvironment() {
		return FMLCommonHandler.instance().getSide().isClient();
	}

	@Override
	public ModLoader getPlatformName() {
		return ModLoader.FORGE;
	}

	@Override
	public Path getGameDirectory() {
		return Loader.instance().getConfigDir().getParentFile().toPath();
	}

	@Override
	public Path getConfigDirectory() {
		return Loader.instance().getConfigDir().toPath();
	}

	@Override
	public int getServerPort() {
		MinecraftServer current = this.server;
		return current != null ? current.getServerPort() : 25565;
	}

	@Override
	public String getLocalAddress() {
		MinecraftServer current = this.server;
		return current != null ? current.getServerHostname() : "0.0.0.0";
	}
}
*///? }
