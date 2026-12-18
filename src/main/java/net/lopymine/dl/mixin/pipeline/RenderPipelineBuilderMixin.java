package net.lopymine.dl.mixin.pipeline;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.RenderPipeline.Builder;
import net.lopymine.dl.DitheringLib;
import net.lopymine.dl.dithering.DitheringRenderPipelineManager;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RenderPipeline.Builder.class)
public abstract class RenderPipelineBuilderMixin {

	@Shadow
	public abstract RenderPipeline.Snippet buildSnippet();

	@Inject(at = @At("RETURN"), method = "build")
	private void ditheringLib$saveSnippet(CallbackInfoReturnable<RenderPipeline> cir) {
		RenderPipeline pipeline = cir.getReturnValue();
		if (pipeline.getLocation().getNamespace().equals(DitheringLib.MOD_ID)) {
			return;
		}
		DitheringRenderPipelineManager.savePipelineSnippet(pipeline, this.buildSnippet());
	}
}
