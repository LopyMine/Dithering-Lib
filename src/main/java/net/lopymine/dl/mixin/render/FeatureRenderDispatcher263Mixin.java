package net.lopymine.dl.mixin.render;

//? if >=26.3 {

import net.lopymine.dl.client.DitheringLibClient;
import net.lopymine.dl.dithering.DitheringData;
import net.lopymine.dl.dithering.vanilla.VanillaDitheringDataBuffer;
import net.lopymine.dl.utils.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.feature.FeatureFrameContext;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FeatureRenderDispatcher.class)
public abstract class FeatureRenderDispatcher263Mixin {
	@Inject(at = @At(value = "CONSTANT", args = "stringValue=finishPrepare"), method = "prepareFrameWithContext")
	private void pushData(FeatureFrameContext context, SubmitNodeStorage submitNodeStorage, CallbackInfoReturnable<FeatureRenderDispatcher.PreparedFrame> cir) {
		if (!DitheringLibClient.isEnabled()) {
			return;
		}

		for (SubmitNodeCollection collection : ((DitheringMarker) submitNodeStorage).ditheringLib$getDitheringStorage().getSubmitsPerOrder().values()) {
			DitheringData data = ((DitheringDataContainer) collection).ditheringLib$getData();
			if (data == null) {
				DitheringLibClient.LOGGER.error("Activated dithering rendering but data hasn't been pushed!", new Throwable());
				return;
			}

			data.push();
			VanillaDitheringDataBuffer.update(data);
		}
	}

}
//?}
