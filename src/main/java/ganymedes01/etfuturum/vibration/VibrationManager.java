package ganymedes01.etfuturum.vibration;

import ganymedes01.etfuturum.advancement.OverworldAdvancement;
import ganymedes01.etfuturum.entities.EntityAllay;
import ganymedes01.etfuturum.entities.EntityWarden;
import ganymedes01.etfuturum.spectator.SpectatorMode;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCarpet;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Passes vibrations on to the blocks and entities that listen to them. Only does something on the server.
 * Other mods can call {@link #emit} for their own actions.
 */
public final class VibrationManager {

	/**
	 * Worlds are removed when they unload
	 */
	private static final Map<World, Set<VibrationListener>> LISTENERS = new IdentityHashMap<>();

	private static boolean isMuted;

	private VibrationManager() {
	}

	/**
	 * For changes that would be heard by their effects, such as the particles of a block that isn't really broken.
	 */
	public static void runMuted(Runnable action) {
		isMuted = true;
		try {
			action.run();
		} finally {
			isMuted = false;
		}
	}

	/**
	 * @return If anything in the world could hear something
	 */
	public static boolean hasListeners(World world) {
		return LISTENERS.containsKey(world);
	}

	public static void addListener(World world, VibrationListener listener) {
		LISTENERS.computeIfAbsent(world, key -> new LinkedHashSet<>()).add(listener);
	}

	public static void removeListener(World world, VibrationListener listener) {
		Set<VibrationListener> listeners = LISTENERS.get(world);
		if (listeners != null && listeners.remove(listener) && listeners.isEmpty()) {
			LISTENERS.remove(world);
		}
	}

	static void removeWorld(World world) {
		LISTENERS.remove(world);
	}

	/**
	 * Emits a vibration from the center of a block.
	 */
	public static void emit(World world, VibrationEvent event, int x, int y, int z, Entity source, Block affectedBlock) {
		emit(world, event, x + 0.5D, y + 0.5D, z + 0.5D, source, affectedBlock);
	}

	/**
	 * Emits a vibration from the feet of an entity.
	 */
	public static void emit(VibrationEvent event, Entity source) {
		emit(source.worldObj, event, source.posX, source.boundingBox.minY, source.posZ, source, null);
	}

	/**
	 * @param source        The entity that caused the vibration, can be null
	 * @param affectedBlock The block that was stepped on, placed, broken and so on, can be null. Wool dampens the vibration.
	 */
	public static void emit(World world, VibrationEvent event, double x, double y, double z, Entity source, Block affectedBlock) {
		if (world.isRemote || isMuted) {
			return;
		}
		VibrationEventHandler.INSTANCE.onVibration(world, x, y, z);
		Set<VibrationListener> listeners = LISTENERS.get(world);
		if (listeners == null) {
			return;
		}
		boolean isAvoided = event.isIgnoredWhileSneaking() && source instanceof EntityPlayerMP player && player.isSneaking() && !SpectatorMode.isSpectator(player);
		if (isAvoided ? !OverworldAdvancement.AVOID_VIBRATION.isMissing((EntityPlayerMP) source) : !isAudible(event, source, affectedBlock)) {
			return;
		}

		int blockX = MathHelper.floor_double(x);
		int blockY = MathHelper.floor_double(y);
		int blockZ = MathHelper.floor_double(z);
		List<VibrationListener> inRange = null;
		for (Iterator<VibrationListener> iterator = listeners.iterator(); iterator.hasNext(); ) {
			VibrationListener listener = iterator.next();
			if (!listener.isListening()) {
				iterator.remove();
				continue;
			}
			//The squares of an int overflow from 46341 blocks on, so listeners that are far away would seem to be in range
			long distanceX = MathHelper.floor_double(listener.getListenerX()) - blockX;
			long distanceY = MathHelper.floor_double(listener.getListenerY()) - blockY;
			long distanceZ = MathHelper.floor_double(listener.getListenerZ()) - blockZ;
			int radius = listener.getListenerRadius();
			if (distanceX * distanceX + distanceY * distanceY + distanceZ * distanceZ <= radius * radius) {
				if (inRange == null) {
					inRange = new ArrayList<>();
				}
				inRange.add(listener);
			}
		}
		if (inRange != null) {
			for (VibrationListener listener : inRange) {
				if (isAvoided) {
					if (!(listener instanceof EntityAllay) && listener.canReceiveVibration(event, blockX, blockY, blockZ, source)) {
						OverworldAdvancement.AVOID_VIBRATION.award((EntityPlayer) source);
						return;
					}
					continue;
				}
				if (listener.canReceiveVibration(event, blockX, blockY, blockZ, source)
						&& !isOccluded(world, blockX, blockY, blockZ, MathHelper.floor_double(listener.getListenerX()),
						MathHelper.floor_double(listener.getListenerY()), MathHelper.floor_double(listener.getListenerZ()))) {
					listener.scheduleVibration(event, x, y, z, source);
				}
			}
		}
	}

	private static boolean isAudible(VibrationEvent event, Entity source, Block affectedBlock) {
		if (affectedBlock != null && dampensVibrations(affectedBlock)) {
			return false;
		}
		if (source == null) {
			return true;
		}
		if (source instanceof EntityPlayer && SpectatorMode.isSpectator((EntityPlayer) source)) {
			return false;
		}
		if (source instanceof EntityWarden) {
			return false;
		}
		if (event.isIgnoredWhileSneaking() && source.isSneaking()) {
			return false;
		}
		return !(source instanceof EntityItem) || !dampensVibrations(Block.getBlockFromItem(((EntityItem) source).getEntityItem().getItem()));
	}

	private static boolean isWool(Block block) {
		return block.getMaterial() == Material.cloth && block.isOpaqueCube(); //Beds are made of the same material
	}

	private static boolean dampensVibrations(Block block) {
		return isWool(block) || block instanceof BlockCarpet;
	}

	/**
	 * A vibration is blocked if there is wool on the lines from all sides of the center of its block to the listener.
	 */
	private static boolean isOccluded(World world, int fromX, int fromY, int fromZ, int toX, int toY, int toZ) {
		Vec3 to = Vec3.createVectorHelper(toX + 0.5D, toY + 0.5D, toZ + 0.5D);
		for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
			Vec3 from = Vec3.createVectorHelper(fromX + 0.5D + dir.offsetX * 1.0E-5D, fromY + 0.5D + dir.offsetY * 1.0E-5D, fromZ + 0.5D + dir.offsetZ * 1.0E-5D);
			if (!isWoolInLine(world, from, to)) {
				return false;
			}
		}
		return true;
	}

	/**
	 * Visits all blocks on a line, no matter what shape they have.
	 */
	private static boolean isWoolInLine(World world, Vec3 from, Vec3 to) {
		int x = MathHelper.floor_double(from.xCoord);
		int y = MathHelper.floor_double(from.yCoord);
		int z = MathHelper.floor_double(from.zCoord);
		double distanceX = to.xCoord - from.xCoord;
		double distanceY = to.yCoord - from.yCoord;
		double distanceZ = to.zCoord - from.zCoord;
		int stepX = (int) Math.signum(distanceX);
		int stepY = (int) Math.signum(distanceY);
		int stepZ = (int) Math.signum(distanceZ);
		double deltaX = stepX == 0 ? Double.MAX_VALUE : stepX / distanceX;
		double deltaY = stepY == 0 ? Double.MAX_VALUE : stepY / distanceY;
		double deltaZ = stepZ == 0 ? Double.MAX_VALUE : stepZ / distanceZ;
		//How far along the line the next block of each axis starts, the line ends at 1
		double nextX = stepX == 0 ? Double.MAX_VALUE : deltaX * (stepX > 0 ? x + 1 - from.xCoord : from.xCoord - x);
		double nextY = stepY == 0 ? Double.MAX_VALUE : deltaY * (stepY > 0 ? y + 1 - from.yCoord : from.yCoord - y);
		double nextZ = stepZ == 0 ? Double.MAX_VALUE : deltaZ * (stepZ > 0 ? z + 1 - from.zCoord : from.zCoord - z);

		while (true) {
			if (world.blockExists(x, y, z) && isWool(world.getBlock(x, y, z))) {
				return true;
			}
			if (nextX > 1 && nextY > 1 && nextZ > 1) {
				return false;
			}
			if (nextX < nextY && nextX < nextZ) {
				x += stepX;
				nextX += deltaX;
			} else if (nextY < nextZ) {
				y += stepY;
				nextY += deltaY;
			} else {
				z += stepZ;
				nextZ += deltaZ;
			}
		}
	}
}
