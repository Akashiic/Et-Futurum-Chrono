package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.core.utils.Utils;
import net.minecraft.block.BlockRotatedPillar;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import java.util.List;

/**
 * Up to 4 kinds of block that are placed along an axis, with the textures {@code <type>_side} and {@code <type>_top}.
 */
public class BasePillar extends BlockRotatedPillar implements ISubBlocksBlock {

	private final String[] types;
	private IIcon[] sideIcons;
	private IIcon[] topIcons;

	public BasePillar(Material material, String... types) {
		super(material);
		if (types.length > 4) {
			throw new IllegalArgumentException("Pillars can't have more than 4 subtypes! Tried to register a pillar with " + types.length);
		}
		this.types = types;
		setBlockName(Utils.getUnlocalisedName(types[0]));
		setCreativeTab(EtFuturum.creativeTabBlocks);
	}

	public BasePillar setBlockSound(SoundType type) {
		Utils.setBlockSound(this, type);
		return this;
	}

	@Override
	protected IIcon getSideIcon(int meta) {
		return sideIcons[meta % types.length];
	}

	@Override
	protected IIcon getTopIcon(int meta) {
		return topIcons[meta % types.length];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		sideIcons = new IIcon[types.length];
		topIcons = new IIcon[types.length];
		for (int i = 0; i < types.length; i++) {
			sideIcons[i] = reg.registerIcon(types[i] + "_side");
			topIcons[i] = reg.registerIcon(types[i] + "_top");
		}
		blockIcon = sideIcons[0];
	}

	@Override
	public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
		for (int i = 0; i < types.length; i++) {
			list.add(new ItemStack(item, 1, i));
		}
	}

	@Override
	public IIcon[] getIcons() {
		return sideIcons;
	}

	@Override
	public String[] getTypes() {
		return types;
	}

	@Override
	public String getNameFor(ItemStack stack) {
		return types[stack.getItemDamage() % types.length];
	}
}
