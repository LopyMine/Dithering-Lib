package net.lopymine.dl.dithering.vanilla;

import com.mojang.renderpearl.api.pipeline.*;
import com.mojang.renderpearl.api.pipeline.RenderPipeline.Snippet;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import net.lopymine.dl.DitheringLib;
import net.lopymine.dl.client.DitheringLibClient;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

public class VanillaDitheringShaderManager {

	private static final BindGroupLayout DITHERING_DATA_LAYOUT = BindGroupLayout.builder()
			.withUniform("DitheringLibData", UniformType.UNIFORM_BUFFER)
			.build();

	private static final Map<RenderPipeline, DitheringPipelines> MAP = new IdentityHashMap<>();

	public static void createDitheringPipeline(RenderPipeline originalPipeline, Snippet originalSnippet) {
		Identifier fragmentShader = originalPipeline.getShaders().get(ShaderType.FRAGMENT);
		if (fragmentShader == null) {
			return;
		}
		DitheringPipelines pipelines = new DitheringPipelines(originalPipeline, originalSnippet, createDitheringShaderId(fragmentShader));
		RenderPipelines.register(pipelines.get(originalPipeline.isCull()));
		MAP.put(originalPipeline, pipelines);
	}

	@Nullable
	public static RenderPipeline getDitheringPipeline(RenderPipeline original) {
		return getDitheringPipeline(original, null);
	}

	@Nullable
	public static RenderPipeline getDitheringPipeline(RenderPipeline original, @Nullable Boolean culling) {
		DitheringPipelines pipelines = MAP.get(original);
		if (pipelines == null) {
			return null;
		}
		return pipelines.get(culling == null ? original.isCull() : culling);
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
