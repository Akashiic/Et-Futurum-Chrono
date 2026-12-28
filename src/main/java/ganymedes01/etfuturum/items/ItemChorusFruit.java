package ganymedes01.etfuturum.items;

import ganymedes01.etfuturum.compat.CompatBelowCore;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.entities.EntityFox;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.storage.ItemCooldowns;
import net.minecraft.entity.EntityLivingBase;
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

	public static void teleport(EntityLivingBase eater) {
		World world = eater.worldObj;
		int minY = CompatBelowCore.getMinY(world);
		for (int i = 0; i < TRIES; i++) {
			double x = eater.posX + (eater.getRNG().nextDouble() - 0.5D) * DIAMETER;
			double y = MathHelper.clamp_double(eater.posY + (eater.getRNG().nextDouble() - 0.5D) * DIAMETER, minY, world.getActualHeight() - 1);
			double z = eater.posZ + (eater.getRNG().nextDouble() - 0.5D) * DIAMETER;
			if (eater.isRiding()) {
				eater.mountEntity(null);
			}
			if (teleportToGround(eater, x, y, z, minY)) {
				eater.fallDistance = 0;
				return;
			}
		}
	}

	/**
	 * @return If there is a place to stand on below that point, and nothing is in the way there
	 */
	private static boolean teleportToGround(EntityLivingBase eater, double x, double y, double z, int minY) {
		EnderTeleportEvent event = new EnderTeleportEvent(eater, x, y, z, 0);
		if (MinecraftForge.EVENT_BUS.post(event)) {
			return false;
		}
		World world = eater.worldObj;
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
		double oldX = eater.posX;
		double oldY = eater.posY;
		double oldZ = eater.posZ;
		AxisAlignedBB target = eater.boundingBox.getOffsetBoundingBox(event.targetX - oldX, targetY - oldY, event.targetZ - oldZ);
		if (!world.getCollidingBoundingBoxes(eater, target).isEmpty() || world.isAnyLiquid(target)) {
			return false;
		}
		eater.setPositionAndUpdate(event.targetX, targetY, event.targetZ);
		showPath((WorldServer) world, eater, oldX, oldY, oldZ);
		world.playSoundEffect(event.targetX, targetY, event.targetZ, Reference.MCAssetVer + (eater instanceof EntityFox ? ":entity.fox.teleport" : ":item.chorus_fruit.teleport"), 1.0F, 1.0F);
		return true;
	}

	private static void showPath(WorldServer world, EntityLivingBase eater, double oldX, double oldY, double oldZ) {
		for (int i = 0; i < PATH_STEPS; i++) {
			double part = i / (PATH_STEPS - 1.0D);
			world.func_147487_a/*spawnParticle*/("portal", oldX + (eater.posX - oldX) * part, oldY + (eater.posY - oldY) * part + eater.height / 2,
					oldZ + (eater.posZ - oldZ) * part, PARTICLES_PER_STEP, eater.width / 2, eater.height / 4, eater.width / 2, 0.1D);
		}
	}
}
