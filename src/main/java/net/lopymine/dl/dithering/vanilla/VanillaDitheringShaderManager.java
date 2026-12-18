package net.lopymine.dl.dithering.vanilla;

import com.mojang.renderpearl.api.pipeline.*;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.RenderPipeline.Snippet;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import net.lopymine.dl.DitheringLib;
import net.lopymine.dl.client.DitheringLibClient;
import net.lopymine.dl.dithering.DitheringRenderPipelineManager;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

public class VanillaDitheringShaderManager {

	private static final BindGroupLayout DITHERING_DATA_LAYOUT = BindGroupLayout.builder()
			.withUniform("DitheringLibData", UniformType.UNIFORM_BUFFER)
			.build();

	private static final DitheringPipelines NONE = new DitheringPipelines(null, null, null);

	private static final Map<RenderPipeline, DitheringPipelines> MAP = new IdentityHashMap<>();

	@Nullable
	public static RenderPipeline getDitheringPipeline(RenderPipeline original) {
		return getDitheringPipeline(original, null);
	}

	@Nullable
	public static RenderPipeline getDitheringPipeline(RenderPipeline original, @Nullable Boolean culling) {
		DitheringPipelines pipelines = MAP.computeIfAbsent(original, VanillaDitheringShaderManager::createDitheringPipelines);
		if (pipelines == NONE) {
			return null;
		}
		return pipelines.get(culling == null ? original.isCull() : culling);
	}

	private static DitheringPipelines createDitheringPipelines(RenderPipeline original) {
		Snippet snippet = DitheringRenderPipelineManager.takePipelineSnippet(original);
		Identifier fragmentShader = original.getShaders().get(ShaderType.FRAGMENT);
		if (snippet == null || !VanillaDitheringTargets.isTarget(fragmentShader)) {
			return NONE;
		}
		return new DitheringPipelines(original, snippet, createDitheringShaderId(fragmentShader));
	}

	private static final Map<Identifier, Identifier> SHADER_IDS = new ConcurrentHashMap<>();

	public static Identifier createDitheringShaderId(Identifier base) {
		Identifier createdId = DitheringLib.id("dithering_lib/" + base.getNamespace() + "/" + base.getPath());
		SHADER_IDS.put(createdId, base);
		return createdId;
	}

	@Nullable
	public static Identifier getDitheringShaderId(Identifier syntheticId) {
		return SHADER_IDS.get(syntheticId);
	}

	private static class DitheringPipelines {

		private final RenderPipeline original;
		private final Snippet snippet;
		private final Identifier fragmentShader;
		@Nullable
		private RenderPipeline culled;
		@Nullable
		private RenderPipeline notCulled;

		private DitheringPipelines(RenderPipeline original, Snippet snippet, Identifier fragmentShader) {
			this.original       = original;
			this.snippet        = snippet;
			this.fragmentShader = fragmentShader;
		}

		private RenderPipeline get(boolean cull) {
			if (cull) {
				if (this.culled == null) {
					this.culled = this.create(true);
				}
				return this.culled;
			}
			if (this.notCulled == null) {
				this.notCulled = this.create(false);
			}
			return this.notCulled;
		}

		private RenderPipeline create(boolean cull) {
			Identifier id = this.original.getLocation();
			String suffix = cull == this.original.isCull() ? "dithering" : (cull ? "dithering_cull" : "dithering_no_cull");
			RenderPipeline pipeline = RenderPipeline.builder(this.snippet)
					.withLocation(DitheringLib.id("%s/%s/%s".formatted(id.getNamespace(), id.getPath(), suffix)))
					.withFragmentShader(this.fragmentShader)
					.withBindGroupLayout(DITHERING_DATA_LAYOUT)
					.withCull(cull)
					.build();
			DitheringLibClient.LOGGER.info("Copied RenderPipeline: \"{}\"", pipeline.getLocation());
			return pipeline;
		}
	}
}
