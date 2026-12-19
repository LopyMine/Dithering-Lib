package net.lopymine.dl.thing;

import lombok.Getter;
import net.lopymine.dl.debug.DitheringDebug;

@Getter
public class RenderingMarker {

	public static final ThreadLocal<RenderingMarker> DITHERING_ENABLED = ThreadLocal.withInitial(() -> new RenderingMarker(true));
	public static final ThreadLocal<RenderingMarker> API_DITHERING_RENDERING = ThreadLocal.withInitial(() -> new RenderingMarker(false));
	public static final ThreadLocal<RenderingMarker> IRIS_DITHERING_PIPELINE = ThreadLocal.withInitial(RenderingMarker::new);

	private final boolean nested;
	private int depth;

	public RenderingMarker() {
		this(false);
	}

	private RenderingMarker(boolean nested) {
		this.nested = nested;
	}

	public void setEnabled(boolean enabled) {
		if (!this.nested) {
			this.depth = enabled ? 1 : 0;
			return;
		}
		if (DitheringDebug.isActive()) {
			DitheringDebug.onMarker(enabled, this.depth);
		}
		if (enabled) {
			this.depth++;
		} else if (this.depth > 0) {
			this.depth--;
		}
	}

	public boolean isEnabled() {
		return this.depth > 0;
	}

	public void reset() {
		this.depth = 0;
	}
}
