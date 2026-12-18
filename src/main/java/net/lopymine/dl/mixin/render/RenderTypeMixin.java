package net.lopymine.dl.mixin.render;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import com.llamalad7.mixinextras.sugar.*;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.*;
import net.lopymine.dl.client.DitheringLibClient;
import net.lopymine.dl.compat.IrisAPI;
import net.lopymine.dl.dithering.DitheringData;
import net.lopymine.dl.dithering.vanilla.*;
import net.lopymine.dl.thing.RenderingMarker;
import net.minecraft.client.renderer.StagedVertexBuffer.ExecuteInfo;
import net.minecraft.client.renderer.rendertype.PreparedRenderType;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PreparedRenderType.class)
public class RenderTypeMixin {

	@WrapMethod(method = "draw")
	private void markIrisDitheringPipeline(ExecuteInfo info, RenderPass renderPass, RenderPipeline renderPipeline, Operation<Void> original) {
		if (!this.isDitheringRendering() || !IrisAPI.isShaderPackInUse()) {
			original.call(info, renderPass, renderPipeline);
			return;
		}
		RenderingMarker irisMarker = RenderingMarker.IRIS_DITHERING_PIPELINE.get();
		irisMarker.setEnabled(true);
		try {
			original.call(info, renderPass, renderPipeline);
		} finally {
			irisMarker.setEnabled(false);
		}
	}

	@WrapOperation(
			at = @At(
					value = "INVOKE",
					target = "Lcom/mojang/blaze3d/systems/RenderSystem;getCompiledPipeline(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;)Lcom/mojang/renderpearl/api/pipeline/CompiledRenderPipeline;"
			),
			method = "draw"
	)
	private CompiledRenderPipeline swapRenderPipeline(RenderPipeline pipeline, Operation<CompiledRenderPipeline> original, @Share("dithering") LocalBooleanRef dithering) {
		dithering.set(false);
		if (!this.isDitheringRendering()) {
			return original.call(pipeline);
		}
		if (RenderingMarker.IRIS_DITHERING_PIPELINE.get().isEnabled()) {
			dithering.set(true);
			return original.call(pipeline);
		}
		DitheringData data = DitheringData.CURRENT_DITHERING_DATA.get();
		RenderPipeline ditheringPipeline = VanillaDitheringShaderManager.getDitheringPipeline(pipeline, data == null ? null : data.getCulling());
		if (ditheringPipeline == null) {
			return original.call(pipeline);
		}
		dithering.set(true);
		return original.call(ditheringPipeline);
	}

	@Inject(
			at = @At(
					value = "INVOKE",
					target = "Lcom/mojang/renderpearl/api/commands/RenderPass;setUniform(Ljava/lang/String;Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;)V",
					shift = At.Shift.AFTER
			),
			method = "draw"
	)
	private void bindDitheringDataUniform(CallbackInfo ci, @Local(argsOnly = true) RenderPass pass, @Share("dithering") LocalBooleanRef dithering) {
		if (!dithering.get()) {
			return;
		}
		pass.setUniform("DitheringLibData", VanillaDitheringDataBuffer.getBuffer());
	}

	@Unique
	private boolean isDitheringRendering() {
		return DitheringLibClient.isEnabled() && RenderingMarker.API_DITHERING_RENDERING.get().isEnabled();
	}
}
