package ganymedes01.etfuturum.entities.villager.routine;

import ganymedes01.etfuturum.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockGlass;
import net.minecraft.block.BlockPane;
import net.minecraft.block.BlockStainedGlass;
import net.minecraft.block.BlockStainedGlassPane;
import net.minecraft.block.BlockWeb;
import net.minecraft.block.material.Material;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Blocks;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Lets villagers call an iron golem when enough of them have slept and haven't seen one for a while.
 */
public final class VillageGolems {

	static final int NEEDED_TO_TALK = 5;
	static final int NEEDED_IN_PANIC = 3;

	private static final int VILLAGER_RANGE = 10;
	private static final int ATTEMPTS = 10;
	private static final int RANGE = 8;
	private static final int HEIGHT = 6;

	private VillageGolems() {
	}

	static void callIfNeeded(VillagerMind mind, long time, int needed) {
		if (!mind.wantsGolem(time)) {
			return;
		}
		EntityVillager villager = mind.villager;
		List<VillagerMind> villagers = new ArrayList<>();
		int count = 0;
		for (Object entity : villager.worldObj.getEntitiesWithinAABB(EntityVillager.class, villager.boundingBox.expand(VILLAGER_RANGE, VILLAGER_RANGE, VILLAGER_RANGE))) {
			VillagerMind other = VillagerMind.get((EntityVillager) entity);
			if (other != null) {
				villagers.add(other);
				if (other.wantsGolem(time)) {
					count++;
				}
			}
		}
		if (count >= needed && spawn(villager.worldObj, mind.getBlock(), mind.random)) {
			for (VillagerMind other : villagers) {
				other.rememberGolem(time);
			}
		}
	}

	private static boolean spawn(World world, ChunkCoordinates center, Random random) {
		for (int i = 0; i < ATTEMPTS; i++) {
			int x = center.posX + random.nextInt(2 * RANGE + 1) - RANGE;
			int z = center.posZ + random.nextInt(2 * RANGE + 1) - RANGE;
			if (!world.blockExists(x, 0, z)) {
				continue;
			}
			for (int y = center.posY + HEIGHT - 1; y >= center.posY - HEIGHT - 1; y--) {
				if (canStandOn(world, x, y, z)) {
					if (spawnAt(world, x, y + 1, z)) {
						return true;
					}
					break;
				}
			}
		}
		return false;
	}

	private static boolean canStandOn(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		Material above = world.getBlock(x, y + 1, z).getMaterial();
		return block.getMaterial().isSolid() && (above == Material.air || above.isLiquid()) && !isExcluded(block);
	}

	private static boolean isExcluded(Block block) {
		Material material = block.getMaterial();
		return material == Material.leaves || material == Material.cactus || material == Material.ice || material == Material.tnt || block == Blocks.glowstone || block == Blocks.beacon
				|| block instanceof BlockWeb || block instanceof BlockGlass || block instanceof BlockStainedGlass || block instanceof BlockStainedGlassPane
				|| block instanceof BlockPane && material == Material.glass || is(block, ModBlocks.SEA_LANTERN) || is(block, ModBlocks.CONDUIT) || is(block, ModBlocks.TINTED_GLASS);
	}

	private static boolean is(Block block, ModBlocks other) {
		return other.isEnabled() && block == other.get();
	}

	private static boolean spawnAt(World world, int x, int y, int z) {
		EntityIronGolem golem = new EntityIronGolem(world);
		golem.setLocationAndAngles(x + 0.5D, y, z + 0.5D, world.rand.nextFloat() * 360, 0);
		return world.checkNoEntityCollision(golem.boundingBox, golem) && world.getCollidingBoundingBoxes(golem, golem.boundingBox).isEmpty() && world.spawnEntityInWorld(golem);
	}
}
