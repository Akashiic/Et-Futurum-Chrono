package ganymedes01.etfuturum.items;

import com.google.common.collect.Multimap;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModEnchantments;
import ganymedes01.etfuturum.compat.CompatBackhand;
import ganymedes01.etfuturum.compat.ModsList;
import ganymedes01.etfuturum.core.handlers.TridentEventHandler;
import ganymedes01.etfuturum.entities.EntityThrownTrident;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.world.World;

public class ItemTrident extends BaseItem {

	/** What a thrown one does. */
	public static final float THROWN_DAMAGE = 8;
	public static final int THROW_TICKS = 10;

	private static final int DURABILITY = 250;
	private static final int USE_DURATION = 72000;
	private static final double MELEE_DAMAGE = 8;
	private static final float THROW_SPEED = 2.5F;
	private static final float IMPALING_DAMAGE = 2.5F;

	public ItemTrident() {
		super("trident");
		setMaxStackSize(1);
		setMaxDamage(DURABILITY);
		setFull3D();
	}

	public static int getLevel(Enchantment enchantment, ItemStack stack) {
		return enchantment == null || stack == null ? 0 : EnchantmentHelper.getEnchantmentLevel(enchantment.effectId, stack);
	}

	/**
	 * What Impaling adds to the damage against this target.
	 */
	public static float getImpalingDamage(ItemStack stack, EntityLivingBase target) {
		return TridentEventHandler.isAquatic(target) ? getLevel(ModEnchantments.impaling, stack) * IMPALING_DAMAGE : 0;
	}

	private static boolean isAboutToBreak(ItemStack stack) {
		return stack.getItemDamage() >= stack.getMaxDamage();
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		if (!isAboutToBreak(stack) && (getLevel(ModEnchantments.riptide, stack) == 0 || player.isWet())) {
			player.setItemInUse(stack, getMaxItemUseDuration(stack));
		}
		return stack;
	}

	@Override
	public int getMaxItemUseDuration(ItemStack stack) {
		return USE_DURATION;
	}

	@Override
	public void onPlayerStoppedUsing(ItemStack stack, World world, EntityPlayer player, int remaining) {
		if (USE_DURATION - remaining < THROW_TICKS || isAboutToBreak(stack)) {
			return;
		}
		int riptide = getLevel(ModEnchantments.riptide, stack);
		if (riptide > 0) {
			if (player.isWet() && !player.isRiding()) {
				stack.damageItem(1, player);
				player.addStat(StatList.objectUseStats[Item.getIdFromItem(this)], 1);
				TridentEventHandler.INSTANCE.startSpinAttack(player, riptide);
			}
			return;
		}
		stack.damageItem(1, player);
		player.addStat(StatList.objectUseStats[Item.getIdFromItem(this)], 1);
		ItemStack thrown = stack.copy();
		if (!player.capabilities.isCreativeMode && !removeFromInventory(player, stack)) {
			return;
		}
		if (!world.isRemote) {
			EntityThrownTrident trident = new EntityThrownTrident(world, player, thrown, THROW_SPEED);
			if (player.capabilities.isCreativeMode) {
				trident.canBePickedUp = 2;
			}
			world.spawnEntityInWorld(trident);
			world.playSoundAtEntity(trident, Reference.MCAssetVer + ":item.trident.throw", 1, 1);
		}
	}

	/**
	 * It is not always in the selected slot, as that one can change in the same tick.
	 *
	 * @return If the player still had it
	 */
	private static boolean removeFromInventory(EntityPlayer player, ItemStack stack) {
		ItemStack[] slots = player.inventory.mainInventory;
		for (int slot = 0; slot < slots.length; slot++) {
			if (slots[slot] == stack) {
				player.inventory.setInventorySlotContents(slot, null);
				return true;
			}
		}
		if (ModsList.BACKHAND.isLoaded() && CompatBackhand.getOffhandItem(player) == stack) {
			CompatBackhand.setOffhandItem(player, null);
			return true;
		}
		return false;
	}

	@Override
	public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
		stack.damageItem(1, attacker);
		return true;
	}

	@Override
	public boolean onBlockDestroyed(ItemStack stack, World world, Block block, int x, int y, int z, EntityLivingBase entity) {
		if (block.getBlockHardness(world, x, y, z) != 0) {
			stack.damageItem(2, entity);
		}
		return true;
	}

	/**
	 * Like swords, it does not break blocks in creative mode.
	 */
	@Override
	public boolean onBlockStartBreak(ItemStack stack, int x, int y, int z, EntityPlayer player) {
		return player.capabilities.isCreativeMode || super.onBlockStartBreak(stack, x, y, z, player);
	}

	@Override
	public Multimap<String, AttributeModifier> getAttributeModifiers(ItemStack stack) {
		Multimap<String, AttributeModifier> modifiers = super.getAttributeModifiers(stack);
		modifiers.put(SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName(), new AttributeModifier(field_111210_e/*itemModifierUUID*/, "Weapon modifier", MELEE_DAMAGE, 0));
		return modifiers;
	}

	@Override
	public int getItemEnchantability() {
		return 1;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerIcons(IIconRegister register) {
		itemIcon = register.registerIcon("trident");
	}
}
