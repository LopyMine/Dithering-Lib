package net.lopymine.dl.mixin.iris;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.irisshaders.iris.pipeline.programs.*;
import net.lopymine.dl.client.DitheringLibClient;
import net.lopymine.dl.thing.RenderingMarker;
import net.lopymine.dl.utils.ExtendedShaderContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ShaderMap.class)
public class ShaderMapMixin {

	@ModifyReturnValue(method = "getShader", at = @At("RETURN"))
	private ExtendedShader ditheringLib$swapToDitheringShader(ExtendedShader shader) {
		if (shader == null || !DitheringLibClient.isEnabled()) {
			return shader;
		}
		if (!RenderingMarker.IRIS_DITHERING_PIPELINE.get().isEnabled()) {
			return shader;
		}
		ExtendedShader ditheringShader = ((ExtendedShaderContainer) shader).ditheringLib$get();
		return ditheringShader == null ? shader : ditheringShader;
	}
}
