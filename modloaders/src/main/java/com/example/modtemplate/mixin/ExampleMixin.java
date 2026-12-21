package com.example.modtemplate.mixin;

//? if >=1.16 && mixins_enabled {
import com.example.modtemplate.Constants;
import com.example.modtemplate.ModTemplate;
import com.example.modtemplate.config.ModConfig;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
public abstract class ExampleMixin {
	@Inject(method = "stopServer", at = @At("HEAD"))
	private void modtemplate$onStopServer(CallbackInfo ci) {
		ModConfig config = ModTemplate.getConfig();
		if (config != null && config.getDebug()) {
			Constants.LOG.debug("MinecraftServer#stopServer intercepted by ExampleMixin.");
		}
	}
}
//? }
