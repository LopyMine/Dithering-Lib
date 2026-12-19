package net.lopymine.dl.mixin.debug;

import net.lopymine.dl.utils.DebugSeedContainer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.spongepowered.asm.mixin.*;

@Mixin(EntityRenderState.class)
public class EntityRenderStateMixin implements DebugSeedContainer {

	@Unique
	private int ditheringLib$seed;

	@Override
	public void ditheringLib$setSeed(int seed) {
		this.ditheringLib$seed = seed;
	}

	@Override
	public int ditheringLib$getSeed() {
		return this.ditheringLib$seed;
	}
}
