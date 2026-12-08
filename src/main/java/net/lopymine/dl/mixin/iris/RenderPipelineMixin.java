package net.lopymine.dl.mixin.iris;

//? if >= 26.3 {
import net.irisshaders.iris.pipeline.programs.ExtendedShader;
//? } else {
/*import com.mojang.blaze3d.opengl.GlProgram;
*///? }
import net.lopymine.dl.utils.ProgramContainer;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.*;

//? if >= 26.3 {
@Mixin(ExtendedShader.class)
//? } else {
/*@Mixin(GlProgram.class)
*///? }
public class RenderPipelineMixin implements ProgramContainer {

	@Unique
	private /*? if >= 26.3 {*/ExtendedShader/*? } else { *//*GlProgram*//*? }*/ ditheringLib$program;

	@Override
	public @Nullable /*? if >= 26.3 {*/ExtendedShader/*? } else { *//*GlProgram*//*? }*/ ditheringLib$get() {
		return this.ditheringLib$program;
	}

	@Override
	public void ditheringLib$set(@Nullable /*? if >= 26.3 {*/ExtendedShader/*? } else { *//*GlProgram*//*? }*/ program) {
		this.ditheringLib$program = program;
	}
}
