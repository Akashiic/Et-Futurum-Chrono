package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.blocks.BlockBell;
import ganymedes01.etfuturum.blocks.BlockCandleBase;
import ganymedes01.etfuturum.blocks.IDegradable;
import ganymedes01.etfuturum.network.WindBurstMessage;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.block.BlockButton;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockLever;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.EnchantmentProtection;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * An explosion of wind: it pushes entities away and moves what can be opened or switched, but it does no damage.
 */
public final class WindBurst {

	private static final double PACKET_RANGE = 64;
	private static final float LARGE_RADIUS = 2;
	/** How far the wind gets, compared to the radius. */
	private static final float REACH = 4F / 3;
	/** How many rays an explosion has. */
	private static final double RAYS = 1352;
	private static final Vec3 NO_PUSH = Vec3.createVectorHelper(0, 0, 0);

	private WindBurst() {
	}

	/**
	 * Only for the server.
	 *
	 * @param source         Is not pushed itself, can be null
	 * @param movesBlocks    If it opens doors, presses buttons and so on
	 * @param affectsObjects If it also pushes items and armor stands
	 * @return The living entities and others that were pushed
	 */
	public static List<Entity> create(World world, Entity source, double x, double y, double z, float radius, double knockback, boolean movesBlocks, boolean affectsObjects, String sound) {
		VibrationManager.emit(world, VibrationEvent.EXPLODE, x, y, z, source, null);
		Map<Entity, Vec3> pushed = pushEntities(world, source, x, y, z, radius * 2, knockback, affectsObjects);
		if (movesBlocks) {
			moveBlocks(world, source instanceof EntityAbstractWindCharge charge && charge.getThrower() instanceof EntityPlayer player ? player : null, x, y, z, radius);
		}
		world.playSoundEffect(x, y, z, sound, 4, (1 + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.2F) * 0.7F);
		for (Object player : world.playerEntities) {
			if (player instanceof EntityPlayerMP playerMP && playerMP.getDistanceSq(x, y, z) < PACKET_RANGE * PACKET_RANGE) {
				Entity moved = playerMP.ridingEntity == null ? playerMP : playerMP.ridingEntity;
				EtFuturum.networkWrapper.sendTo(new WindBurstMessage(x, y, z, radius >= LARGE_RADIUS, pushed.getOrDefault(moved, NO_PUSH)), playerMP);
			}
		}
		return new ArrayList<>(pushed.keySet());
	}

	@SuppressWarnings("unchecked")
	private static Map<Entity, Vec3> pushEntities(World world, Entity source, double x, double y, double z, double range, double knockback, boolean affectsObjects) {
		Map<Entity, Vec3> pushed = new HashMap<>();
		AxisAlignedBB box = AxisAlignedBB.getBoundingBox(x - range - 1, y - range - 1, z - range - 1, x + range + 1, y + range + 1, z + range + 1);
		for (Entity entity : (List<Entity>) world.getEntitiesWithinAABBExcludingEntity(source, box)) {
			if (!canPush(entity, affectsObjects)) {
				continue;
			}
			double feet = entity.boundingBox.minY;
			double distance = Math.sqrt((entity.posX - x) * (entity.posX - x) + (feet - y) * (feet - y) + (entity.posZ - z) * (entity.posZ - z)) / range;
			if (distance > 1) {
				continue;
			}
			Vec3 direction = Vec3.createVectorHelper(entity.posX - x, feet + entity.getEyeHeight() - y, entity.posZ - z).normalize();
			double power = (1 - distance) * world.getBlockDensity(Vec3.createVectorHelper(x, y, z), entity.boundingBox) * knockback;
			power = EnchantmentProtection.func_92092_a/*reduceKnockback*/(entity, power);
			Vec3 push = Vec3.createVectorHelper(direction.xCoord * power, direction.yCoord * power, direction.zCoord * power);
			entity.addVelocity(push.xCoord, push.yCoord, push.zCoord);
			if (!(entity instanceof EntityPlayer)) {
				//Players are told how much is added, not how fast they are
				entity.velocityChanged = true;
			}
			pushed.put(entity, push);
		}
		return pushed;
	}

	private static boolean canPush(Entity entity, boolean affectsObjects) {
		if (entity instanceof EntityCushion) {
			return false;
		}
		if (entity instanceof EntityItem || entity instanceof EntityArmourStand || entity instanceof EntityHanging) {
			return affectsObjects && !(entity instanceof EntityHanging);
		}
		return !(entity instanceof EntityPlayer player && player.capabilities.isFlying);
	}

	private static void moveBlocks(World world, EntityPlayer player, double centerX, double centerY, double centerZ, float radius) {
		double maxDistance = radius * REACH * 1.3D;
		for (int x = MathHelper.floor_double(centerX - maxDistance); x <= MathHelper.floor_double(centerX + maxDistance); x++) {
			for (int y = MathHelper.floor_double(centerY - maxDistance); y <= MathHelper.floor_double(centerY + maxDistance); y++) {
				for (int z = MathHelper.floor_double(centerZ - maxDistance); z <= MathHelper.floor_double(centerZ + maxDistance); z++) {
					Block block = world.getBlock(x, y, z);
					if (canMove(block) && (player == null || world.canMineBlock(player, x, y, z)) && isReached(world, centerX - x, centerY - y, centerZ - z, radius)) {
						moveBlock(world, x, y, z, block);
					}
				}
			}
		}
	}

	private static boolean canMove(Block block) {
		return block instanceof BlockDoor || block instanceof BlockTrapDoor || block instanceof BlockFenceGate || block instanceof BlockButton || block instanceof BlockLever || block instanceof BlockBell
				|| block instanceof BlockCandleBase;
	}

	/**
	 * Every ray of an explosion has a random length, and the longest one that goes to the block counts. The coordinates are those of the
	 * center from the corner of the block.
	 */
	private static boolean isReached(World world, double x, double y, double z, float radius) {
		double distanceX = x - MathHelper.clamp_double(x, 0, 1);
		double distanceY = y - MathHelper.clamp_double(y, 0, 1);
		double distanceZ = z - MathHelper.clamp_double(z, 0, 1);
		double distanceSq = distanceX * distanceX + distanceY * distanceY + distanceZ * distanceZ;
		double rays = Math.max(1, RAYS / (4 * Math.PI * (distanceSq + 0.25D)));
		double reach = radius * REACH * (0.7D + 0.6D * Math.pow(world.rand.nextDouble(), 1 / rays));
		return distanceSq < reach * reach;
	}

	private static void moveBlock(World world, int x, int y, int z, Block block) {
		int meta = world.getBlockMetadata(x, y, z);
		//Copper has the same material as iron, but can be opened by hand
		boolean locked = block.getMaterial() == Material.iron && !(block instanceof IDegradable) || world.isBlockIndirectlyGettingPowered(x, y, z);
		if (block instanceof BlockDoor door) {
			if ((meta & 8) == 0 && !locked && !world.isBlockIndirectlyGettingPowered(x, y + 1, z)) {
				door.func_150014_a/*setOpen*/(world, x, y, z, (meta & 4) == 0);
			}
		} else if (block instanceof BlockTrapDoor || block instanceof BlockFenceGate) {
			if (!locked) {
				world.setBlockMetadataWithNotify(x, y, z, meta ^ 4, 2);
				world.playAuxSFXAtEntity(null, 1003, x, y, z, 0);
			}
		} else if (block instanceof BlockButton) {
			if ((meta & 8) == 0) {
				switchBlock(world, x, y, z, block, meta);
				world.scheduleBlockUpdate(x, y, z, block, block.tickRate(world));
			}
		} else if (block instanceof BlockLever) {
			switchBlock(world, x, y, z, block, meta);
		} else if (block instanceof BlockBell bell) {
			bell.ring(world, x, y, z);
		} else if (block instanceof BlockCandleBase candle) {
			candle.blowOut(world, x, y, z);
		}
	}

	private static void switchBlock(World world, int x, int y, int z, Block block, int meta) {
		world.setBlockMetadataWithNotify(x, y, z, meta ^ 8, 3);
		world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "random.click", 0.3F, (meta & 8) == 0 ? 0.6F : 0.5F);
		world.notifyBlocksOfNeighborChange(x, y, z, block);
		ForgeDirection attached = switch (meta & 7) {
			case 1 -> ForgeDirection.WEST;
			case 2 -> ForgeDirection.EAST;
			case 3 -> ForgeDirection.NORTH;
			case 4 -> ForgeDirection.SOUTH;
			case 5, 6 -> ForgeDirection.DOWN;
			default -> ForgeDirection.UP;
		};
		world.notifyBlocksOfNeighborChange(x + attached.offsetX, y + attached.offsetY, z + attached.offsetZ, block);
	}
}
