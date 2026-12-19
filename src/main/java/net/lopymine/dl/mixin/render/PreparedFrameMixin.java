package net.lopymine.dl.mixin.render;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import com.mojang.renderpearl.api.commands.RenderPass;
import it.unimi.dsi.fastutil.ints.Int2ObjectAVLTreeMap;
import java.util.Iterator;
import java.util.function.BooleanSupplier;
import net.lopymine.dl.client.DitheringLibClient;
import net.lopymine.dl.debug.DitheringDebug;
import net.lopymine.dl.dithering.DitheringData;
import net.lopymine.dl.dithering.vanilla.VanillaDitheringDataBuffer;
import net.lopymine.dl.thing.RenderingMarker;
import net.lopymine.dl.utils.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher.PreparedFrame;
import net.minecraft.client.renderer.feature.phase.TranslucentFeatureRenderPhase;
import net.minecraft.client.renderer.oit.OitStage;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PreparedFrame.class)
public abstract class PreparedFrameMixin {

	@Shadow
	private @Nullable SubmitNodeStorage submitNodeStorage;

	@Shadow
	public abstract void executeSolid(RenderPass renderPass);

	@Shadow
	public abstract void executeTranslucent(RenderPass renderPass);

	@Shadow
	public abstract void executeWaterMask(RenderPass renderPass);

	@Shadow
	public abstract void executeOit(OitStage stage, RenderPass renderPass);

	@Shadow
	public abstract void executeOutline(RenderPass renderPass);

	@Shadow
	public abstract void executeTranslucentAfterTerrain(RenderPass renderPass);

	@Shadow
	public abstract void executeSeeThrough(RenderPass renderPass);

	@Shadow
	public abstract void executeAlwaysOnTop(RenderPass renderPass);

	@Shadow
	public abstract boolean hasAnyOutline();

	@Shadow
	public abstract boolean hasAnyWaterMask();

	@Shadow
	public abstract boolean hasAnySeeThrough();

	@Unique
	private boolean executingDithering;

	@WrapOperation(
			at = @At(
					value = "INVOKE",
					target = "Ljava/util/Iterator;next()Ljava/lang/Object;"
			),
			method = {
					"executeSolid",
					"executeTranslucent",
					"executeWaterMask",
					"executeOit",
					"executeOutline",
					"executeTranslucentAfterTerrain",
					"executeAlwaysOnTop"
			}
	)
	private Object pushData(Iterator<?> instance, Operation<Object> original) {
		if (!this.executingDithering) {
			return original.call(instance);
		}

		SubmitNodeCollection collection = (SubmitNodeCollection) original.call(instance);
		DitheringData data = ((DitheringDataContainer) collection).ditheringLib$getData();
		if (DitheringDebug.isActive()) {
			DitheringDebug.onDraw(collection, data);
		}
		if (data == null) {
			DitheringLibClient.LOGGER.error("Activated dithering rendering but data hasn't been pushed!", new Throwable());
			return collection;
		}

		data.push();
		VanillaDitheringDataBuffer.update(data);

		return collection;
	}

	@Inject(at = @At("TAIL"), method = "executeSolid")
	private void executeSolidAgainButDithering(RenderPass renderPass, CallbackInfo ci) {
		this.executeDithering(() -> this.executeSolid(renderPass));
	}

	@Inject(at = @At("TAIL"), method = "executeTranslucent")
	private void executeTranslucentAgainButDithering(RenderPass renderPass, CallbackInfo ci) {
		this.executeDithering(() -> this.executeTranslucent(renderPass));
	}

	@Inject(at = @At("TAIL"), method = "executeWaterMask")
	private void executeWaterMaskAgainButDithering(RenderPass renderPass, CallbackInfo ci) {
		this.executeDithering(() -> this.executeWaterMask(renderPass));
	}

	@Inject(at = @At("TAIL"), method = "executeOit")
	private void executeOitAgainButDithering(OitStage stage, RenderPass renderPass, CallbackInfo ci) {
		this.executeDithering(() -> this.executeOit(stage, renderPass));
	}

	@Inject(at = @At("TAIL"), method = "executeOutline")
	private void executeOutlineAgainButDithering(RenderPass renderPass, CallbackInfo ci) {
		this.executeDithering(() -> this.executeOutline(renderPass));
	}

	@Inject(at = @At("TAIL"), method = "executeTranslucentAfterTerrain")
	private void executeTranslucentAfterTerrainAgainButDithering(RenderPass renderPass, CallbackInfo ci) {
		this.executeDithering(() -> this.executeTranslucentAfterTerrain(renderPass));
	}

	@Inject(at = @At("TAIL"), method = "executeSeeThrough")
	private void executeSeeThroughAgainButDithering(RenderPass renderPass, CallbackInfo ci) {
		this.executeDithering(() -> this.executeSeeThrough(renderPass));
	}

	@Inject(at = @At("TAIL"), method = "executeAlwaysOnTop")
	private void executeAlwaysOnTopAgainButDithering(RenderPass renderPass, CallbackInfo ci) {
		this.executeDithering(() -> this.executeAlwaysOnTop(renderPass));
	}

	@ModifyReturnValue(at = @At("RETURN"), method = "hasAnyOutline")
	private boolean hasAnyDitheringOutline(boolean original) {
		return original || this.checkDithering(this::hasAnyOutline);
	}

	@ModifyReturnValue(at = @At("RETURN"), method = "hasAnyWaterMask")
	private boolean hasAnyDitheringWaterMask(boolean original) {
		return original || this.checkDithering(this::hasAnyWaterMask);
	}

	@ModifyReturnValue(at = @At("RETURN"), method = "hasAnySeeThrough")
	private boolean hasAnyDitheringSeeThrough(boolean original) {
		return original || this.checkDithering(this::hasAnySeeThrough);
	}

	@Unique
	private void executeDithering(Runnable runnable) {
		if (!this.canExecuteDithering()) {
			return;
		}

		RenderingMarker.API_DITHERING_RENDERING.get().setEnabled(true);
		this.executingDithering = true;
		try {
			runnable.run();
		} finally {
			this.executingDithering = false;
			RenderingMarker.API_DITHERING_RENDERING.get().setEnabled(false);
		}
	}

	@Unique
	private boolean checkDithering(BooleanSupplier supplier) {
		if (!this.canExecuteDithering()) {
			return false;
		}

		this.executingDithering = true;
		try {
			return supplier.getAsBoolean();
		} finally {
			this.executingDithering = false;
		}
	}

	@Unique
	private boolean canExecuteDithering() {
		return DitheringLibClient.isEnabled() && !this.executingDithering && this.submitNodeStorage != null;
	}

	@WrapOperation(
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/renderer/SubmitNodeStorage;getSubmitsPerOrder()Lit/unimi/dsi/fastutil/ints/Int2ObjectAVLTreeMap;"
			),
			method = {
					"executeSolid",
					"executeTranslucent",
					"executeWaterMask",
					"executeOit",
					"executeOutline",
					"executeTranslucentAfterTerrain",
					"executeAlwaysOnTop",
					"hasAnyOutline",
					"hasAnyWaterMask"
			}
	)
	private Int2ObjectAVLTreeMap<SubmitNodeCollection> swapToDitheringSubmits(SubmitNodeStorage instance, Operation<Int2ObjectAVLTreeMap<SubmitNodeCollection>> original) {
		if (!this.executingDithering) {
			return original.call(instance);
		}
		return original.call(((DitheringMarker) instance).ditheringLib$getDitheringStorage());
	}

	@WrapOperation(
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/renderer/SubmitNodeStorage;seeThrough()Lnet/minecraft/client/renderer/feature/phase/TranslucentFeatureRenderPhase;"
			),
			method = {
					"executeSeeThrough",
					"hasAnySeeThrough"
			}
	)
	private TranslucentFeatureRenderPhase swapToDitheringSeeThrough(SubmitNodeStorage instance, Operation<TranslucentFeatureRenderPhase> original) {
		if (!this.executingDithering) {
			return original.call(instance);
		}
		return original.call(((DitheringMarker) instance).ditheringLib$getDitheringStorage());
	}

}
