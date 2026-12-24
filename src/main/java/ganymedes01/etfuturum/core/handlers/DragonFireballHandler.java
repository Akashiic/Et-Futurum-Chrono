package ganymedes01.etfuturum.core.handlers;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.entities.EntityDragonBreath;
import ganymedes01.etfuturum.entities.EntityDragonFireball;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Fills bottles with dragon breath and lets dragons shoot fireballs.
 */
public class DragonFireballHandler {

	public static final DragonFireballHandler INSTANCE = new DragonFireballHandler();

	private static final double BOTTLE_RANGE = 2;
	private static final double SHOOTING_RANGE = 64;
	private static final double SHOOTING_ANGLE = Math.cos(Math.toRadians(10));
	private static final int CHECK_INTERVAL = 5;
	private static final int MIN_PAUSE = 200;
	private static final int RANDOM_PAUSE = 200;

	/** When each dragon may shoot again, by its age */
	private final Map<EntityDragon, Integer> nextShots = new WeakHashMap<>();

	private DragonFireballHandler() {
	}

	@SubscribeEvent
	public void onInteract(PlayerInteractEvent event) {
		EntityPlayer player = event.entityPlayer;
		World world = player.worldObj;
		ItemStack bottle = player.getHeldItem();
		if (world.isRemote || event.action != PlayerInteractEvent.Action.RIGHT_CLICK_AIR || !ModItems.DRAGON_BREATH.isEnabled() || bottle == null || bottle.getItem() != Items.glass_bottle) {
			return;
		}
		for (EntityDragonBreath breath : world.getEntitiesWithinAABB(EntityDragonBreath.class, player.boundingBox.expand(BOTTLE_RANGE, BOTTLE_RANGE, BOTTLE_RANGE))) {
			if (breath.isDead) {
				continue;
			}
			event.setCanceled(true);
			breath.takeBreath();
			world.playSoundAtEntity(player, Reference.MCAssetVer + ":item.bottle.fill_dragonbreath", 1.0F, 1.0F);
			fillBottle(player, bottle);
			return;
		}
	}

	private static void fillBottle(EntityPlayer player, ItemStack bottle) {
		ItemStack filled = ModItems.DRAGON_BREATH.newItemStack();
		if (!player.capabilities.isCreativeMode && --bottle.stackSize <= 0) {
			player.setCurrentItemOrArmor(0, filled);
		} else if (!player.inventory.addItemStackToInventory(filled)) {
			player.dropPlayerItemWithRandomChoice(filled, false);
		}
		player.inventoryContainer.detectAndSendChanges();
	}

	@SubscribeEvent
	public void onUpdate(LivingUpdateEvent event) {
		if (!ConfigEntities.enableDragonFireballAttack || event.entity.worldObj.isRemote || !(event.entity instanceof EntityDragon dragon)
				|| dragon.ticksExisted % CHECK_INTERVAL != 0 || !dragon.isEntityAlive() || dragon.dragonPartHead == null) {
			return;
		}
		Integer next = nextShots.get(dragon);
		if (next == null) {
			nextShots.put(dragon, dragon.ticksExisted + getPause(dragon));
		} else if (dragon.ticksExisted >= next) {
			EntityPlayer target = dragon.worldObj.getClosestVulnerablePlayerToEntity(dragon, SHOOTING_RANGE);
			if (target != null && isLookingAt(dragon, target) && dragon.canEntityBeSeen(target)) {
				shoot(dragon, target);
				nextShots.put(dragon, dragon.ticksExisted + getPause(dragon));
			}
		}
	}

	private static int getPause(EntityDragon dragon) {
		return MIN_PAUSE + dragon.getRNG().nextInt(RANDOM_PAUSE);
	}

	private static boolean isLookingAt(EntityDragon dragon, EntityPlayer target) {
		Vec3 aim = Vec3.createVectorHelper(target.posX - dragon.posX, 0, target.posZ - dragon.posZ).normalize();
		float yaw = dragon.rotationYaw * (float) Math.PI / 180;
		return aim.xCoord * MathHelper.sin(yaw) - aim.zCoord * MathHelper.cos(yaw) >= SHOOTING_ANGLE;
	}

	private static void shoot(EntityDragon dragon, EntityPlayer target) {
		double x = dragon.dragonPartHead.posX;
		double y = dragon.dragonPartHead.posY + dragon.dragonPartHead.height / 2 + 0.5D;
		double z = dragon.dragonPartHead.posZ;
		dragon.worldObj.spawnEntityInWorld(new EntityDragonFireball(dragon.worldObj, dragon, x, y, z, target.posX - x, target.boundingBox.minY + target.height / 2 - y, target.posZ - z));
		dragon.worldObj.playSoundAtEntity(dragon, Reference.MCAssetVer + ":entity.ender_dragon.shoot", 10.0F, (dragon.getRNG().nextFloat() - dragon.getRNG().nextFloat()) * 0.2F + 1.0F);
	}
}
