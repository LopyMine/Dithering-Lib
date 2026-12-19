package net.lopymine.dl.mixin.render;

//? if >=26.2 {
import net.minecraft.client.renderer.feature.phase.FeatureRenderPhase;
import java.util.function.Consumer;
//?}
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import net.lopymine.dl.client.DitheringLibClient;
import net.lopymine.dl.debug.DitheringDebug;
import net.lopymine.dl.dithering.*;
import net.lopymine.dl.thing.RenderingMarker;
import net.lopymine.dl.utils.*;
import net.minecraft.client.renderer.*;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(SubmitNodeStorage.class)
public class SubmitNodeStorageMixin implements DitheringMarker {

	@Unique
	private static final int DITHERING_SLOTS = 1 << 16;

	@Unique
	private boolean ditheringStorage = false;

	@Unique
	@Nullable
	private SubmitNodeStorage ditheringLib$storage = null;

	@Unique
	private final Long2IntOpenHashMap ditheringLib$slots = new Long2IntOpenHashMap();

	@Inject(at = @At("RETURN"), method = "order(I)Lnet/minecraft/client/renderer/SubmitNodeCollection;", cancellable = true)
	private void swapOrderToDithering(int order, CallbackInfoReturnable<SubmitNodeCollection> cir) {
		if (!DitheringLibClient.isEnabled() || this.ditheringStorage) {
			return;
		}
		if (!RenderingMarker.DITHERING_ENABLED.get().isEnabled()) {
			return;
		}

		DitheringData data = DitheringData.CURRENT_DITHERING_DATA.get();
		SubmitNodeCollection submitNodeCollection = this.ditheringLib$getDitheringStorage().order(this.getDitheringOrder(order, data == null ? 0 : data.getSeed()));
		if (DitheringDebug.isActive()) {
			DitheringDebug.onSubmit(order, data == null ? 0 : data.getSeed(), submitNodeCollection, ((DitheringDataContainer) submitNodeCollection).ditheringLib$getData(), data);
		}
		((DitheringDataContainer) submitNodeCollection).ditheringLib$setData(data);
		cir.setReturnValue(submitNodeCollection);
	}

	//? if >=26.2 {
	@Inject(at = @At("HEAD"), method = "drainPhases")
	private void endFrameDitheringStorage(Consumer<FeatureRenderPhase<?>> consumer, CallbackInfo ci) {
		if (this.ditheringStorage || this.ditheringLib$storage == null) {
			return;
		}
		this.ditheringLib$storage.drainPhases(consumer);
		this.ditheringLib$slots.clear();
	}
	//?} else {
	/*@Inject(at = @At("HEAD"), method = "endFrame")
		private void endFrameDitheringStorage(CallbackInfo ci) {
			if (this.ditheringStorage || this.ditheringLib$storage == null) {
				return;
			}
			this.ditheringLib$storage.endFrame();
			this.ditheringLib$slots.clear();
		}

	@Inject(at = @At("HEAD"), method = "clear")
	private void clearDitheringStorage(CallbackInfo ci) {
		if (this.ditheringStorage || this.ditheringLib$storage == null) {
			return;
		}
		this.ditheringLib$storage.clear();
	}
	*///?}

	@Unique
	private int getDitheringOrder(int order, int seed) {
		if (seed == 0) {
			return order * DITHERING_SLOTS;
		}
		long key = ((long) order << 32) | (seed & 0xFFFFFFFFL);
		int slot = this.ditheringLib$slots.get(key);
		if (slot == 0) {
			slot = Math.min(this.ditheringLib$slots.size() + 1, DITHERING_SLOTS - 1);
			this.ditheringLib$slots.put(key, slot);
		}
		return order * DITHERING_SLOTS + slot;
	}

	@Override
	public void ditheringLib$setDithering(boolean bl) {
		this.ditheringStorage = bl;
	}

	@Override
	public boolean ditheringLib$isDithering() {
		return this.ditheringStorage;
	}

	@Override
	public SubmitNodeStorage ditheringLib$getDitheringStorage() {
		if (this.ditheringStorage) {
			return (SubmitNodeStorage) (Object) this;
		}
		if (this.ditheringLib$storage == null) {
			this.ditheringLib$storage = DitheringRenderManager.createDitheringStorage();
		}
		return this.ditheringLib$storage;
	}
}
