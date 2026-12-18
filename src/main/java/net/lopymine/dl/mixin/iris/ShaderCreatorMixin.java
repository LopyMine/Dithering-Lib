package net.lopymine.dl.mixin.iris;

import com.google.common.collect.ImmutableSet;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import java.util.function.Supplier;
import net.irisshaders.iris.gl.blending.*;
import net.irisshaders.iris.gl.state.*;
import net.irisshaders.iris.pipeline.*;
import net.irisshaders.iris.pipeline.programs.*;
import net.irisshaders.iris.pipeline.transform.Patch;
import net.irisshaders.iris.shaderpack.loading.ProgramId;
import net.irisshaders.iris.shaderpack.programs.ProgramSource;
import net.irisshaders.iris.uniforms.FrameUpdateNotifier;
import net.irisshaders.iris.uniforms.custom.CustomUniforms;
import net.lopymine.dl.client.DitheringLibClient;
import net.lopymine.dl.dithering.iris.IrisDitheringShaderManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ShaderCreator.class)
public class ShaderCreatorMixin {

	@Inject(method = "create", at = @At("RETURN"), cancellable = true)
	private static void ditheringLib$createDitheringCopy(
			WorldRenderingPipeline pipeline, String name, ShaderKey shaderKey, ProgramSource source, ProgramId programId,
			AlphaTest fallbackAlpha, VertexFormat vertexFormat, ShaderAttributeInputs inputs, FrameUpdateNotifier updateNotifier,
			IrisRenderingPipeline parent, Supplier<ImmutableSet<Integer>> flipped, FogMode fogMode, boolean isIntensity,
			boolean isFullbright, boolean isShadowPass, boolean isLines, CustomUniforms customUniforms, Patch patch,
			CallbackInfoReturnable<ShaderSupplier> cir
	) {
		if (!DitheringLibClient.isEnabled() || IrisDitheringShaderManager.creatingDitheringShader) {
			return;
		}
		if (!IrisDitheringShaderManager.isTargetShader(shaderKey)) {
			return;
		}

		Supplier<ExtendedShader> ditheringBuilder = () -> {
			try {
				return ShaderCreator.create(
						pipeline, IrisDitheringShaderManager.getDitheringName(name), shaderKey, source, programId, fallbackAlpha,
						vertexFormat, inputs, updateNotifier, parent, flipped, fogMode, isIntensity, isFullbright, isShadowPass,
						isLines, customUniforms, patch
				).shader().get();
			} catch (java.io.IOException e) {
				throw new RuntimeException(e);
			}
		};

		cir.setReturnValue(IrisDitheringShaderManager.wrapWithDithering(cir.getReturnValue(), ditheringBuilder));
	}

	@Inject(at = @At("RETURN"), method = "createFallback", cancellable = true)
	private static void ditheringLib$createDitheringCopy2(
			String name, ShaderKey shaderKey, AlphaTest alpha, VertexFormat vertexFormat, BlendModeOverride blendModeOverride,
			IrisRenderingPipeline parent, FogMode fogMode, boolean entityLighting, boolean isGlint, boolean isText,
			boolean intensityTex, boolean isFullbright,
			CallbackInfoReturnable<ShaderSupplier> cir
	) {
		if (!DitheringLibClient.isEnabled() || IrisDitheringShaderManager.creatingDitheringShader) {
			return;
		}
		if (!IrisDitheringShaderManager.isTargetShader(shaderKey)) {
			return;
		}

		Supplier<ExtendedShader> ditheringBuilder = () -> {
			try {
				return ShaderCreator.createFallback(
						IrisDitheringShaderManager.getDitheringName(name), shaderKey, alpha, vertexFormat, blendModeOverride,
						parent, fogMode, entityLighting, isGlint, isText, intensityTex, isFullbright
				).shader().get();
			} catch (java.io.IOException e) {
				throw new RuntimeException(e);
			}
		};

		cir.setReturnValue(IrisDitheringShaderManager.wrapWithDithering(cir.getReturnValue(), ditheringBuilder));
	}
}
