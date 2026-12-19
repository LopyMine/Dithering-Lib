package net.lopymine.dl.dithering.iris;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.lopymine.dl.client.DitheringLibClient;

public class IrisFallbackShaderPatcher {

	private static final String MARKER = "// dithering_lib:dithering";

	private static final Pattern MAIN_PATTERN = Pattern.compile("void\\s+main\\s*\\(\\s*(?:void)?\\s*\\)\\s*\\{");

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
		""";

	public static String patchFragmentShader(String source) {
		if (source == null || source.contains(MARKER)) {
			return source;
		}
		Matcher main = MAIN_PATTERN.matcher(source);
		if (!main.find()) {
			return source;
		}

		String distanceExpr = source.contains("vertexDistance")
			? "vertexDistance"
			: "(-ProjMat[3].z / (gl_FragCoord.z * -2.0 + 1.0 - ProjMat[2].z))";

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
		header.append(DITHER_BODY);
		header.append(MARKER).append(" end\n\n");

		String call =
			"\n\tfloat dithering_lib_progress = dithering_lib_visibility(" + distanceExpr
				+ ", DitheringLibFar, DitheringLibNear, DitheringLibMinValue, DitheringLibFixedValue);\n"
				+ "\tdithering_lib_applyDither(dithering_lib_progress, gl_FragCoord.xy, DitheringLibPixelSize);\n";

		return source.substring(0, main.start())
			+ header
			+ source.substring(main.start(), main.end())
			+ call
			+ source.substring(main.end());
	}
}
