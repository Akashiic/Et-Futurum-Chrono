package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;

/**
 * How far away a player can hit and click entities in the newest version.
 */
public final class EntityReach {

	public static final double SURVIVAL = 3;
	public static final double CREATIVE = 5;
	/** What the server allows on top of that, because both sides moved since the click. */
	private static final double SERVER_BUFFER = 3;

	private static final float OLD_BORDER = 0.1F;

	private EntityReach() {
	}

	/**
	 * Entities can only be hit where they are. The ones that change their border, like fireballs, keep it.
	 */
	public static float getBorder(float border) {
		return ConfigFunctions.enableModernEntityReach && border == OLD_BORDER ? 0 : border;
	}

	/**
	 * Measures from the eyes to the closest side of the entity, no matter if there is something in between.
	 */
	public static boolean canServerReach(EntityPlayer player, Entity entity) {
		if (entity.isDead) {
			return false;
		}
		double reach = (player.capabilities.isCreativeMode ? CREATIVE : SURVIVAL) + SERVER_BUFFER;
		AxisAlignedBB box = entity.boundingBox;
		double x = distance(player.posX, box.minX, box.maxX);
		double y = distance(player.posY + player.getEyeHeight(), box.minY, box.maxY);
		double z = distance(player.posZ, box.minZ, box.maxZ);
		return x * x + y * y + z * z < reach * reach;
	}

	private static double distance(double value, double min, double max) {
		return Math.max(Math.max(min - value, value - max), 0);
	}
}
