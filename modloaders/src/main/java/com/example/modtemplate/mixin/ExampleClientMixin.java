package com.example.modtemplate.mixin;

//? if >=1.16 && mixins_enabled && client_enabled {
import com.example.modtemplate.Constants;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class ExampleClientMixin {
	@Inject(method = "run", at = @At("HEAD"))
	private void modtemplate$onClientRun(CallbackInfo ci) {
		Constants.LOG.debug("Minecraft#run intercepted by ExampleClientMixin.");
	}
}
//? }
