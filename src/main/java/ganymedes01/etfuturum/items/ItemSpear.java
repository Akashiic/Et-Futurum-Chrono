package ganymedes01.etfuturum.items;

import com.google.common.collect.Multimap;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModEnchantments;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.spear.SpearCombat;
import ganymedes01.etfuturum.spear.SpearType;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

/**
 * Jabs everyone in a line, and does more damage the faster its user moves while it is held forward, see {@link SpearCombat}.
 */
public class ItemSpear extends BaseItem {

	public static final int USE_DURATION = 72000;

	private final SpearType type;
	@SideOnly(Side.CLIENT)
	private IIcon handIcon;

	public ItemSpear(SpearType type) {
		super(type.getName() + "_spear");
		this.type = type;
		setMaxStackSize(1);
		setMaxDamage(type.material.getMaxUses());
		setFull3D();
	}

	public static boolean isSpear(ItemStack stack) {
		return stack != null && stack.getItem() instanceof ItemSpear;
	}

	public SpearType getType() {
		return type;
	}

	public String getSound(String name) {
		return Reference.MCAssetVer + ":item." + (type == SpearType.WOODEN ? "spear_wood." : "spear.") + name;
	}

	public static int getLungeLevel(ItemStack stack) {
		return ModEnchantments.lunge == null ? 0 : EnchantmentHelper.getEnchantmentLevel(ModEnchantments.lunge.effectId, stack);
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		player.setItemInUse(stack, USE_DURATION);
		SpearCombat.startCharge(player);
		player.playSound(getSound("use"), 1, 1);
		return stack;
	}

	@Override
	public int getMaxItemUseDuration(ItemStack stack) {
		return USE_DURATION;
	}

	@Override
	public void onUsingTick(ItemStack stack, EntityPlayer player, int remaining) {
		if (!player.worldObj.isRemote) {
			SpearCombat.charge(player, stack, USE_DURATION - remaining);
		}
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
		float damage = type.material.getDamageVsEntity();
		if (damage > 0) {
			modifiers.put(SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName(), new AttributeModifier(field_111210_e/*itemModifierUUID*/, "Weapon modifier", damage, 0));
		}
		return modifiers;
	}

	@Override
	public boolean getIsRepairable(ItemStack stack, ItemStack material) {
		return type.isRepairedWith(material);
	}

	@Override
	public int getItemEnchantability() {
		return type.material.getEnchantability();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerIcons(IIconRegister register) {
		itemIcon = register.registerIcon(type.getName() + "_spear");
		handIcon = register.registerIcon(type.getName() + "_spear_in_hand");
	}

	@SideOnly(Side.CLIENT)
	public IIcon getHandIcon() {
		return handIcon;
	}
}
