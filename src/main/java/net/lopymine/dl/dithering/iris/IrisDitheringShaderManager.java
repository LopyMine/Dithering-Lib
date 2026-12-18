package net.lopymine.dl.dithering.iris;

import java.util.*;
import java.util.Map.Entry;
import java.util.function.Supplier;
import net.irisshaders.iris.pipeline.programs.*;
import net.lopymine.dl.api.DitheringLibAPI;
import net.lopymine.dl.client.DitheringLibClient;
import net.lopymine.dl.utils.*;

public class IrisDitheringShaderManager {

	public static volatile boolean creatingDitheringShader = false;

	private static final Map<ExtendedShader, ExtendedShader> MAP = new IdentityHashMap<>();

	public static void register(ExtendedShader original, ExtendedShader dithering) {
		MAP.put(original, dithering);
		((ExtendedShaderContainer) original).ditheringLib$set(dithering);
	}

	public static String getDitheringName(String name) {
		return name + "_dithering";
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
		for (Entry<ExtendedShader, ExtendedShader> entry : MAP.entrySet()) {
			try {
				((ExtendedShaderContainer) entry.getKey()).ditheringLib$set(null);
				entry.getValue().close();
			} catch (Exception ignored) { }
		}
		MAP.clear();
	}

	public static ShaderSupplier wrapWithDithering(ShaderSupplier original, Supplier<ExtendedShader> ditheringBuilder) {
		Supplier<ExtendedShader> originalSupplier = original.shader();

		Supplier<ExtendedShader> wrapped = () -> {
			ExtendedShader originalShader = originalSupplier.get();
			creatingDitheringShader = true;
			ShaderKey id = original.key();
			try {
				ExtendedShader ditheringShader = ditheringBuilder.get();
				if (ditheringShader != null) {
					register(originalShader, ditheringShader);
					DitheringLibClient.LOGGER.info("Copied Iris ExtendedShader: \"{}\"", id);
				}
			} catch (Exception e) {
				DitheringLibClient.LOGGER.error("Failed to build dithering copy for shader \"{}\"", id, e);
			} finally {
				creatingDitheringShader = false;
			}
			return originalShader;
		};

		return new ShaderSupplier(original.key(), wrapped);
	}
}
