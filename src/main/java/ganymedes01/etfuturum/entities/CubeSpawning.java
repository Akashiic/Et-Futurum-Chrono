package ganymedes01.etfuturum.entities;

import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public final class CubeSpawning {

	private static final double LARGEST = 0.52D * 4;

	private CubeSpawning() {
	}

	/**
	 * There has to be room for the largest ones, since they only get their size after this.
	 */
	public static boolean canSpawn(EntitySlime cube) {
		World world = cube.worldObj;
		double half = LARGEST / 2;
		AxisAlignedBB room = AxisAlignedBB.getBoundingBox(cube.posX - half, cube.boundingBox.minY, cube.posZ - half, cube.posX + half, cube.boundingBox.minY + LARGEST, cube.posZ + half);
		return world.difficultySetting != EnumDifficulty.PEACEFUL && world.checkNoEntityCollision(room) && world.getCollidingBoundingBoxes(cube, room).isEmpty() && !world.isAnyLiquid(room);
	}
}
