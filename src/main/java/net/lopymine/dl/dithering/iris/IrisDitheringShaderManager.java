package net.lopymine.dl.dithering.iris;

//? if < 26.3
//import com.mojang.blaze3d.opengl.GlProgram;
import java.util.*;
import java.util.Map.Entry;
import java.util.function.Supplier;
import net.irisshaders.iris.pipeline.programs.*;
import net.irisshaders.iris.shaderpack.loading.ProgramId;
import net.lopymine.dl.api.DitheringLibAPI;
import net.lopymine.dl.client.DitheringLibClient;
import net.lopymine.dl.utils.*;

public class IrisDitheringShaderManager {

	public static volatile boolean creatingDitheringShader = false;

	private static final Map</*? if >= 26.3 {*/ExtendedShader/*? } else { *//*GlProgram*//*? }*/, /*? if >= 26.3 {*/ExtendedShader/*? } else { *//*GlProgram*//*? }*/> MAP = new IdentityHashMap<>();

	public static void register(/*? if >= 26.3 {*/ExtendedShader/*? } else { *//*GlProgram*//*? }*/ original, /*? if >= 26.3 {*/ExtendedShader/*? } else { *//*GlProgram*//*? }*/ dithering) {
		MAP.put(original, dithering);
		((ProgramContainer) original).ditheringLib$set(dithering);
	}

	@SuppressWarnings("BooleanMethodIsAlwaysInverted")
	public static boolean isTargetShader(ShaderKey key) {
		String name = key.getProgram().name().toLowerCase(Locale.ROOT);
		for (String target : DitheringLibAPI.getInstance().getIrisTargets()) {
			if (target.endsWith("*") && name.startsWith(target.substring(0, target.length() - 1))) {
				return true;
			}
			if (target.startsWith("*") && name.endsWith(target.substring(1))) {
				return true;
			}
			if (target.equals(name)) {
				return true;
			}
		}
		return false;
	}

	public static void clear() {
		for (Entry</*? if >= 26.3 {*/ExtendedShader/*? } else { *//*GlProgram*//*? }*/, /*? if >= 26.3 {*/ExtendedShader/*? } else { *//*GlProgram*//*? }*/> entry : MAP.entrySet()) {
			try {
				var original = entry.getKey();
				var dithering = entry.getValue();
				((ProgramContainer) original).ditheringLib$set(null);
				dithering.close();
			} catch (Exception ignored) { }
		}
		MAP.clear();
	}

	public static ShaderSupplier wrapWithDithering(ShaderSupplier original, Supplier</*? if >= 26.3 {*/ExtendedShader/*? } else { *//*GlProgram*//*? }*/> ditheringBuilder) {
		var originalSupplier = original.shader();

		Supplier</*? if >= 26.3 {*/ExtendedShader/*? } else { *//*GlProgram*//*? }*/> wrapped = () -> {
			var originalProgram = originalSupplier.get();
			creatingDitheringShader = true;

			//? if >=26.2 {
			Object id = original.key();
			//?} else {
			/*Object id = original.id();
			 *///?}

			try {
				var ditheringProgram = ditheringBuilder.get();
				if (ditheringProgram != null) {
					register(originalProgram, ditheringProgram);
					DitheringLibClient.LOGGER.info("Copied Iris GlProgram: \"{}\"", id);
				}
			} catch (Exception e) {
				DitheringLibClient.LOGGER.error("Failed to build dithering copy for shader \"{}\"", id, e);
			} finally {
				creatingDitheringShader = false;
			}
			return originalProgram;
		};

		return new ShaderSupplier(original.key(),
			//? if < 26.3
			//original.id(),
			wrapped);
	}
}
