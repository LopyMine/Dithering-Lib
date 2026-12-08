package net.lopymine.dl.utils;

//? if >= 26.3 {
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
//? } else {
/*import com.mojang.blaze3d.pipeline.RenderPipeline;
 *///? }

public interface BuilderCopyDithering {

	void ditheringLib$copyDithering(RenderPipeline.Builder builder);

}
