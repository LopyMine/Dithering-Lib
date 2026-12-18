package net.lopymine.dl.mixin.render;

import net.lopymine.dl.dithering.vanilla.VanillaDitheringDataBuffer;
import net.minecraft.client.renderer.DynamicGpuData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DynamicGpuData.class)
public class DynamicGpuDataMixin {

	@Inject(at = @At("TAIL"), method = "reset")
	private void ditheringLib$resetDitheringData(CallbackInfo ci) {
		VanillaDitheringDataBuffer.endFrame();
	}
}
