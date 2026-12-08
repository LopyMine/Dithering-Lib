package net.lopymine.dl.api;

//? if >= 26.3 {
import com.mojang.renderpearl.api.pipeline.RenderPipeline.Builder;
//? } else {
/*import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
 *///? }
import net.lopymine.dl.mixin.pipeline.RenderPipelineBuilderAccessor;

public interface RenderPipelineBuilderConsumer {

	void accept(Builder ditheringBuilder, RenderPipelineBuilderAccessor accessor);

}
