package net.lopymine.dl.dithering.vanilla;

import com.mojang.blaze3d.buffers.*;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import java.nio.ByteBuffer;
import net.lopymine.dl.dithering.DitheringData;
import net.minecraft.client.renderer.*;
import org.jetbrains.annotations.Nullable;

public class VanillaDitheringDataBuffer {

	private static final int SIZE = new Std140SizeCalculator()
			.putFloat()
			.putFloat()
			.putFloat()
			.putFloat()
			.putFloat()
			.putFloat()
			.putFloat()
			.putFloat()
			.putFloat()
			.putFloat()
			.putFloat()
			.get();

	@Nullable
	private static DynamicGpuDataStorageMapped<Entry> storage;
	@Nullable
	private static GpuBufferSlice current;

	public static void update(DitheringData data) {
		current = getStorage().writeData(Entry.of(data));
	}

	public static GpuBufferSlice getBuffer() {
		if (current == null) {
			update(new DitheringData());
		}
		return current;
	}

	public static void endFrame() {
		current = null;
		if (storage != null) {
			storage.endFrame();
		}
	}

	private static DynamicGpuDataStorageMapped<Entry> getStorage() {
		if (storage == null) {
			storage = new DynamicGpuDataStorageMapped<>("VanillaDitheringDataBuffer UBO", SIZE, 128, 4);
		}
		return storage;
	}

	private record Entry(float far, float near, float minValue, float fixedValue, float pixelSize, float rotation, float offsetX, float offsetY, float distance, float distanceBlend, float patternSize) implements DynamicGpuDataStorage.DynamicGpuData {

		private static Entry of(DitheringData data) {
			return new Entry(
					data.getFar(),
					data.getNear(),
					(float) Math.clamp(data.getMinValue(), 0.0, 1.0F),
					(float) Math.clamp(data.getFixedValue(), 0.0, 1.0F),
					data.getPixelSize(),
					data.getPatternRotation(),
					data.getPatternOffsetX(),
					data.getPatternOffsetY(),
					data.getDistance() == null ? -1.0F : data.getDistance(),
					(float) Math.clamp(data.getDistanceBlend(), 0.0, 1.0F),
					data.getPatternSize()
			);
		}

		@Override
		public void write(ByteBuffer byteBuffer) {
			Std140Builder.intoBuffer(byteBuffer)
					.putFloat(this.far)
					.putFloat(this.near)
					.putFloat(this.minValue)
					.putFloat(this.fixedValue)
					.putFloat(this.pixelSize)
					.putFloat(this.rotation)
					.putFloat(this.offsetX)
					.putFloat(this.offsetY)
					.putFloat(this.distance)
					.putFloat(this.distanceBlend)
					.putFloat(this.patternSize);
		}
	}
}
