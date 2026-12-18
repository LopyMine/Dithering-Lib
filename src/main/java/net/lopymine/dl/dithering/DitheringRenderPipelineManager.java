package net.lopymine.dl.dithering;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.RenderPipeline.Snippet;
import java.util.*;
import org.jetbrains.annotations.Nullable;

public class DitheringRenderPipelineManager {

	private static final Map<RenderPipeline, Snippet> MAP = Collections.synchronizedMap(new IdentityHashMap<>());

	public static void savePipelineSnippet(RenderPipeline pipeline, Snippet snippet) {
		MAP.put(pipeline, snippet);
	}

	@Nullable
	public static Snippet takePipelineSnippet(RenderPipeline pipeline) {
		return MAP.remove(pipeline);
	}
}
