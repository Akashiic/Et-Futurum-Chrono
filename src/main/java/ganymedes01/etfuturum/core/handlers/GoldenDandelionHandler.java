package ganymedes01.etfuturum.core.handlers;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.entities.EntityTadpole;
import ganymedes01.etfuturum.core.utils.NamedParticles;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.event.entity.player.EntityInteractEvent;

import java.util.Random;

/**
 * A golden dandelion stops the growth of a baby animal, another one lets it grow again.
 */
public class GoldenDandelionHandler {

	public static final GoldenDandelionHandler INSTANCE = new GoldenDandelionHandler();

	private static final String LOCKED_TAG = "etfuturumAgeLocked";
	private static final String USE_TIME_TAG = "etfuturumAgeLockTime";
	private static final int BABY_AGE = -24000;
	private static final int COOLDOWN = 40;

	private GoldenDandelionHandler() {
	}

	/**
	 * @return If the mob doesn't grow
	 */
	public static boolean isLocked(Entity entity) {
		return entity.getEntityData().getBoolean(LOCKED_TAG);
	}

	public static void setLocked(Entity entity, boolean locked) {
		entity.getEntityData().setBoolean(LOCKED_TAG, locked);
	}

	@SubscribeEvent(priority = EventPriority.HIGH)
	public void onEntityInteract(EntityInteractEvent event) {
		ItemStack stack = event.entityPlayer.getCurrentEquippedItem();
		if (stack == null || stack.getItem() != ModBlocks.GOLDEN_DANDELION.getItem() || event.target instanceof EntityVillager || event.target instanceof EntityHorse horse && horse.func_110256_cu/*isUndead*/()
				|| !(event.target instanceof EntityAgeable) && !(event.target instanceof EntityTadpole)) {
			return;
		}
		EntityLiving animal = (EntityLiving) event.target;
		if (!animal.isChild() || !animal.isEntityAlive()) {
			return;
		}
		event.setCanceled(true);
		World world = animal.worldObj;
		if (world.isRemote) {
			event.entityPlayer.swingItem();
			return;
		}
		NBTTagCompound data = animal.getEntityData();
		long time = world.getTotalWorldTime();
		if (data.hasKey(USE_TIME_TAG) && Math.abs(time - data.getLong(USE_TIME_TAG)) < COOLDOWN) {
			return;
		}
		boolean locked = !isLocked(animal);
		setLocked(animal, locked);
		data.setLong(USE_TIME_TAG, time);
		if (animal instanceof EntityTadpole tadpole) {
			tadpole.setAge(0);
		} else {
			((EntityAgeable) animal).setGrowingAge(BABY_AGE);
		}
		if (locked) {
			animal.func_110163_bv/*enablePersistence*/();
		}
		if (!event.entityPlayer.capabilities.isCreativeMode && --stack.stackSize <= 0) {
			event.entityPlayer.destroyCurrentEquippedItem();
		}
		world.playSoundAtEntity(animal, Reference.MODERN_ASSET_VER + (locked ? ":item.golden_dandelion.use" : ":item.golden_dandelion.unuse"), 1.0F, 1.0F);
	}

	@SubscribeEvent
	public void onLivingUpdate(LivingUpdateEvent event) {
		if (event.entity.worldObj.isRemote || !(event.entity instanceof EntityAgeable) && !(event.entity instanceof EntityTadpole)) {
			return;
		}
		EntityLivingBase animal = event.entityLiving;
		if (!animal.isChild()) {
			return;
		}
		if (animal instanceof EntityAgeable ageable && isLocked(animal)) {
			ageable.setGrowingAge(BABY_AGE);
		}
		NBTTagCompound data = animal.getEntityData();
		if (data.hasKey(USE_TIME_TAG)) {
			long time = animal.worldObj.getTotalWorldTime() - data.getLong(USE_TIME_TAG);
			if (time >= 0 && time < COOLDOWN && time % 2 == 0) {
				spawnParticle(animal, isLocked(animal));
			}
		}
	}

	private static void spawnParticle(EntityLivingBase animal, boolean locked) {
		Random random = animal.getRNG();
		double x = animal.posX + (random.nextDouble() * 2 - 1) * animal.width;
		double y = animal.boundingBox.minY + animal.height * (1 + random.nextDouble() * 0.2D) + (locked ? 0.2D : 0);
		double z = animal.posZ + (random.nextDouble() * 2 - 1) * animal.width;
		((WorldServer) animal.worldObj).func_147487_a/*spawnParticle*/(locked ? NamedParticles.PAUSE_GROWTH : NamedParticles.RESET_GROWTH, x, y, z, 1, 0, 0, 0, 0);
	}
}
