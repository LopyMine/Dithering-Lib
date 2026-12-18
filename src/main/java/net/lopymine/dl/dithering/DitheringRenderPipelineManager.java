package net.lopymine.dl.dithering;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.RenderPipeline.Snippet;
import com.mojang.renderpearl.api.pipeline.ShaderType;
import java.util.*;
import java.util.Map.Entry;
import net.lopymine.dl.dithering.vanilla.*;

public class DitheringRenderPipelineManager {

	private static final Map<RenderPipeline, Snippet> MAP = new HashMap<>();

	public static void savePipelineSnippet(RenderPipeline pipeline, Snippet snippet) {
		MAP.put(pipeline, snippet);
	}

	public static void registerAndClear() {
		for (Entry<RenderPipeline, Snippet> entry : MAP.entrySet()) {
			RenderPipeline pipeline = entry.getKey();
			if (VanillaDitheringTargets.isTarget(pipeline.getShaders().get(ShaderType.FRAGMENT))) {
				VanillaDitheringShaderManager.createDitheringPipeline(pipeline, entry.getValue());
			}
		}
		MAP.clear();
	}
}
