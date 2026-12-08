package net.lopymine.dl.mixin.pipeline;

//? if >= 26.3 {
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.frontend.FrontendRenderPipeline;
//? } else {
/*import com.mojang.blaze3d.pipeline.RenderPipeline;
*///? }
import net.lopymine.dl.utils.IrisDitheringMarker;
import org.spongepowered.asm.mixin.*;

@Mixin({
	//? if >= 26.3 {
	FrontendRenderPipeline.class,
	//? } else {
	/*RenderPipeline.class,
	*///? }
})
public class RenderPipelineMixin implements IrisDitheringMarker {

	@Unique
	private boolean ditheringLib$bl;

	@Override
	public void ditheringLib$setDithering(boolean bl) {
		this.ditheringLib$bl = bl;
	}

	@Override
	public boolean ditheringLib$isDithering() {
		return this.ditheringLib$bl;
	}
}
