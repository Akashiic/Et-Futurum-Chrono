package ganymedes01.etfuturum.core.handlers;

import com.google.common.collect.ImmutableSet;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.advancement.OverworldAdvancement;
import ganymedes01.etfuturum.blocks.BlockPowderSnow;
import ganymedes01.etfuturum.items.ItemWolfArmor;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.PlaySoundAtEntityEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.EntityInteractEvent;

import java.lang.ref.WeakReference;
import java.util.Set;

/**
 * The armor of tamed wolves takes the damage until it breaks. It is in the slot for chestplates, so vanilla saves it, sends it to the clients and drops it.
 */
public class WolfArmorHandler {

	public static final WolfArmorHandler INSTANCE = new WolfArmorHandler();

	private static final int ARMOR_SLOT = 3;
	private static final float ALWAYS_DROP = 2;
	private static final int REPAIR = ItemWolfArmor.DURABILITY / 8;
	/** How much of it has to be left to not look worse. */
	private static final float[] CRACK_LEVELS = {0.95F, 0.69F, 0.32F};
	private static final Set<String> BYPASSING_DAMAGE = ImmutableSet.of("inWall", "drown", "starve", "thorns", "wither", "dryout", BlockPowderSnow.FREEZE.getDamageType());

	/** The one whose armor has just been hit, its next sound is the one of the armor. */
	private WeakReference<EntityWolf> hitWolf;

	private WolfArmorHandler() {
	}

	/**
	 * @return null if it doesn't wear any
	 */
	public static ItemStack getArmor(EntityWolf wolf) {
		ItemStack stack = wolf.getEquipmentInSlot(ARMOR_SLOT);
		return stack != null && stack.getItem() instanceof ItemWolfArmor ? stack : null;
	}

	public static boolean canWearArmor(EntityWolf wolf) {
		return wolf.isEntityAlive() && wolf.isTamed() && !wolf.isChild() && wolf.getEquipmentInSlot(ARMOR_SLOT) == null;
	}

	/**
	 * Puts on one of the stack, without taking it from there.
	 */
	public static void equip(EntityWolf wolf, ItemStack stack) {
		ItemStack armor = stack.copy();
		armor.stackSize = 1;
		wolf.setCurrentItemOrArmor(ARMOR_SLOT, armor);
		wolf.setEquipmentDropChance(ARMOR_SLOT, ALWAYS_DROP);
		playSound(wolf, "item.armor.equip_wolf");
		VibrationManager.emit(VibrationEvent.EQUIP, wolf);
	}

	/**
	 * @return 0 if it looks new, up to 3
	 */
	public static int getCracks(ItemStack armor) {
		float left = 1 - (float) armor.getItemDamage() / armor.getMaxDamage();
		int cracks = 0;
		for (float level : CRACK_LEVELS) {
			if (left < level) {
				cracks++;
			}
		}
		return cracks;
	}

	private static void playSound(EntityWolf wolf, String sound) {
		wolf.playSound(Reference.MCAssetVer + ":" + sound, 1, 1);
	}

	@SubscribeEvent
	public void onInteract(EntityInteractEvent event) {
		ItemStack held = event.entityPlayer.getHeldItem();
		if (held != null && event.target instanceof EntityWolf wolf && wolf.isTamed() && wolf.func_152114_e/*isOwner*/(event.entityPlayer) && useItem(wolf, event.entityPlayer, held)) {
			event.setCanceled(true);
		}
	}

	private static boolean useItem(EntityWolf wolf, EntityPlayer player, ItemStack held) {
		ItemStack armor = getArmor(wolf);
		boolean isServer = !wolf.worldObj.isRemote;
		if (held.getItem() instanceof ItemWolfArmor && canWearArmor(wolf)) {
			if (isServer) {
				equip(wolf, held);
				consume(player, held);
			}
			return true;
		}
		if (armor == null) {
			return false;
		}
		if (held.getItem() instanceof ItemShears && !player.isSneaking()) {
			if (isServer) {
				wolf.setCurrentItemOrArmor(ARMOR_SLOT, null);
				wolf.entityDropItem(armor, 0.5F);
				playSound(wolf, "item.armor.unequip_wolf");
				VibrationManager.emit(VibrationEvent.UNEQUIP, wolf);
				OverworldAdvancement.REMOVE_WOLF_ARMOR.award(player);
				held.damageItem(1, player);
				if (held.stackSize <= 0) {
					player.destroyCurrentEquippedItem();
				}
			}
			return true;
		}
		if (held.getItem() == ModItems.ARMADILLO_SCUTE.get() && wolf.isSitting() && armor.isItemDamaged()) {
			if (isServer) {
				armor.setItemDamage(Math.max(0, armor.getItemDamage() - REPAIR));
				if (!armor.isItemDamaged()) {
					OverworldAdvancement.REPAIR_WOLF_ARMOR.award(player);
				}
				playSound(wolf, "item.wolf_armor.repair");
				consume(player, held);
			}
			return true;
		}
		return false;
	}

	private static void consume(EntityPlayer player, ItemStack held) {
		if (!player.capabilities.isCreativeMode && --held.stackSize <= 0) {
			player.destroyCurrentEquippedItem();
		}
	}

	private static boolean bypassesArmor(DamageSource source) {
		return source.canHarmInCreative() || source.isMagicDamage() || BYPASSING_DAMAGE.contains(source.getDamageType());
	}

	@SubscribeEvent(priority = EventPriority.LOW)
	public void onHurt(LivingHurtEvent event) {
		if (event.entityLiving.worldObj.isRemote || !(event.entityLiving instanceof EntityWolf wolf) || event.ammount <= 0) {
			return;
		}
		hitWolf = null;
		ItemStack armor = getArmor(wolf);
		if (armor == null || bypassesArmor(event.source)) {
			return;
		}
		event.setCanceled(true);
		int cracks = getCracks(armor);
		boolean broke = armor.attemptDamageItem(MathHelper.ceiling_float_int(event.ammount), wolf.getRNG()) || armor.getItemDamage() >= armor.getMaxDamage();
		if (broke) {
			wolf.setCurrentItemOrArmor(ARMOR_SLOT, null);
			playSound(wolf, "item.wolf_armor.break");
		} else {
			hitWolf = new WeakReference<>(wolf);
		}
		if (broke || getCracks(armor) != cracks) {
			if (!broke) {
				playSound(wolf, "item.wolf_armor.crack");
			}
			((WorldServer) wolf.worldObj).func_147487_a/*spawnParticle*/("iconcrack_" + Item.getIdFromItem(ModItems.ARMADILLO_SCUTE.get()) + "_0", wolf.posX, wolf.posY + 1, wolf.posZ, 20, 0.2D, 0.1D, 0.2D, 0.1D);
		}
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public void onHurtSound(PlaySoundAtEntityEvent event) {
		if (hitWolf != null && event.entity == hitWolf.get() && "mob.wolf.hurt".equals(event.name)) {
			event.name = Reference.MCAssetVer + ":item.wolf_armor.damage";
			hitWolf = null;
		}
	}
}
