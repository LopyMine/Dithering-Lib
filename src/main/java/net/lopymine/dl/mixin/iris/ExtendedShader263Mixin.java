package net.lopymine.dl.mixin.iris;

//? if >= 26.3 {
import java.util.List;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import com.mojang.renderpearl.frontend.FrontendRenderPipeline;
import net.irisshaders.iris.pipeline.programs.ExtendedShader;
import net.lopymine.dl.client.DitheringLibClient;
import net.lopymine.dl.utils.IrisDitheringMarker;
import net.lopymine.dl.utils.ProgramContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ExtendedShader.class)
public abstract class ExtendedShader263Mixin {
    @Inject(method = "override(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lcom/mojang/renderpearl/frontend/FrontendRenderPipeline;Ljava/util/List;)Lcom/mojang/renderpearl/frontend/FrontendRenderPipeline;", at = @At("RETURN"), cancellable = true)
    private void ditheringLib$swapDithering(RenderPipeline source, FrontendRenderPipeline original, List<VertexFormat> vertexFormats, CallbackInfoReturnable<FrontendRenderPipeline> cir) {
        if (!DitheringLibClient.isEnabled()) {
            return;
        }
        IrisDitheringMarker thing = (IrisDitheringMarker) (Object) original;
        if (!thing.ditheringLib$isDithering()) {
            return;
        }
        ExtendedShader ditheringProgram = ((ProgramContainer) this).ditheringLib$get();
        if (ditheringProgram != null) {
            cir.setReturnValue(ditheringProgram.override(source, original));
        }
    }
}
//? }
