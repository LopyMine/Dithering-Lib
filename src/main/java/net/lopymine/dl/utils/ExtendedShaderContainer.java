package net.lopymine.dl.utils;

import net.irisshaders.iris.pipeline.programs.ExtendedShader;
import org.jetbrains.annotations.Nullable;

public interface ExtendedShaderContainer {

	@Nullable ExtendedShader ditheringLib$get();

	void ditheringLib$set(@Nullable ExtendedShader shader);

}
