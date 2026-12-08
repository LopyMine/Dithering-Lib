package net.lopymine.dl.mixin.iris;

//? if >= 26.3 {
import net.irisshaders.iris.gl.uniform.UniformType;
import net.irisshaders.iris.uniforms.CommonUniforms;
import net.irisshaders.iris.uniforms.buffer.DrawUniforms;
//? } else {
/*import com.mojang.blaze3d.opengl.GlProgram;
import com.mojang.blaze3d.opengl.GlStateManager;
import net.irisshaders.iris.pipeline.programs.ExtendedShader;
import org.lwjgl.opengl.GL46C;
import org.spongepowered.asm.mixin.Unique;
*///? }
import net.lopymine.dl.dithering.DitheringData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >= 26.3 {
@Mixin(CommonUniforms.class)
//? } else {
/*@Mixin(ExtendedShader.class)
*///? }
public class ExtendedShaderMixin {
    //? if >= 26.3 {
	@Inject(method = "addDrawUniforms", at = @At("TAIL"))
	private static void ditheringLib$resolveUniforms(DrawUniforms uniforms, CallbackInfo ci) {
		uniforms.drawUniform("DitheringLibFar", UniformType.FLOAT);
		uniforms.drawUniform("DitheringLibNear", UniformType.FLOAT);
		uniforms.drawUniform("DitheringLibMinValue", UniformType.FLOAT);
		uniforms.drawUniform("DitheringLibFixedValue", UniformType.FLOAT);
		uniforms.drawUniform("DitheringLibPixelSize", UniformType.FLOAT);
	}

	@Inject(method = "writeDrawUniforms", at = @At("TAIL"))
	private static void ditheringLib$uploadUniforms(DrawUniforms uniforms, CallbackInfo ci) {
		DitheringData data = DitheringData.CURRENT_DITHERING_DATA.get();
		if (data == null) {
			data = new DitheringData();
		}

		if (!uniforms.isRegistered("DitheringLibPixelSize"))
			return;

		if (uniforms.isRegistered("DitheringLibFar"))
			uniforms.set1f("DitheringLibFar", data.getFar());

		if (uniforms.isRegistered("DitheringLibNear"))
			uniforms.set1f("DitheringLibNear", data.getNear());

		if (uniforms.isRegistered("DitheringLibMinValue"))
			uniforms.set1f("DitheringLibMinValue", data.getMinValue());

		if (uniforms.isRegistered("DitheringLibFixedValue"))
			uniforms.set1f("DitheringLibFixedValue", data.getFixedValue());

		uniforms.set1f("DitheringLibPixelSize", data.getPixelSize());
	}
	//? } else {
	/*@Unique private boolean ditheringLib$resolved = false;
	@Unique private int ditheringLib$far = -1;
	@Unique private int ditheringLib$near = -1;
	@Unique private int ditheringLib$minValue = -1;
	@Unique private int ditheringLib$fixedValue = -1;
	@Unique private int ditheringLib$pixelSize = -1;

	@Inject(method = "iris$setupState", at = @At("TAIL"))
	private void ditheringLib$uploadUniforms(CallbackInfo ci) {
		if (!this.ditheringLib$resolved) {
			int programId = ((GlProgram) (Object) this).getProgramId();
			this.ditheringLib$far = GlStateManager._glGetUniformLocation(programId, "DitheringLibFar");
			this.ditheringLib$near = GlStateManager._glGetUniformLocation(programId, "DitheringLibNear");
			this.ditheringLib$minValue = GlStateManager._glGetUniformLocation(programId, "DitheringLibMinValue");
			this.ditheringLib$fixedValue = GlStateManager._glGetUniformLocation(programId, "DitheringLibFixedValue");
			this.ditheringLib$pixelSize = GlStateManager._glGetUniformLocation(programId, "DitheringLibPixelSize");
			this.ditheringLib$resolved = true;
		}
		if (this.ditheringLib$pixelSize == -1) {
			return;
		}
		DitheringData data = DitheringData.CURRENT_DITHERING_DATA.get();
		if (data == null) {
			data = new DitheringData();
		}
		if (this.ditheringLib$far > -1)        GL46C.glUniform1f(this.ditheringLib$far, data.getFar());
		if (this.ditheringLib$near > -1)       GL46C.glUniform1f(this.ditheringLib$near, data.getNear());
		if (this.ditheringLib$minValue > -1)   GL46C.glUniform1f(this.ditheringLib$minValue, data.getMinValue());
		if (this.ditheringLib$fixedValue > -1) GL46C.glUniform1f(this.ditheringLib$fixedValue, data.getFixedValue());
		GL46C.glUniform1f(this.ditheringLib$pixelSize, data.getPixelSize());
	}
	*///? }
}
