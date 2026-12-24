package ganymedes01.etfuturum.items;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.blocks.itemblocks.ItemBlockBanner;
import ganymedes01.etfuturum.recipes.ModRecipes;
import ganymedes01.etfuturum.storage.ItemCooldowns;
import ganymedes01.etfuturum.tileentities.TileEntityBanner;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.oredict.OreDictionary;
import org.apache.commons.lang3.ArrayUtils;

import java.util.List;

/**
 * Its use action is none, because vanilla halves all damage while an item with the block action is used. See ShieldEventHandler.
 */
public class ItemShield extends BaseItem implements IChangesWhileUsed {

	/** The same as that of a banner. */
	public static final String TAG_BANNER = "BlockEntityTag";

	private static final int USE_DURATION = 72000;

	public ItemShield() {
		super("shield");
		setMaxStackSize(1);
		setMaxDamage(336);
		setFull3D();
	}

	public static boolean isShield(ItemStack stack) {
		return stack != null && stack.getItem() instanceof ItemShield;
	}

	public static boolean hasBanner(ItemStack shield) {
		return shield.hasTagCompound() && shield.getTagCompound().hasKey(TAG_BANNER, Constants.NBT.TAG_COMPOUND);
	}

	/**
	 * @return A copy of the shield with the color and the patterns of the banner
	 */
	public static ItemStack decorate(ItemStack shield, ItemStack banner) {
		ItemStack result = shield.copy();
		result.stackSize = 1;
		NBTTagCompound data = new NBTTagCompound();
		data.setInteger("Base", TileEntityBanner.getBaseColor(banner));
		if (TileEntityBanner.getPatterns(banner) > 0) {
			data.setTag("Patterns", banner.getTagCompound().getCompoundTag(TAG_BANNER).getTagList("Patterns", Constants.NBT.TAG_COMPOUND).copy());
		}
		result.setTagInfo(TAG_BANNER, data);
		return result;
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		if (!ItemCooldowns.isActive(player, this)) {
			player.setItemInUse(stack, getMaxItemUseDuration(stack));
		}
		return stack;
	}

	@Override
	public int getMaxItemUseDuration(ItemStack stack) {
		return USE_DURATION;
	}

	@Override
	public boolean getIsRepairable(ItemStack shield, ItemStack material) {
		return ArrayUtils.contains(OreDictionary.getOreIDs(material), OreDictionary.getOreID("plankWood"));
	}

	@Override
	public String getUnlocalizedName(ItemStack stack) {
		if (!hasBanner(stack)) {
			return super.getUnlocalizedName(stack);
		}
		return super.getUnlocalizedName(stack) + "." + ModRecipes.dye_names[stack.getTagCompound().getCompoundTag(TAG_BANNER).getInteger("Base") & 15];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack stack, EntityPlayer player, List<String> tooltip, boolean advanced) {
		if (hasBanner(stack)) {
			ItemBlockBanner.addPatternNames(stack, tooltip);
		}
	}

	/**
	 * It is drawn as a model, this is for the particles when it breaks.
	 */
	@Override
	@SideOnly(Side.CLIENT)
	public void registerIcons(IIconRegister reg) {
		itemIcon = reg.registerIcon("sign");
	}
}
