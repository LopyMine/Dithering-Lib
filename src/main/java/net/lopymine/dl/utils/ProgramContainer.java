package net.lopymine.dl.utils;

//? if >= 26.3 {
import net.irisshaders.iris.pipeline.programs.ExtendedShader;
//? } else {
/*import com.mojang.blaze3d.opengl.GlProgram;
*///? }
import org.jetbrains.annotations.Nullable;

public interface ProgramContainer {

	@Nullable /*? if >= 26.3 {*/ExtendedShader/*? } else { *//*GlProgram*//*? }*/ ditheringLib$get();

	void ditheringLib$set(@Nullable /*? if >= 26.3 {*/ExtendedShader/*? } else { *//*GlProgram*//*? }*/ program);

}
