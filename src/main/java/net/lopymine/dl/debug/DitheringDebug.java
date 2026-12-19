package net.lopymine.dl.debug;

import java.util.*;
import lombok.*;
import net.lopymine.dl.DitheringLib;
import net.lopymine.dl.client.DitheringLibClient;
import net.lopymine.dl.dithering.DitheringData;
import net.lopymine.dl.thing.RenderingMarker;
import net.lopymine.mossylib.logger.MossyLogger;
import net.lopymine.mossylib.utils.CommandUtils;
import org.jetbrains.annotations.Nullable;

public class DitheringDebug {

	private static final MossyLogger LOGGER = DitheringLibClient.LOGGER.extend("Debug");
	private static final Set<String> REPORTED = new HashSet<>();
	private static final Deque<DitheringSource> MARKER_SOURCES = new ArrayDeque<>();
	private static final Map<Object, String> COLLECTION_KEYS = new IdentityHashMap<>();

	@Getter
	@Setter
	private static boolean enabled;
	private static boolean traceRequested;
	@Nullable
	private static DitheringTrace trace;
	private static int submitsSinceEnable;

	public static boolean isActive() {
		return enabled || trace != null;
	}

	public static void requestTrace() {
		traceRequested = true;
	}

	public static void onFrameStart() {
		if (!traceRequested) {
			return;
		}
		traceRequested = false;
		trace = new DitheringTrace();
	}

	public static void onFrameEnd() {
		RenderingMarker marker = RenderingMarker.DITHERING_ENABLED.get();
		if (marker.isEnabled()) {
			DitheringSource source = MARKER_SOURCES.peekLast();
			report("left_enabled:" + (source == null ? "unknown" : source.getOwnerName()),
					"""
					Dithering marker was left ENABLED at the end of the frame, it has been reset
					    enabled by: {}
					    never disabled: the end of the method that enabled it was not reached (cancelled by another mod or exception?)
					    submits redirected into dithering after it was enabled: {}""",
					source == null ? "unknown (debug mode was enabled in the middle of the frame)" : source, submitsSinceEnable);
			if (trace != null) {
				trace.add("marker LEFT ENABLED at the end of the frame by %s", source);
			}
			marker.reset();
		}
		MARKER_SOURCES.clear();
		COLLECTION_KEYS.clear();
		submitsSinceEnable = 0;

		if (trace != null) {
			DitheringTrace finished = trace;
			trace = null;
			finished.print(LOGGER);
			CommandUtils.sendMessage(DitheringLib.text("command.trace.finished", finished.getSubmits(), finished.getDraws()));
		}
	}

	public static void onPush(DitheringData data) {
		DitheringSource source = DitheringSource.capture();
		if (DitheringLib.MOD_ID.equals(source.owner())) {
			return;
		}
		data.setDebugSource(source);
	}

	public static void onMarker(boolean enabled, int depth) {
		if (enabled) {
			DitheringSource source = DitheringSource.capture();
			DitheringSource previous = MARKER_SOURCES.peekLast();
			if (depth > 0 && previous != null) {
				report("nesting:" + previous.getOwnerName() + "|" + source.getOwnerName(),
						"""
						Dithering marker enabled while already enabled (nesting)
						    first:  {}
						    second: {}""",
						previous, source);
			}
			MARKER_SOURCES.addLast(source);
			submitsSinceEnable = 0;
			if (trace != null) {
				trace.add("marker enable  (depth %d -> %d) by %s", depth, depth + 1, source);
			}
			return;
		}
		if (depth <= 0) {
			return;
		}
		DitheringSource source = MARKER_SOURCES.pollLast();
		if (trace != null) {
			trace.add("marker disable (depth %d -> %d) of %s", depth, depth - 1, source);
		}
	}

	public static void onSubmit(int order, int seed, Object collection, @Nullable DitheringData previous, @Nullable DitheringData data) {
		submitsSinceEnable++;
		DitheringSource marker = MARKER_SOURCES.peekLast();
		if (data == null) {
			report("no_data:" + (marker == null ? "unknown" : marker.getOwnerName()),
					"""
					Dithering marker enabled without own data push, geometry will be skipped or drawn with wrong data
					    marker enabled by: {}""",
					marker);
		} else {
			DitheringSource dataSource = data.getDebugSource();
			if (marker != null && dataSource != null && !marker.isSameOwner(dataSource)) {
				report("foreign_data:" + marker.getOwnerName() + "|" + dataSource.getOwnerName(),
						"""
						Dithering marker enabled without own data push, data of another source is used instead
						    marker enabled by: {}
						    data used instead: pushed by {}""",
						marker, dataSource);
			}
			if (previous != null && previous != data && (!isSameOwner(previous, data) || !isSameValues(previous, data))) {
				report("overwrite:" + getOwnerName(previous) + "|" + getOwnerName(data),
						"""
						Dithering collection data overwritten by another source (order={}, seed={}), the whole collection will be drawn with the new data
						    was: {} ({})
						    now: {} ({})""",
						order, seed, previous.getDebugSource(), describe(previous), data.getDebugSource(), describe(data));
			}
		}
		if (trace != null) {
			COLLECTION_KEYS.put(collection, "order=%d seed=%d".formatted(order, seed));
			trace.addSubmit("submit order=%d seed=%d by %s | %s | data pushed by %s", order, seed, marker, describe(data), data == null ? null : data.getDebugSource());
		}
	}

	public static void onDraw(Object collection, @Nullable DitheringData data) {
		if (trace == null) {
			return;
		}
		String key = COLLECTION_KEYS.getOrDefault(collection, "unknown collection");
		trace.addDraw("draw   %s -> %s | data pushed by %s", key, describe(data), data == null ? null : data.getDebugSource());
	}

	public static String describe(@Nullable DitheringData data) {
		if (data == null) {
			return "no data";
		}
		return "far=%.2f near=%.2f min=%.2f fixed=%.2f pixel=%.1f seed=%d distance=%s blend=%.2f pattern=%dx%d culling=%s".formatted(
				data.getFar(),
				data.getNear(),
				data.getMinValue(),
				data.getFixedValue(),
				data.getPixelSize(),
				data.getSeed(),
				data.getDistance() == null ? "-" : "%.2f".formatted(data.getDistance()),
				data.getDistanceBlend(),
				(int) data.getPatternSize(),
				(int) data.getPatternSize(),
				data.getCulling() == null ? "-" : data.getCulling()
		);
	}

	private static boolean isSameOwner(DitheringData a, DitheringData b) {
		DitheringSource source = a.getDebugSource();
		return source == null || source.isSameOwner(b.getDebugSource());
	}

	private static boolean isSameValues(DitheringData a, DitheringData b) {
		return describe(a).equals(describe(b));
	}

	private static String getOwnerName(DitheringData data) {
		DitheringSource source = data.getDebugSource();
		return source == null ? "unknown" : source.getOwnerName();
	}

	private static void report(String key, String message, Object... args) {
		if (!enabled || !REPORTED.add(key)) {
			return;
		}
		LOGGER.warn(message + "\n    (further identical reports are suppressed)", args);
	}

	public static void resetReports() {
		REPORTED.clear();
	}
}
