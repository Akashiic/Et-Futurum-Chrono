package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.compat.CompatWater;
import ganymedes01.etfuturum.compat.ModsList;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.fluids.IFluidBlock;

/**
 * How deep entities are in water and lava, and how its current moves them.
 */
public final class FluidPhysics {

	private static final double MARGIN = 0.001D;
	private static final double WATER_SPEED = 0.014D;
	private static final double LAVA_SPEED = 0.007D / 3;
	private static final double NETHER_LAVA_SPEED = 0.007D;
	/** The current is weaker for entities that aren't in it as deep as this. */
	private static final double SHALLOW = 0.4D;
	/** Entities that don't move are moved at least this fast, or they would stop again at once. */
	private static final double MIN_SPEED = 0.0045D;
	private static final double STANDING_SPEED = 0.003D;
	private static final double MIN_CURRENT_SQ = 1.0E-5D;

	private FluidPhysics() {
	}

	/**
	 * Neo States does all of this for water by itself.
	 */
	public static boolean ownsWater() {
		return !ModsList.NEOSTATES.isLoaded();
	}

	private static double getSurface(World world, int x, int y, int z, Material fluid) {
		Block block = world.getBlock(x, y, z);
		if (block.getMaterial() != fluid) {
			return Double.NEGATIVE_INFINITY;
		}
		if (block instanceof IFluidBlock forgeFluid) {
			float filled = forgeFluid.getFilledPercentage(world, x, y, z);
			return y + (filled < 0 ? 1 : Math.min(filled, 1));
		}
		if (block instanceof BlockLiquid && world.getBlock(x, y + 1, z).getMaterial() != fluid) {
			return y + 1 - BlockLiquid.getLiquidHeightPercent(world.getBlockMetadata(x, y, z));
		}
		return fluid != Material.water || block instanceof BlockLiquid || CompatWater.isWater(world, x, y, z) ? y + 1 : Double.NEGATIVE_INFINITY;
	}

	/**
	 * @return How much of the block the fluid fills, or 0 if there is none
	 */
	public static double getHeight(World world, int x, int y, int z, Material fluid) {
		return Math.max(getSurface(world, x, y, z, fluid) - y, 0);
	}

	/**
	 * @return How high the fluid is above the feet of the entity, or 0 if it isn't in it
	 */
	public static double getDepth(Entity entity, Material fluid) {
		return update(entity, fluid, false);
	}

	/**
	 * Lets the current move the entity.
	 *
	 * @return If it is in the fluid
	 */
	public static boolean push(Entity entity, Material fluid) {
		return update(entity, fluid, entity.isPushedByWater()) > 0;
	}

	private static double update(Entity entity, Material fluid, boolean push) {
		World world = entity.worldObj;
		AxisAlignedBB box = entity.boundingBox;
		int minX = MathHelper.floor_double(box.minX + MARGIN);
		int minY = MathHelper.floor_double(box.minY + MARGIN);
		int minZ = MathHelper.floor_double(box.minZ + MARGIN);
		int maxX = MathHelper.floor_double(box.maxX - MARGIN);
		int maxY = MathHelper.floor_double(box.maxY - MARGIN);
		int maxZ = MathHelper.floor_double(box.maxZ - MARGIN);
		if (!world.checkChunksExist(minX, minY, minZ, maxX, maxY, maxZ)) {
			return 0;
		}
		double depth = 0;
		int blocks = 0;
		Vec3 current = null;
		Vec3 flow = null;
		for (int x = minX; x <= maxX; x++) {
			for (int y = minY; y <= maxY; y++) {
				for (int z = minZ; z <= maxZ; z++) {
					double surface = getSurface(world, x, y, z, fluid);
					if (surface < box.minY + MARGIN) {
						continue;
					}
					depth = Math.max(depth, surface - box.minY);
					if (!push) {
						continue;
					}
					if (current == null) {
						current = Vec3.createVectorHelper(0, 0, 0);
						flow = Vec3.createVectorHelper(0, 0, 0);
					}
					flow.xCoord = flow.yCoord = flow.zCoord = 0;
					world.getBlock(x, y, z).velocityToAddToEntity(world, x, y, z, entity, flow);
					double strength = depth < SHALLOW ? depth : 1;
					current.xCoord += flow.xCoord * strength;
					current.yCoord += flow.yCoord * strength;
					current.zCoord += flow.zCoord * strength;
					blocks++;
				}
			}
		}
		if (current != null) {
			push(entity, current, blocks, fluid);
		}
		return depth;
	}

	private static void push(Entity entity, Vec3 current, int blocks, Material fluid) {
		double length = current.lengthVector();
		if (length * length < MIN_CURRENT_SQ) {
			return;
		}
		double speed = fluid == Material.water ? WATER_SPEED : entity.worldObj.provider.isHellWorld ? NETHER_LAVA_SPEED : LAVA_SPEED;
		//Players are slower where currents of different directions meet
		double scale = entity instanceof EntityPlayer ? speed / blocks : speed / length;
		double x = entity.motionX + current.xCoord * scale;
		double z = entity.motionZ + current.zCoord * scale;
		if (length * scale < MIN_SPEED && x * x + z * z < STANDING_SPEED * STANDING_SPEED) {
			scale = MIN_SPEED / length;
		}
		entity.motionX += current.xCoord * scale;
		entity.motionY += current.yCoord * scale;
		entity.motionZ += current.zCoord * scale;
	}
}
