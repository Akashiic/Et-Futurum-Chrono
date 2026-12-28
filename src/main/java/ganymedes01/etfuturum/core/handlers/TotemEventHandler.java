package ganymedes01.etfuturum.core.handlers;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.advancement.OverworldAdvancement;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.network.TotemMessage;
import ganymedes01.etfuturum.offhand.OtherHand;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.stats.StatList;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Totems of undying save who holds them. It uses the event of the death, so that armor and other mods can lower the damage first.
 */
public final class TotemEventHandler {

	public static final TotemEventHandler INSTANCE = new TotemEventHandler();

	private static final int EFFECT_RANGE = 64;

	/** They get the effects at the end of the tick, as the damage can come from an effect while the game goes through all of them. */
	private final List<EntityLivingBase> saved = new ArrayList<>();
	private EntityLivingBase dying;

	private TotemEventHandler() {
	}

	@SubscribeEvent
	public void onServerTick(TickEvent.ServerTickEvent event) {
		if (event.phase != TickEvent.Phase.END || saved.isEmpty()) {
			return;
		}
		for (EntityLivingBase entity : saved) {
			if (entity.isEntityAlive()) {
				entity.clearActivePotions();
				entity.addPotionEffect(new PotionEffect(Potion.regeneration.id, 900, 1));
				entity.addPotionEffect(new PotionEffect(Potion.field_76444_x/*absorption*/.id, 100, 1));
				entity.addPotionEffect(new PotionEffect(Potion.fireResistance.id, 800));
			}
		}
		saved.clear();
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public void onDeath(LivingDeathEvent event) {
		EntityLivingBase entity = event.entityLiving;
		if (entity.worldObj.isRemote || event.source.canHarmInCreative()) {
			return;
		}
		LivingHurtEvent lastHit = new LivingHurtEvent(entity, event.source, entity.getMaxHealth());
		dying = entity;
		try {
			ServerEventHandler.INSTANCE.handleTotemCheck(entity, lastHit);
		} finally {
			dying = null;
		}
		if (!lastHit.isCanceled()) {
			return;
		}
		event.setCanceled(true);
		entity.setHealth(Math.max(entity.getMaxHealth() * ConfigFunctions.totemHealPercent / 100F, 0.5F));
		saved.add(entity);
		VibrationManager.emit(VibrationEvent.ITEM_INTERACT_FINISH, entity);
		EtFuturum.networkWrapper.sendToAllAround(new TotemMessage(entity.getEntityId()), new TargetPoint(entity.dimension, entity.posX, entity.posY, entity.posZ, EFFECT_RANGE));
	}

	/**
	 * Cancels the event if a totem was used. Does nothing for a hit that is not yet known to kill.
	 */
	void checkTotem(EntityLivingBase entity, LivingHurtEvent event) {
		if (entity == dying && useTotem(entity)) {
			event.setCanceled(true);
		}
	}

	private static boolean isTotem(ItemStack stack) {
		return stack != null && stack.stackSize > 0 && stack.getItem() == ModItems.TOTEM_OF_UNDYING.get();
	}

	/**
	 * @return If there was a totem in one of the hands
	 */
	private static boolean useTotem(EntityLivingBase entity) {
		if (!(entity instanceof EntityPlayer player)) {
			if (!isTotem(entity.getHeldItem())) {
				return false;
			}
			entity.setCurrentItemOrArmor(0, takeOne(entity.getHeldItem()));
			return true;
		}
		if (isTotem(player.getHeldItem())) {
			player.inventory.setInventorySlotContents(player.inventory.currentItem, takeOne(player.getHeldItem()));
		} else if (isTotem(OtherHand.get(player))) {
			OtherHand.set(player, takeOne(OtherHand.get(player)));
		} else {
			return false;
		}
		player.addStat(StatList.objectUseStats[Item.getIdFromItem(ModItems.TOTEM_OF_UNDYING.get())], 1);
		OverworldAdvancement.TOTEM_OF_UNDYING.award(player);
		return true;
	}

	private static ItemStack takeOne(ItemStack stack) {
		if (stack.stackSize <= 1) {
			return null;
		}
		ItemStack rest = stack.copy();
		rest.stackSize--;
		return rest;
	}
}
