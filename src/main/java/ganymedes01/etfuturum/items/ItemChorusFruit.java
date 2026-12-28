package ganymedes01.etfuturum.items;

import ganymedes01.etfuturum.compat.CompatBelowCore;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.storage.ItemCooldowns;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.EnderTeleportEvent;

public class ItemChorusFruit extends BaseFood {

	private static final int COOLDOWN = 20;
	private static final int TRIES = 16;
	private static final double DIAMETER = 16;
	private static final int PATH_STEPS = 16;
	private static final int PARTICLES_PER_STEP = 8;

	public ItemChorusFruit() {
		super(4, 0.3F, false);
		setAlwaysEdible();
		setNames("chorus_fruit");
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		return ItemCooldowns.isActive(player, this) ? stack : super.onItemRightClick(stack, world, player);
	}

	@Override
	public ItemStack onEaten(ItemStack stack, World world, EntityPlayer player) {
		ItemStack result = super.onEaten(stack, world, player);
		if (ConfigFunctions.enableItemCooldowns) {
			ItemCooldowns.start(player, this, COOLDOWN);
		}
		if (!world.isRemote) {
			teleport(player);
		}
		return result;
	}

	private static void teleport(EntityPlayer player) {
		World world = player.worldObj;
		int minY = CompatBelowCore.getMinY(world);
		for (int i = 0; i < TRIES; i++) {
			double x = player.posX + (player.getRNG().nextDouble() - 0.5D) * DIAMETER;
			double y = MathHelper.clamp_double(player.posY + (player.getRNG().nextDouble() - 0.5D) * DIAMETER, minY, world.getActualHeight() - 1);
			double z = player.posZ + (player.getRNG().nextDouble() - 0.5D) * DIAMETER;
			if (player.isRiding()) {
				player.mountEntity(null);
			}
			if (teleportToGround(player, x, y, z, minY)) {
				player.fallDistance = 0;
				return;
			}
		}
	}

	/**
	 * @return If there is a place to stand on below that point, and nothing is in the way there
	 */
	private static boolean teleportToGround(EntityPlayer player, double x, double y, double z, int minY) {
		EnderTeleportEvent event = new EnderTeleportEvent(player, x, y, z, 0);
		if (MinecraftForge.EVENT_BUS.post(event)) {
			return false;
		}
		World world = player.worldObj;
		int blockX = MathHelper.floor_double(event.targetX);
		int blockZ = MathHelper.floor_double(event.targetZ);
		if (!world.blockExists(blockX, 0, blockZ)) {
			return false;
		}
		double targetY = event.targetY;
		int blockY = MathHelper.floor_double(targetY);
		while (blockY > minY && !world.getBlock(blockX, blockY - 1, blockZ).getMaterial().blocksMovement()) {
			blockY--;
			targetY--;
		}
		if (blockY <= minY) {
			return false;
		}
		double oldX = player.posX;
		double oldY = player.posY;
		double oldZ = player.posZ;
		AxisAlignedBB target = player.boundingBox.getOffsetBoundingBox(event.targetX - oldX, targetY - oldY, event.targetZ - oldZ);
		if (!world.getCollidingBoundingBoxes(player, target).isEmpty() || world.isAnyLiquid(target)) {
			return false;
		}
		player.setPositionAndUpdate(event.targetX, targetY, event.targetZ);
		showPath((WorldServer) world, player, oldX, oldY, oldZ);
		world.playSoundEffect(event.targetX, targetY, event.targetZ, Reference.MCAssetVer + ":item.chorus_fruit.teleport", 1.0F, 1.0F);
		return true;
	}

	private static void showPath(WorldServer world, EntityPlayer player, double oldX, double oldY, double oldZ) {
		for (int i = 0; i < PATH_STEPS; i++) {
			double part = i / (PATH_STEPS - 1.0D);
			world.func_147487_a/*spawnParticle*/("portal", oldX + (player.posX - oldX) * part, oldY + (player.posY - oldY) * part + player.height / 2,
					oldZ + (player.posZ - oldZ) * part, PARTICLES_PER_STEP, player.width / 2, player.height / 4, player.width / 2, 0.1D);
		}
	}
}
