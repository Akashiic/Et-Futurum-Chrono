package ganymedes01.etfuturum.entities;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.init.Blocks;

/**
 * Some animals don't need grass blocks to spawn on.
 */
public final class SpawnGround {

	private static final int COARSE_DIRT = 1;
	private static final int PODZOL = 2;

	private SpawnGround() {
	}

	/**
	 * @return If the animal can spawn there although it isn't grass
	 */
	public static boolean isLikeGrass(Entity animal, Block ground, int meta) {
		if (!ModernMobs.isKnown(animal)) {
			return false;
		}
		if (animal instanceof EntityWolf || animal instanceof EntityFox) {
			return isSnow(ground) || ground == Blocks.dirt && (meta == COARSE_DIRT || meta == PODZOL);
		}
		if (animal instanceof EntityRabbit) {
			return isSnow(ground) || ground == Blocks.sand && meta == 0;
		}
		return animal instanceof EntityMooshroom && ground == Blocks.mycelium;
	}

	private static boolean isSnow(Block block) {
		return block == Blocks.snow || block == Blocks.snow_layer;
	}
}
