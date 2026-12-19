package net.lopymine.dl.mixin.render;

import net.lopymine.dl.debug.DitheringDebug;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftFrameMixin {

	@Inject(at = @At("HEAD"), method = "runTick")
	private void startDebugFrame(boolean advanceGameTime, CallbackInfo ci) {
		DitheringDebug.onFrameStart();
	}

	@Inject(at = @At("TAIL"), method = "runTick")
	private void endDebugFrame(boolean advanceGameTime, CallbackInfo ci) {
		DitheringDebug.onFrameEnd();
	}
}
