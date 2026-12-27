package ganymedes01.etfuturum;

import baubles.common.lib.PlayerHandler;
import ganymedes01.etfuturum.compat.ModsList;
import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import ganymedes01.etfuturum.configuration.configs.ConfigEnchantsPotions;
import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;
import ganymedes01.etfuturum.configuration.configs.ConfigModCompat;
import ganymedes01.etfuturum.enchantment.CrossbowEnchantment;
import ganymedes01.etfuturum.enchantment.Curse;
import ganymedes01.etfuturum.enchantment.DepthStrider;
import ganymedes01.etfuturum.enchantment.FrostWalker;
import ganymedes01.etfuturum.enchantment.Lunge;
import ganymedes01.etfuturum.enchantment.MaceEnchantment;
import ganymedes01.etfuturum.enchantment.Mending;
import ganymedes01.etfuturum.enchantment.SoulSpeed;
import ganymedes01.etfuturum.enchantment.SweepingEdge;
import ganymedes01.etfuturum.enchantment.SwiftSneak;
import ganymedes01.etfuturum.enchantment.TridentEnchantment;
import ganymedes01.etfuturum.offhand.OtherHand;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.event.entity.player.PlayerPickupXpEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

public class ModEnchantments {

	public static Enchantment frostWalker;
	public static Enchantment mending;
	public static Enchantment swiftSneak;
	public static Enchantment quickCharge;
	public static Enchantment multishot;
	public static Enchantment piercing;
	public static Enchantment loyalty;
	public static Enchantment riptide;
	public static Enchantment channeling;
	public static Enchantment impaling;
	public static Enchantment density;
	public static Enchantment breach;
	public static Enchantment windBurst;
	public static Enchantment lunge;
	public static Enchantment depthStrider;
	public static Enchantment soulSpeed;
	public static Enchantment bindingCurse;
	public static Enchantment vanishingCurse;
	public static Enchantment sweepingEdge;

	private static final Map<EntityLivingBase, double[]> prevMoveCache = new WeakHashMap<>();

	public static void init() {
		if (ConfigEnchantsPotions.enableFrostWalker)
			frostWalker = new FrostWalker();
		if (ConfigEnchantsPotions.enableMending)
			mending = new Mending();
		if (ConfigEnchantsPotions.enableSwiftSneak)
			swiftSneak = new SwiftSneak();
		if (ModItems.CROSSBOW.isEnabled()) {
			if (ConfigEnchantsPotions.enableQuickCharge)
				quickCharge = new CrossbowEnchantment(ConfigEnchantsPotions.quickChargeID, "quick_charge", 5, 3, 12, 20);
			if (ConfigEnchantsPotions.enableMultishot)
				multishot = new CrossbowEnchantment(ConfigEnchantsPotions.multishotID, "multishot", 2, 1, 20, 0);
			if (ConfigEnchantsPotions.enablePiercing)
				piercing = new CrossbowEnchantment(ConfigEnchantsPotions.piercingID, "piercing", 10, 4, 1, 10);
		}
		if (ModItems.TRIDENT.isEnabled()) {
			if (ConfigEnchantsPotions.enableLoyalty)
				loyalty = new TridentEnchantment(ConfigEnchantsPotions.loyaltyID, "loyalty", 5, 3, 12, 7);
			if (ConfigEnchantsPotions.enableRiptide)
				riptide = new TridentEnchantment(ConfigEnchantsPotions.riptideID, "riptide", 2, 3, 17, 7);
			if (ConfigEnchantsPotions.enableChanneling)
				channeling = new TridentEnchantment(ConfigEnchantsPotions.channelingID, "channeling", 1, 1, 25, 0);
			if (ConfigEnchantsPotions.enableImpaling)
				impaling = new TridentEnchantment(ConfigEnchantsPotions.impalingID, "impaling", 2, 5, 1, 8);
		}
		if (ModItems.MACE.isEnabled()) {
			if (ConfigEnchantsPotions.enableDensity)
				density = new MaceEnchantment(ConfigEnchantsPotions.densityID, "density", 5, 5, 5, 8, 20, false);
			if (ConfigEnchantsPotions.enableBreach)
				breach = new MaceEnchantment(ConfigEnchantsPotions.breachID, "breach", 2, 4, 15, 9, 50, false);
			if (ConfigEnchantsPotions.enableWindBurst)
				windBurst = new MaceEnchantment(ConfigEnchantsPotions.windBurstID, "wind_burst", 2, 3, 15, 9, 50, true);
		}
		if (ConfigBlocksItems.enableSpears && ConfigEnchantsPotions.enableLunge) {
			lunge = new Lunge();
		}
		if (ConfigEnchantsPotions.enableDepthStrider) {
			depthStrider = new DepthStrider();
		}
		if (ConfigEnchantsPotions.enableSoulSpeed) {
			soulSpeed = new SoulSpeed();
		}
		if (ConfigEnchantsPotions.enableBindingCurse) {
			bindingCurse = new Curse(ConfigEnchantsPotions.bindingCurseID, "binding_curse", true);
		}
		if (ConfigEnchantsPotions.enableVanishingCurse) {
			vanishingCurse = new Curse(ConfigEnchantsPotions.vanishingCurseID, "vanishing_curse", false);
		}
		if (ConfigMechanics.enableSweepAttack && ConfigEnchantsPotions.enableSweepingEdge)
			sweepingEdge = new SweepingEdge();
	}

	// Frost Walker logic
	public static void onLivingUpdate(EntityLivingBase entity) {
		if (entity.worldObj.isRemote)
			return;
		if (!ConfigEnchantsPotions.enableFrostWalker)
			return;

		ItemStack boots = entity.getEquipmentInSlot(1);
		int level = 0;
		if ((level = EnchantmentHelper.getEnchantmentLevel(frostWalker.effectId, boots)) > 0 && entity.onGround) {
			double[] prevCoords = prevMoveCache.get(entity);
			if (prevCoords == null || (Math.abs(prevCoords[0] - entity.posX) > 0.003D && Math.abs(prevCoords[1] - entity.posZ) > 0.003D)) {
				int x = (int) entity.posX;
				int y = (int) entity.posY;
				int z = (int) entity.posZ;

				int radius = Math.min(16, 2 + level);

				for (int i = -radius; i <= radius; i++) {
					for (int j = -radius; j <= radius; j++) {
						if (i * i + j * j <= radius * radius) {
							Block block = entity.worldObj.getBlock(x + i, y - 1, z + j);
							Block blockUp = entity.worldObj.getBlock(x + i, y, z + j);
							if (!blockUp.isNormalCube() && blockUp.getMaterial() != Material.water && (block == Blocks.water || block == Blocks.flowing_water)) {
								if (entity.worldObj.getEntitiesWithinAABBExcludingEntity(entity, AxisAlignedBB.getBoundingBox(x + i, y - 1, z + j, x + i + 1, y, z + j + 1)).isEmpty()) {
									entity.worldObj.setBlock(x + i, y - 1, z + j, ModBlocks.FROSTED_ICE.get());
								}
							}
						}
					}
				}
				prevMoveCache.put(entity, new double[]{entity.posX, entity.posZ});
			}
		} else {
			prevMoveCache.remove(entity);
		}
	}

	// Mending logic
	public static void onPlayerPickupXP(PlayerPickupXpEvent event) {
		EntityPlayer player = event.entityPlayer;
		EntityXPOrb orb = event.orb;
		if (player.worldObj.isRemote)
			return;
		if (!ConfigEnchantsPotions.enableMending)
			return;

		ArrayList<ItemStack> stacks = new ArrayList<>();
		stacks.add(player.getCurrentEquippedItem()); // held
		stacks.add(OtherHand.get(player));
		stacks.add(player.getEquipmentInSlot(1)); // boots
		stacks.add(player.getEquipmentInSlot(2)); // leggings
		stacks.add(player.getEquipmentInSlot(3)); // chestplate
		stacks.add(player.getEquipmentInSlot(4)); // helmet
		if (ModsList.BAUBLES.isLoaded() && ConfigModCompat.baublesMending) {
			ItemStack[] baubles = PlayerHandler.getPlayerBaubles(player).stackList;
			if (baubles != null) {
				Collections.addAll(stacks, baubles);
			}
		}

		for (ItemStack stack : stacks)
			if (stack != null && stack.getItemDamage() > 0 && EnchantmentHelper.getEnchantmentLevel(mending.effectId, stack) > 0) {
				Item item = stack.getItem();
				if (item == null || !item.isRepairable()) continue;
				int xp = orb.xpValue;
				while (xp > 0 && stack.getItemDamage() > 0) {
					stack.setItemDamage(stack.getItemDamage() - 2);
					xp--;
				}
				if (xp <= 0) {
					orb.setDead();
					event.setCanceled(true);
					return;
				}
			}
	}
}
