package net.lopymine.dl.dithering;

import lombok.*;
import net.lopymine.dl.debug.*;
import org.jetbrains.annotations.Nullable;

@Getter
@Setter
@SuppressWarnings("unused")
public class DitheringData {

	public static final ThreadLocal<DitheringData> CURRENT_DITHERING_DATA = ThreadLocal.withInitial(() -> null);

	private float far = 0.0F;
	private float near = 0.0F;
	private float minValue = 0.0F;
	private float fixedValue = 1.0F;
	private float pixelSize = 10.0F;
	private int seed = 0;
	@Nullable
	private Boolean culling = null;
	@Nullable
	private Float distance = null;
	private float distanceBlend = 0.0F;
	private boolean finePattern = false;
	@Nullable
	private DitheringSource debugSource = null;

	public void push() {
		if (DitheringDebug.isActive()) {
			DitheringDebug.onPush(this);
		}
		CURRENT_DITHERING_DATA.set(this);
	}

	public float getPatternRotation() {
		return this.finePattern ? this.getPatternHash() & 63 : this.getPatternHash() & 15;
	}

	public float getPatternOffsetX() {
		return this.finePattern ? (this.getPatternHash() >>> 6) & 7 : (this.getPatternHash() >>> 4) & 3;
	}

	public float getPatternOffsetY() {
		return this.finePattern ? (this.getPatternHash() >>> 9) & 7 : (this.getPatternHash() >>> 6) & 3;
	}

	public float getPatternSize() {
		return this.finePattern ? 8.0F : 4.0F;
	}

	private int getPatternHash() {
		if (this.seed == 0) {
			return 0;
		}
		int h = this.seed;
		h ^= h >>> 16;
		h *= 0x85EBCA6B;
		h ^= h >>> 13;
		h *= 0xC2B2AE35;
		h ^= h >>> 16;
		return h;
	}

}
