package net.lopymine.dl.yacl;

import lombok.experimental.ExtensionMethod;
import net.lopymine.dl.DitheringLib;
import net.lopymine.dl.config.DitheringLibConfig;
import net.lopymine.mossylib.yacl.api.*;
import net.lopymine.mossylib.yacl.extension.SimpleOptionExtension;
import net.minecraft.client.gui.screens.Screen;

@ExtensionMethod(SimpleOptionExtension.class)
public class YACLConfigurationScreen {

	private YACLConfigurationScreen() {
		throw new IllegalStateException("Screen class");
	}

	public static Screen createScreen(Screen parent) {
		DitheringLibConfig defConfig = DitheringLibConfig.getNewInstance();
		DitheringLibConfig config = DitheringLibConfig.getInstance();

		return SimpleYACLScreen.startBuilder(DitheringLib.MOD_ID, parent, config::save)
				.categories(getGeneralCategory(defConfig, config))
				.build();
	}

	private static SimpleCategory getGeneralCategory(DitheringLibConfig defConfig, DitheringLibConfig config) {
		return SimpleCategory.startBuilder("general")
				.groups(SimpleGroup.startBuilder("debug").options(
						SimpleOption.<Boolean>startBuilder("debug_mode")
								.withBinding(defConfig.isDebugMode(), config::isDebugMode, config::setDebugMode, true)
								.withController()
								.withDescription(SimpleContent.NONE)
				));
	}
}
