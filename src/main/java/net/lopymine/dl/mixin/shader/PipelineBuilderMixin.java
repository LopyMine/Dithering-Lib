package net.lopymine.dl.mixin.shader;

import com.llamalad7.mixinextras.injector.wrapoperation.*;
import com.mojang.renderpearl.api.pipeline.ShaderSource;
import com.mojang.renderpearl.api.pipeline.ShaderType;
import com.mojang.renderpearl.frontend.shaders.PipelineBuilder;
import net.lopymine.dl.client.DitheringLibClient;
import net.lopymine.dl.dithering.vanilla.*;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PipelineBuilder.class)
public class PipelineBuilderMixin {

	@WrapOperation(
			method = "loadShaderSource",
			at = @At(
					value = "INVOKE",
					target = "Lcom/mojang/renderpearl/api/pipeline/ShaderSource;getShader(Lnet/minecraft/resources/Identifier;Lcom/mojang/renderpearl/api/pipeline/ShaderType;)Ljava/lang/String;"
			)
	)
	private static String ditheringLib$injectDitheringSource(ShaderSource instance, Identifier id, ShaderType type, Operation<String> original) {
		Identifier base = VanillaDitheringShaderManager.getDitheringShaderId(id);
		if (!DitheringLibClient.isEnabled() || base == null) {
			return original.call(instance, id, type);
		}
		String baseSource = original.call(instance, base, type);
		return baseSource == null ? null : VanillaDitherShaderPatcher.patchFragmentShader(baseSource);
	}
}
