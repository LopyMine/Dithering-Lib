package net.lopymine.dl.thing;

import lombok.*;

@Setter
@Getter
public class RenderingMarker {

	public static final ThreadLocal<RenderingMarker> DITHERING_ENABLED = ThreadLocal.withInitial(RenderingMarker::new);
	public static final ThreadLocal<RenderingMarker> API_DITHERING_RENDERING = ThreadLocal.withInitial(RenderingMarker::new);
	public static final ThreadLocal<RenderingMarker> IRIS_DITHERING_PIPELINE = ThreadLocal.withInitial(RenderingMarker::new);

	private boolean enabled;

}
