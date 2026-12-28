package ganymedes01.etfuturum.items;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.dispenser.DispenserBehaviourWolfArmor;
import net.minecraft.block.BlockDispenser;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants;

/**
 * Tamed wolves wear it, see {@link ganymedes01.etfuturum.core.handlers.WolfArmorHandler}. The color is stored like the one of leather armor.
 */
public class ItemWolfArmor extends BaseItem {

	public static final int DURABILITY = 64;
	public static final int NO_COLOR = -1;

	@SideOnly(Side.CLIENT)
	private IIcon overlay;

	public ItemWolfArmor() {
		super("wolf_armor");
		setMaxStackSize(1);
		setMaxDamage(DURABILITY);
		if (ConfigEntities.enableArmadillos) {
			BlockDispenser.dispenseBehaviorRegistry.putObject(this, new DispenserBehaviourWolfArmor());
		}
	}

	/**
	 * @return NO_COLOR if it was never dyed
	 */
	public static int getColor(ItemStack stack) {
		NBTTagCompound display = stack.hasTagCompound() ? stack.getTagCompound().getCompoundTag("display") : null;
		return display != null && display.hasKey("color", Constants.NBT.TAG_INT) ? display.getInteger("color") : NO_COLOR;
	}

	public static void setColor(ItemStack stack, int color) {
		if (!stack.hasTagCompound()) {
			stack.setTagCompound(new NBTTagCompound());
		}
		NBTTagCompound display = stack.getTagCompound().getCompoundTag("display");
		display.setInteger("color", color);
		stack.getTagCompound().setTag("display", display);
	}

	private static void removeColor(ItemStack stack) {
		NBTTagCompound display = stack.getTagCompound().getCompoundTag("display");
		display.removeTag("color");
		if (display.hasNoTags()) {
			stack.getTagCompound().removeTag("display");
		}
		if (stack.getTagCompound().hasNoTags()) {
			stack.setTagCompound(null);
		}
	}

	/**
	 * Water in a cauldron washes the color off.
	 */
	@Override
	public boolean onItemUseFirst(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
		return washInCauldron(stack, world, x, y, z);
	}

	public static boolean washInCauldron(ItemStack stack, World world, int x, int y, int z) {
		int water = world.getBlockMetadata(x, y, z);
		if (world.getBlock(x, y, z) != Blocks.cauldron || water == 0 || getColor(stack) == NO_COLOR) {
			return false;
		}
		if (!world.isRemote) {
			removeColor(stack);
			Blocks.cauldron.func_150024_a/*setWaterLevel*/(world, x, y, z, water - 1);
		}
		return !world.isRemote;
	}

	@Override
	public boolean getIsRepairable(ItemStack stack, ItemStack material) {
		return material.getItem() == ModItems.ARMADILLO_SCUTE.get();
	}

	@Override
	public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
		return false;
	}

	@Override
	public int getItemEnchantability() {
		return 0;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerIcons(IIconRegister register) {
		super.registerIcons(register);
		overlay = register.registerIcon(getIconString() + "_overlay");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public boolean requiresMultipleRenderPasses() {
		return true;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(ItemStack stack, int pass) {
		return pass == 1 && getColor(stack) != NO_COLOR ? overlay : itemIcon;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public int getColorFromItemStack(ItemStack stack, int pass) {
		return pass == 1 && getColor(stack) != NO_COLOR ? getColor(stack) : 0xFFFFFF;
	}
}
