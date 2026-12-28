package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.items.ItemSuspiciousStew;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.WorldServer;

import java.util.ArrayList;

/**
 * What red and brown ones have in common. The brown ones are a mob of their own here.
 */
public class Mooshrooms {

	private static final String EFFECT_ID = "EffectId";
	private static final String EFFECT_DURATION = "EffectDuration";
	private static final int DEFAULT_DURATION = 160;
	private static final int MUSHROOMS = 5;
	private static final int MUTATION_CHANCE = 1024;

	private Mooshrooms() {
	}

	/**
	 * It keeps the effect when lightning turns it into the other kind.
	 */
	public static boolean hasEffect(EntityMooshroom mooshroom) {
		return mooshroom.getEntityData().getInteger(EFFECT_ID) > 0;
	}

	/**
	 * @return If the player did something with it
	 */
	public static boolean interact(EntityMooshroom mooshroom, EntityPlayer player) {
		ItemStack held = player.getHeldItem();
		if (held == null || mooshroom.isChild()) {
			return false;
		}
		if (held.getItem() == Items.bowl) {
			if (!mooshroom.worldObj.isRemote) {
				giveStew(mooshroom, player, held);
			}
			return true;
		}
		PotionEffect effect = mooshroom instanceof EntityBrownMooshroom ? EtFuturum.getSuspiciousStewEffect(held) : null;
		if (effect == null) {
			return false;
		}
		if (mooshroom.worldObj instanceof WorldServer world) {
			boolean full = hasEffect(mooshroom);
			world.func_147487_a/*spawnParticles*/(full ? "smoke" : "spell", mooshroom.posX, mooshroom.posY + mooshroom.height / 2, mooshroom.posZ, full ? 2 : 4,
					mooshroom.width / 4, 0, mooshroom.width / 4, 0);
			if (!full) {
				mooshroom.getEntityData().setInteger(EFFECT_ID, effect.getPotionID());
				mooshroom.getEntityData().setInteger(EFFECT_DURATION, effect.getDuration());
				if (!player.capabilities.isCreativeMode) {
					player.inventory.decrStackSize(player.inventory.currentItem, 1);
				}
				mooshroom.playSound(Reference.MCAssetVer + ":entity.mooshroom.eat", 2, 1);
			}
		}
		return true;
	}

	private static void giveStew(EntityMooshroom mooshroom, EntityPlayer player, ItemStack bowl) {
		ItemStack stew;
		if (hasEffect(mooshroom) && ModItems.SUSPICIOUS_STEW.isEnabled()) {
			stew = takeSuspiciousStew(mooshroom);
			mooshroom.playSound(Reference.MCAssetVer + ":entity.mooshroom.suspicious_milk", 1, 1);
		} else {
			stew = new ItemStack(Items.mushroom_stew);
		}
		if (!player.capabilities.isCreativeMode && --bowl.stackSize <= 0) {
			player.inventory.setInventorySlotContents(player.inventory.currentItem, stew);
		} else if (!player.inventory.addItemStackToInventory(stew) && stew.stackSize > 0) {
			player.dropPlayerItemWithRandomChoice(stew, false);
		}
		player.inventoryContainer.detectAndSendChanges();
	}

	private static ItemStack takeSuspiciousStew(EntityMooshroom mooshroom) {
		NBTTagCompound data = mooshroom.getEntityData();
		int duration = data.getInteger(EFFECT_DURATION);
		NBTTagCompound effect = new NBTTagCompound();
		effect.setInteger(ItemSuspiciousStew.stewEffect, data.getInteger(EFFECT_ID));
		effect.setInteger(ItemSuspiciousStew.stewEffectDuration, duration > 0 ? duration : DEFAULT_DURATION);
		data.removeTag(EFFECT_ID);
		data.removeTag(EFFECT_DURATION);
		NBTTagList effects = new NBTTagList();
		effects.appendTag(effect);
		ItemStack stew = ModItems.SUSPICIOUS_STEW.newItemStack(1, 0);
		stew.stackTagCompound = new NBTTagCompound();
		stew.stackTagCompound.setTag(ItemSuspiciousStew.effectsList, effects);
		return stew;
	}

	/**
	 * It becomes a normal cow with full health.
	 */
	public static ArrayList<ItemStack> shear(EntityMooshroom mooshroom, Block mushroom) {
		ArrayList<ItemStack> drops = new ArrayList<>();
		if (!(mooshroom.worldObj instanceof WorldServer world)) {
			return drops;
		}
		mooshroom.playSound(Reference.MCAssetVer + ":entity.mooshroom.shear", 1, 1);
		EntityCow cow = new EntityCow(world);
		if (MobConversion.convert(mooshroom, cow, null)) {
			world.func_147487_a/*spawnParticles*/("largeexplode", mooshroom.posX, mooshroom.posY + mooshroom.height / 2, mooshroom.posZ, 1, 0, 0, 0, 0);
			for (int i = 0; i < MUSHROOMS; i++) {
				drops.add(new ItemStack(mushroom));
			}
		}
		return drops;
	}

	public static boolean canMate(EntityMooshroom mooshroom, EntityAnimal other) {
		return other != mooshroom && other instanceof EntityMooshroom && ModernMobs.isKnown(other) && mooshroom.isInLove() && other.isInLove();
	}

	public static EntityMooshroom createChild(EntityMooshroom mooshroom, EntityMooshroom mate) {
		boolean brown = mooshroom instanceof EntityBrownMooshroom;
		boolean mateBrown = mate instanceof EntityBrownMooshroom;
		boolean childBrown;
		if (brown == mateBrown) {
			childBrown = brown != (mooshroom.getRNG().nextInt(MUTATION_CHANCE) == 0);
		} else {
			childBrown = mooshroom.getRNG().nextBoolean();
		}
		return childBrown && ConfigEntities.enableBrownMooshroom ? new EntityBrownMooshroom(mooshroom.worldObj) : new EntityMooshroom(mooshroom.worldObj);
	}
}
