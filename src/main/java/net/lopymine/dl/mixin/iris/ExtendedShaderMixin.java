package net.lopymine.dl.mixin.iris;

import net.irisshaders.iris.pipeline.programs.ExtendedShader;
import net.lopymine.dl.utils.ExtendedShaderContainer;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.*;

@Mixin(ExtendedShader.class)
public class ExtendedShaderMixin implements ExtendedShaderContainer {

	@Unique
	@Nullable
	private ExtendedShader ditheringLib$shader;

	@Override
	public @Nullable ExtendedShader ditheringLib$get() {
		return this.ditheringLib$shader;
	}

	@Override
	public void ditheringLib$set(@Nullable ExtendedShader shader) {
		this.ditheringLib$shader = shader;
	}
}
