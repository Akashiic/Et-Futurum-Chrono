package ganymedes01.etfuturum.core.handlers;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.event.entity.player.EntityInteractEvent;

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

	@SubscribeEvent(priority = EventPriority.HIGH)
	public void onEntityInteract(EntityInteractEvent event) {
		ItemStack stack = event.entityPlayer.getCurrentEquippedItem();
		if (stack == null || stack.getItem() != ModBlocks.GOLDEN_DANDELION.getItem() || !(event.target instanceof EntityAgeable) || event.target instanceof EntityVillager) {
			return;
		}
		EntityAgeable animal = (EntityAgeable) event.target;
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
		boolean locked = !data.getBoolean(LOCKED_TAG);
		data.setBoolean(LOCKED_TAG, locked);
		data.setLong(USE_TIME_TAG, time);
		animal.setGrowingAge(BABY_AGE);
		if (locked) {
			animal.func_110163_bv/*enablePersistence*/();
		}
		if (!event.entityPlayer.capabilities.isCreativeMode && --stack.stackSize <= 0) {
			event.entityPlayer.destroyCurrentEquippedItem();
		}
		world.playSoundAtEntity(animal, Reference.MODERN_ASSET_VER + (locked ? ":item.golden_dandelion.use" : ":item.golden_dandelion.unuse"), 1.0F, 1.0F);
		((WorldServer) world).func_147487_a/*spawnParticle*/(locked ? "happyVillager" : "witchMagic", animal.posX, animal.posY + animal.height, animal.posZ, 12, animal.width / 2, 0.2D, animal.width / 2, 0);
	}

	@SubscribeEvent
	public void onLivingUpdate(LivingUpdateEvent event) {
		if (event.entity instanceof EntityAgeable animal && !animal.worldObj.isRemote && animal.getGrowingAge() < 0 && animal.getEntityData().getBoolean(LOCKED_TAG)) {
			animal.setGrowingAge(BABY_AGE);
		}
	}
}
