package ganymedes01.etfuturum.items;

import com.google.common.collect.Multimap;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.core.handlers.MaceEventHandler;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * Does more damage the further its user falls before the hit, see {@link MaceEventHandler}.
 */
public class ItemMace extends BaseItem {

	private static final int DURABILITY = 500;
	private static final double DAMAGE = 5;

	public ItemMace() {
		super("mace");
		setMaxStackSize(1);
		setMaxDamage(DURABILITY);
		setFull3D();
	}

	@Override
	public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
		if (attacker instanceof EntityPlayerMP player && MaceEventHandler.canSmash(player)) {
			MaceEventHandler.smash(player, target, stack);
		}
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
		modifiers.put(SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName(), new AttributeModifier(field_111210_e/*itemModifierUUID*/, "Weapon modifier", DAMAGE, 0));
		return modifiers;
	}

	@Override
	public boolean getIsRepairable(ItemStack stack, ItemStack material) {
		return material != null && ModItems.BREEZE_ROD.isEnabled() && material.getItem() == ModItems.BREEZE_ROD.get();
	}

	@Override
	public int getItemEnchantability() {
		return 15;
	}

	@Override
	public EnumRarity getRarity(ItemStack stack) {
		return EnumRarity.epic;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerIcons(IIconRegister register) {
		itemIcon = register.registerIcon("mace");
	}
}
