package net.lopymine.dl.mixin.iris;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.irisshaders.iris.gl.blending.BlendModeOverride;
import net.irisshaders.iris.gl.framebuffer.GlFramebuffer;
import net.irisshaders.iris.pipeline.IrisRenderingPipeline;
import net.irisshaders.iris.pipeline.programs.FallbackShader;
import net.lopymine.dl.dithering.DitheringData;
import org.lwjgl.opengl.GL46C;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FallbackShader.class)
public class FallbackShaderMixin {

	@Unique private int ditheringLib$far = -1;
	@Unique private int ditheringLib$near = -1;
	@Unique private int ditheringLib$minValue = -1;
	@Unique private int ditheringLib$fixedValue = -1;
	@Unique private int ditheringLib$pixelSize = -1;
	@Unique private int ditheringLib$rotation = -1;
	@Unique private int ditheringLib$offsetX = -1;
	@Unique private int ditheringLib$offsetY = -1;
	@Unique private int ditheringLib$distance = -1;
	@Unique private int ditheringLib$distanceBlend = -1;
	@Unique private int ditheringLib$patternSize = -1;

	@Inject(method = "<init>", at = @At("TAIL"))
	private void ditheringLib$cacheLocations(int programId, RenderPipeline pipeline, String string, VertexFormat vertexFormat,
											 GlFramebuffer writingToBeforeTranslucent, GlFramebuffer writingToAfterTranslucent,
											 BlendModeOverride blendModeOverride, float alphaValue, IrisRenderingPipeline parent,
											 CallbackInfo ci) {
		this.ditheringLib$far = GlStateManager._glGetUniformLocation(programId, "DitheringLibFar");
		this.ditheringLib$near = GlStateManager._glGetUniformLocation(programId, "DitheringLibNear");
		this.ditheringLib$minValue = GlStateManager._glGetUniformLocation(programId, "DitheringLibMinValue");
		this.ditheringLib$fixedValue = GlStateManager._glGetUniformLocation(programId, "DitheringLibFixedValue");
		this.ditheringLib$pixelSize = GlStateManager._glGetUniformLocation(programId, "DitheringLibPixelSize");
		this.ditheringLib$rotation = GlStateManager._glGetUniformLocation(programId, "DitheringLibRotation");
		this.ditheringLib$offsetX = GlStateManager._glGetUniformLocation(programId, "DitheringLibOffsetX");
		this.ditheringLib$offsetY = GlStateManager._glGetUniformLocation(programId, "DitheringLibOffsetY");
		this.ditheringLib$distance = GlStateManager._glGetUniformLocation(programId, "DitheringLibDistance");
		this.ditheringLib$distanceBlend = GlStateManager._glGetUniformLocation(programId, "DitheringLibDistanceBlend");
		this.ditheringLib$patternSize = GlStateManager._glGetUniformLocation(programId, "DitheringLibPatternSize");
	}

	@Inject(method = "iris$setupState", at = @At("TAIL"))
	private void ditheringLib$uploadUniforms(CallbackInfo ci) {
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
		if (this.ditheringLib$rotation > -1)   GL46C.glUniform1f(this.ditheringLib$rotation, data.getPatternRotation());
		if (this.ditheringLib$offsetX > -1)    GL46C.glUniform1f(this.ditheringLib$offsetX, data.getPatternOffsetX());
		if (this.ditheringLib$offsetY > -1)    GL46C.glUniform1f(this.ditheringLib$offsetY, data.getPatternOffsetY());
		if (this.ditheringLib$distance > -1)   GL46C.glUniform1f(this.ditheringLib$distance, data.getDistance() == null ? -1.0F : data.getDistance());
		if (this.ditheringLib$distanceBlend > -1) GL46C.glUniform1f(this.ditheringLib$distanceBlend, (float) Math.clamp(data.getDistanceBlend(), 0.0, 1.0F));
		if (this.ditheringLib$patternSize > -1)  GL46C.glUniform1f(this.ditheringLib$patternSize, data.getPatternSize());
		GL46C.glUniform1f(this.ditheringLib$pixelSize, data.getPixelSize());
	}
}
