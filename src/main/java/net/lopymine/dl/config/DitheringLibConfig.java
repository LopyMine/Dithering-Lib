package net.lopymine.dl.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.io.File;
import java.util.concurrent.CompletableFuture;
import lombok.*;
import net.lopymine.dl.DitheringLib;
import net.lopymine.dl.debug.DitheringDebug;
import net.lopymine.mossylib.loader.MossyLoader;
import net.lopymine.mossylib.utils.*;
import org.slf4j.*;

import static net.lopymine.mossylib.utils.CodecUtils.option;

@Getter
@Setter
@AllArgsConstructor
public class DitheringLibConfig {

	public static final Codec<DitheringLibConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			option("debug_mode", false, Codec.BOOL, DitheringLibConfig::isDebugMode)
	).apply(instance, DitheringLibConfig::new));

	private static final File CONFIG_FILE = MossyLoader.getConfigDir().resolve(DitheringLib.MOD_ID + ".json5").toFile();
	private static final Logger LOGGER = LoggerFactory.getLogger(DitheringLib.MOD_NAME + "/Config");
	private static DitheringLibConfig INSTANCE;

	private boolean debugMode;

	private DitheringLibConfig() {
		throw new IllegalArgumentException();
	}

	public static DitheringLibConfig getInstance() {
		return INSTANCE == null ? reload() : INSTANCE;
	}

	public static DitheringLibConfig reload() {
		INSTANCE = ConfigUtils.readConfig(CODEC, CONFIG_FILE, LOGGER);
		DitheringDebug.setEnabled(INSTANCE.isDebugMode());
		return INSTANCE;
	}

	public static DitheringLibConfig getNewInstance() {
		return CodecUtils.parseNewInstanceHacky(CODEC);
	}

	public void saveAsync() {
		CompletableFuture.runAsync(this::save);
	}

	public void save() {
		DitheringDebug.setEnabled(this.debugMode);
		ConfigUtils.saveConfig(this, CODEC, CONFIG_FILE, LOGGER);
	}
}
