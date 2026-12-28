package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.blocks.IDegradable;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;
import java.util.Random;

/**
 * Lightning hits those who are under the sky and removes the oxidation of copper.
 */
public final class ModernLightning {

	public static final DamageSource LIGHTNING_BOLT = new DamageSource("lightningBolt");

	private static final int VICTIM_RANGE = 3;
	private static final int TRIES_PER_STEP = 10;

	private ModernLightning() {
	}

	/**
	 * @return The place of someone near the column that the lightning would hit, or null if nobody is there
	 */
	public static ChunkCoordinates findVictim(World world, int x, int y, int z) {
		AxisAlignedBB box = AxisAlignedBB.getBoundingBox(x, y, z, x + 1, world.getHeight() + 1, z + 1).expand(VICTIM_RANGE, VICTIM_RANGE, VICTIM_RANGE);
		List<EntityLivingBase> victims = world.selectEntitiesWithinAABB(EntityLivingBase.class, box, entity -> entity.isEntityAlive() && canSeeSky((EntityLivingBase) entity));
		return victims.isEmpty() ? null : getPosition(victims.get(world.rand.nextInt(victims.size())));
	}

	private static ChunkCoordinates getPosition(EntityLivingBase entity) {
		return new ChunkCoordinates(MathHelper.floor_double(entity.posX), MathHelper.floor_double(entity.boundingBox.minY), MathHelper.floor_double(entity.posZ));
	}

	private static boolean canSeeSky(EntityLivingBase entity) {
		ChunkCoordinates pos = getPosition(entity);
		return entity.worldObj.canBlockSeeTheSky(pos.posX, pos.posY, pos.posZ);
	}

	/**
	 * The block that was hit loses all of its oxidation, and some near it one stage. Waxed blocks stay, but the ones around them don't.
	 */
	public static void cleanCopper(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		if (!(block instanceof IDegradable)) {
			return;
		}
		int meta = getCopperMeta(world, x, y, z, block);
		if (meta < 8) {
			setCopperMeta(world, x, y, z, block, meta - meta % 4);
		}
		Random random = world.rand;
		int walks = random.nextInt(3) + 3;
		for (int i = 0; i < walks; i++) {
			int[] pos = {x, y, z};
			int steps = random.nextInt(8) + 1;
			for (int step = 0; step < steps && cleanNext(world, pos, random); step++) {
			}
		}
	}

	private static boolean cleanNext(World world, int[] pos, Random random) {
		for (int i = 0; i < TRIES_PER_STEP; i++) {
			int x = pos[0] + random.nextInt(3) - 1;
			int y = pos[1] + random.nextInt(3) - 1;
			int z = pos[2] + random.nextInt(3) - 1;
			Block block = world.getBlock(x, y, z);
			int meta = block instanceof IDegradable ? getCopperMeta(world, x, y, z, block) : 8;
			if (meta < 8) {
				if (meta % 4 > 0) {
					setCopperMeta(world, x, y, z, block, meta - 1);
				}
				pos[0] = x;
				pos[1] = y;
				pos[2] = z;
				return true;
			}
		}
		return false;
	}

	private static int getCopperMeta(World world, int x, int y, int z, Block block) {
		return ((IDegradable) block).getCopperMeta(world, x, y, z, world.getBlockMetadata(x, y, z));
	}

	private static void setCopperMeta(World world, int x, int y, int z, Block block, int copperMeta) {
		IDegradable copper = (IDegradable) block;
		int meta = world.getBlockMetadata(x, y, z);
		if (copper.getCopperMeta(world, x, y, z, meta) != copperMeta) {
			copper.setCopperBlock(copper.getCopperBlockFromMeta(copperMeta), copper.getFinalCopperMeta(world, x, y, z, copperMeta, meta), world, x, y, z);
		}
	}
}
