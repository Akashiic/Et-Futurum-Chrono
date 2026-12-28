package ganymedes01.etfuturum.core.handlers;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.advancement.OverworldAdvancement;
import ganymedes01.etfuturum.ducks.IItemUser;
import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;
import ganymedes01.etfuturum.entities.EntityCrossbowArrow;
import ganymedes01.etfuturum.entities.EntityWarden;
import ganymedes01.etfuturum.entities.IBlockedByShield;
import ganymedes01.etfuturum.items.ItemShield;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.offhand.Offhand;
import ganymedes01.etfuturum.storage.EtFuturumPlayer;
import ganymedes01.etfuturum.storage.ItemCooldowns;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.Explosion;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.PlayerDestroyItemEvent;
import net.minecraftforge.event.world.ExplosionEvent;

/**
 * A raised shield stops all damage that comes from the half of the world that the player looks at.
 */
public final class ShieldEventHandler {

	public static final ShieldEventHandler INSTANCE = new ShieldEventHandler();

	private static final int RAISE_TICKS = 5;
	private static final int DISABLE_TICKS = 100;
	/** Weaker attacks don't wear the shield. */
	private static final float MIN_WEAR_DAMAGE = 3;

	/** Damage sources don't tell where an explosion is, but this event comes right before the damage. */
	private Explosion lastExplosion;

	private ShieldEventHandler() {
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onExplosion(ExplosionEvent.Detonate event) {
		if (!event.world.isRemote) {
			lastExplosion = event.explosion;
		}
	}

	@SubscribeEvent(priority = EventPriority.HIGH)
	public void onAttack(LivingAttackEvent event) {
		if (!(event.entityLiving instanceof EntityPlayer player) || player.worldObj.isRemote || player.getHealth() <= 0 || player.isEntityInvulnerable()
				|| player.capabilities.disableDamage && !event.source.canHarmInCreative()) {
			return;
		}
		ItemStack shield = getRaisedShield(player);
		float damage = scaleByDifficulty(player, event.source, event.ammount);
		if (shield == null || damage <= 0 || !canBlock(player, event.source)) {
			return;
		}
		event.setCanceled(true);
		if (event.source.isProjectile()) {
			OverworldAdvancement.DEFLECT_ARROW.award(player);
		}
		Entity direct = event.source.getSourceOfDamage();
		if (direct instanceof EntityArrow && direct.isBurning()) {
			//It sets its target on fire before it does damage
			player.extinguish();
		}
		EntityLivingBase attacker = direct instanceof EntityLivingBase living && !event.source.isProjectile() && !event.source.isExplosion() ? living : null;
		if (!EtFuturumPlayer.get(player).hasJustBlocked(player.worldObj.getTotalWorldTime(), damage)) {
			player.worldObj.playSoundAtEntity(player, Reference.MCAssetVer + ":item.shield.block", 1, 0.8F + player.worldObj.rand.nextFloat() * 0.4F);
			wear(player, shield, damage);
			if (attacker != null) {
				player.setRevengeTarget(attacker);
			}
			if (attacker instanceof IBlockedByShield mob) {
				mob.onBlocked(player);
			}
		}
		if (shield.stackSize > 0 && attacker != null && (attacker instanceof EntityWarden || isAxe(attacker.getHeldItem()))) {
			disable(player, shield);
		}
	}

	/**
	 * @return The shield, if it has been up long enough
	 */
	public static ItemStack getRaisedShield(EntityPlayer player) {
		ItemStack used = ((IItemUser) player).etfuturum$getUsedStack();
		return ItemShield.isShield(used) && used.getMaxItemUseDuration() - ((IItemUser) player).etfuturum$getUseTicksLeft() >= RAISE_TICKS ? used : null;
	}

	/**
	 * The event comes before the player does the same.
	 */
	private static float scaleByDifficulty(EntityPlayer player, DamageSource source, float damage) {
		if (!source.isDifficultyScaled()) {
			return damage;
		}
		EnumDifficulty difficulty = player.worldObj.difficultySetting;
		if (difficulty == EnumDifficulty.PEACEFUL) {
			return 0;
		}
		if (difficulty == EnumDifficulty.EASY) {
			float easyDamage = damage / 2 + 1;
			return ConfigMechanics.enableModernDifficultyDamage ? Math.min(easyDamage, damage) : easyDamage;
		}
		return difficulty == EnumDifficulty.HARD ? damage * 1.5F : damage;
	}

	private boolean canBlock(EntityPlayer player, DamageSource source) {
		if (source.isUnblockable() || source.isDamageAbsolute()) {
			return false;
		}
		Entity direct = source.getSourceOfDamage();
		if (direct instanceof EntityCrossbowArrow arrow && arrow.isPiercing()) {
			return false;
		}
		double x;
		double z;
		if (source.isExplosion() && lastExplosion != null) {
			x = lastExplosion.explosionX - player.posX;
			z = lastExplosion.explosionZ - player.posZ;
		} else if (direct != null) {
			x = direct.posX - player.posX;
			z = direct.posZ - player.posZ;
		} else {
			return false;
		}
		Vec3 look = Vec3.createVectorHelper(-MathHelper.sin(player.rotationYaw * (float) Math.PI / 180F), 0, MathHelper.cos(player.rotationYaw * (float) Math.PI / 180F));
		return x * look.xCoord + z * look.zCoord >= 0;
	}

	private static void wear(EntityPlayer player, ItemStack shield, float damage) {
		player.addStat(StatList.objectUseStats[Item.getIdFromItem(shield.getItem())], 1);
		if (damage < MIN_WEAR_DAMAGE) {
			return;
		}
		shield.damageItem(1 + MathHelper.floor_float(damage), player);
		if (shield.stackSize > 0) {
			return;
		}
		player.clearItemInUse();
		IInventory inventory = player.inventory;
		for (int i = 0; i < inventory.getSizeInventory(); i++) {
			if (inventory.getStackInSlot(i) == shield) {
				inventory.setInventorySlotContents(i, null);
			}
		}
		if (Offhand.get(player) == shield) {
			Offhand.set(player, null);
		}
		playBreakSound(player);
		MinecraftForge.EVENT_BUS.post(new PlayerDestroyItemEvent(player, shield));
	}

	private static boolean isAxe(ItemStack stack) {
		return stack != null && (stack.getItem() instanceof ItemAxe || stack.getItem().getToolClasses(stack).contains("axe"));
	}

	private static void disable(EntityPlayer player, ItemStack shield) {
		ItemCooldowns.start(player, shield.getItem(), DISABLE_TICKS);
		player.clearItemInUse();
		playBreakSound(player);
	}

	private static void playBreakSound(EntityPlayer player) {
		player.worldObj.playSoundAtEntity(player, Reference.MCAssetVer + ":item.shield.break", 0.8F, 0.8F + player.worldObj.rand.nextFloat() * 0.4F);
	}
}
