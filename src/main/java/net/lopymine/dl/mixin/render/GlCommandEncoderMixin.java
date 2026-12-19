package net.lopymine.dl.mixin.render;

import com.llamalad7.mixinextras.injector.wrapoperation.*;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.lopymine.dl.DitheringLib;
import net.lopymine.dl.client.DitheringLibClient;
import net.lopymine.dl.dithering.DitheringData;
import net.lopymine.dl.thing.RenderingMarker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "com.mojang.blaze3d.opengl.GlCommandEncoder")
public class GlCommandEncoderMixin {

	@WrapOperation(at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/pipeline/RenderPipeline;isCull()Z"), method = "applyPipelineState")
	private boolean ditheringLib$overrideCulling(RenderPipeline instance, Operation<Boolean> original) {
		if (!DitheringLibClient.isEnabled() || !RenderingMarker.API_DITHERING_RENDERING.get().isEnabled()) {
			return original.call(instance);
		}
		if (!instance.getLocation().getNamespace().equals(DitheringLib.MOD_ID)) {
			return original.call(instance);
		}
		DitheringData data = DitheringData.CURRENT_DITHERING_DATA.get();
		if (data == null || data.getCulling() == null) {
			return original.call(instance);
		}
		return data.getCulling();
	}
}
