package ganymedes01.etfuturum.enchantment;

import ganymedes01.etfuturum.ModEnchantments;
import ganymedes01.etfuturum.blocks.BlockFrostedIce;
import ganymedes01.etfuturum.configuration.configs.ConfigEnchantsPotions;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;

import java.util.Map;
import java.util.WeakHashMap;

public class FrostWalker extends Enchantment {

	private static final int MAX_RADIUS = 16;

	/** The block in which those who have boots with it were in the last tick, only on the server. */
	private static final Map<EntityLivingBase, ChunkCoordinates> LAST_BLOCKS = new WeakHashMap<>();

	public FrostWalker() {
		super(ConfigEnchantsPotions.frostWalkerID, 2, EnumEnchantmentType.armor_feet);
		Enchantment.addToBookList(this);
		setName("frost_walker");
	}

	@Override
	public int getMinEnchantability(int enchantmentLevel) {
		return enchantmentLevel * 10;
	}

	@Override
	public int getMaxEnchantability(int enchantmentLevel) {
		return this.getMinEnchantability(enchantmentLevel) + 15;
	}

	@Override
	public int getMaxLevel() {
		return 2;
	}

	/**
	 * No enchanting table gives it, not even to books.
	 */
	@Override
	public boolean canApplyAtEnchantingTable(ItemStack stack) {
		return false;
	}

	@Override
	public boolean canApplyTogether(Enchantment other) {
		return super.canApplyTogether(other) && other != ModEnchantments.depthStrider;
	}

	/**
	 * Freezes the water below when they come to another block. Only for the server.
	 */
	public static void onLivingUpdate(EntityLivingBase entity) {
		ItemStack boots = entity.getEquipmentInSlot(1);
		int level = boots == null ? 0 : EnchantmentHelper.getEnchantmentLevel(ModEnchantments.frostWalker.effectId, boots);
		if (level <= 0) {
			LAST_BLOCKS.remove(entity);
			return;
		}
		ChunkCoordinates block = new ChunkCoordinates(MathHelper.floor_double(entity.posX), MathHelper.floor_double(entity.boundingBox.minY), MathHelper.floor_double(entity.posZ));
		if (block.equals(LAST_BLOCKS.put(entity, block)) || !entity.onGround || entity.ridingEntity != null) {
			return;
		}
		if (!(entity instanceof EntityPlayer) && !entity.worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing")) {
			return;
		}
		BlockFrostedIce.freezeWater(entity, Math.min(MAX_RADIUS, 2 + level));
	}

	/**
	 * Books from the enchanting table never have it, only those that are found or bought.
	 */
	@Override
	public boolean isAllowedOnBooks() {
		return false;
	}
}
