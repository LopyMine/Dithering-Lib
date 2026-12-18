package net.lopymine.dl.dithering;

import lombok.*;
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
	@Nullable
	private Boolean culling = null;

	public void push() {
		CURRENT_DITHERING_DATA.set(this);
	}

}
