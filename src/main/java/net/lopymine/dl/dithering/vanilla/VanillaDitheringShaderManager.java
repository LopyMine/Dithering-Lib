package net.lopymine.dl.dithering.vanilla;

//? if >= 26.3 {
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.pipeline.*;
import com.mojang.renderpearl.api.pipeline.RenderPipeline.Builder;
//? } else {
/*import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
 *///? }
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import net.lopymine.dl.DitheringLib;
import net.lopymine.dl.utils.BuilderCopyDithering;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

public class VanillaDitheringShaderManager {

	private static final Map<RenderPipeline, RenderPipeline> MAP = new IdentityHashMap<>();
	//? if >= 26.3
	private static final Map<CompiledRenderPipeline, @Nullable CompiledRenderPipeline> COMPILED_MAP = new IdentityHashMap<>();

	public static void createDitheringPipeline(RenderPipeline originalPipeline, Builder originalBuilder) {
		Builder builder = RenderPipeline.builder();
		((BuilderCopyDithering) builder).ditheringLib$copyDithering(originalBuilder);
		RenderPipeline createdPipeline = builder.build();
		RenderPipelines.register(createdPipeline);
		MAP.put(originalPipeline, createdPipeline);
	}

	@Nullable
	public static RenderPipeline getDitheringPipeline(RenderPipeline original) {
		return MAP.get(original);
	}

	//? if >= 26.3 {
	@Nullable
	public static CompiledRenderPipeline getDitheringPipeline(CompiledRenderPipeline original) {
		if (COMPILED_MAP.containsKey(original))
			return COMPILED_MAP.get(original);

		for (Map.Entry<RenderPipeline, RenderPipeline> entry : MAP.entrySet()) {
			if (RenderSystem.getCompiledPipelineNullable(entry.getKey()) == original) {
				CompiledRenderPipeline compiled = RenderSystem.getCompiledPipelineNullable(entry.getValue());
				COMPILED_MAP.put(original, compiled);
				return compiled;
			}
		}

		COMPILED_MAP.put(original, null);
		return null;
	}
	//? }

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

}
