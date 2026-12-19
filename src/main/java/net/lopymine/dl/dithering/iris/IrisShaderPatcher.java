package net.lopymine.dl.dithering.iris;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class IrisShaderPatcher {

	private static final String MARKER = "// dithering_lib:dithering";

	private static final Pattern MAIN_PATTERN = Pattern.compile("void\\s+main\\s*\\(\\s*(?:void)?\\s*\\)\\s*\\{");

	//? if >=26.2 {
	private static final String FRAG_DEPTH = "1.0 - gl_FragCoord.z";
	//?} else {
	/*private static final String FRAG_DEPTH = "gl_FragCoord.z";
	*///?}

	private static final String DITHER_BODY = """
		const mat4 DITHERING_LIB_MAT = mat4(
		    1.0 / 17.0,  9.0 / 17.0,  3.0 / 17.0,  11.0 / 17.0,
		    13.0 / 17.0, 5.0 / 17.0,  15.0 / 17.0, 7.0 / 17.0,
		    4.0 / 17.0,  12.0 / 17.0, 2.0 / 17.0,  10.0 / 17.0,
		    16.0 / 17.0, 8.0 / 17.0,  14.0 / 17.0, 6.0 / 17.0
		);

		float dithering_lib_easeInOutCubic(float x) {
		    return x < 0.5 ?
		        4.0 * x * x * x :
		        1.0 - pow(-2.0 * x + 2.0, 3.0) / 2.0;
		}

		float dithering_lib_visibility(float cameraDistance, float far, float near, float minValue, float fixedValue) {
		    if (DitheringLibDistance >= 0.0) {
		        cameraDistance = mix(DitheringLibDistance, cameraDistance, DitheringLibDistanceBlend);
		    }
		    if (far == 0.0 && near == 0.0 && minValue == 0.0) {
		        return fixedValue;
		    }
		    float v = clamp(smoothstep(near, far, cameraDistance), minValue, 1.0);
		    return dithering_lib_easeInOutCubic(v);
		}

		float dithering_lib_cameraDistance() {
		    vec3 ndc = vec3(gl_FragCoord.xy / vec2(viewWidth, viewHeight), DITHERING_LIB_FRAG_DEPTH) * 2.0 - 1.0;
		    vec4 viewPos = gbufferProjectionInverse * vec4(ndc, 1.0);
		    return length(viewPos.xyz / viewPos.w);
		}

		int dithering_lib_bayer8(int x, int y) {
		    int rank = 0;
		    for (int i = 0; i < 3; i++) {
		        int xb = (x >> i) & 1;
		        int yb = (y >> i) & 1;
		        rank = rank * 4 + 2 * (xb ^ yb) + xb;
		    }
		    return rank;
		}

		void dithering_lib_applyDither(float progress, vec2 fragCoord, float ditherPixelSize) {
		    vec2 cell = fragCoord / ditherPixelSize;
		    int size = int(DitheringLibPatternSize + 0.5);
		    int levels = size * size;
		    int x = (int(cell.x) + int(DitheringLibOffsetX)) % size;
		    int y = (int(cell.y) + int(DitheringLibOffsetY)) % size;
		    int rank;
		    if (size == 8) {
		        rank = dithering_lib_bayer8(x, y);
		    } else {
		        rank = int(DITHERING_LIB_MAT[x][y] * 17.0 + 0.5) - 1;
		    }
		    float threshold = float((rank + int(DitheringLibRotation)) % levels + 1) / float(levels + 1);
		    if (progress < threshold) {
		        discard;
		    }
		}
		""".replace("DITHERING_LIB_FRAG_DEPTH", FRAG_DEPTH);

	private static final String CALL_BLOCK =
		"\n\tfloat dithering_lib_progress = dithering_lib_visibility(dithering_lib_cameraDistance(), DitheringLibFar, DitheringLibNear, DitheringLibMinValue, DitheringLibFixedValue);\n"
			+ "\tdithering_lib_applyDither(dithering_lib_progress, gl_FragCoord.xy, DitheringLibPixelSize);\n";

	public static String patchFragmentShader(String source) {
		if (source == null || isPatched(source)) {
			return source;
		}
		Matcher main = MAIN_PATTERN.matcher(source);
		if (!main.find()) {
			return source;
		}

		StringBuilder header = new StringBuilder();
		header.append(MARKER).append(" begin\n");

		header.append("uniform float DitheringLibFar;\n");
		header.append("uniform float DitheringLibNear;\n");
		header.append("uniform float DitheringLibMinValue;\n");
		header.append("uniform float DitheringLibFixedValue;\n");
		header.append("uniform float DitheringLibPixelSize;\n");
		header.append("uniform float DitheringLibRotation;\n");
		header.append("uniform float DitheringLibOffsetX;\n");
		header.append("uniform float DitheringLibOffsetY;\n");
		header.append("uniform float DitheringLibDistance;\n");
		header.append("uniform float DitheringLibDistanceBlend;\n");
		header.append("uniform float DitheringLibPatternSize;\n");

		if (!source.contains("viewWidth")) {
			header.append("uniform float viewWidth;\n");
		}
		if (!source.contains("viewHeight")) {
			header.append("uniform float viewHeight;\n");
		}
		if (!source.contains("gbufferProjectionInverse")) {
			header.append("uniform mat4 gbufferProjectionInverse;\n");
		}
		header.append(DITHER_BODY);
		header.append(MARKER).append(" end\n\n");

		int mainStart = main.start();
		int braceEnd = main.end();

		return source.substring(0, mainStart)
			+ header
			+ source.substring(mainStart, braceEnd)
			+ CALL_BLOCK
			+ source.substring(braceEnd);
	}

	public static boolean isPatched(String source) {
		return source != null && source.contains(MARKER);
	}
}
