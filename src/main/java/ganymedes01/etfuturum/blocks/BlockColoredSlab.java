package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.recipes.ModRecipes;
import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;

/**
 * Slabs for a block that has the 16 colors in its metadata. A slab only fits 8, so there are two of these for each base block.
 */
public class BlockColoredSlab extends BaseSlab {

	private final Block base;
	private final int firstColor;

	/**
	 * @param firstColor metadata of the first color in the base block, 0 or 8
	 * @param name       name of the base block, without the color
	 */
	public BlockColoredSlab(boolean isDouble, Material material, Block base, int firstColor, String name) {
		super(isDouble, material, getTypes(firstColor, name));
		this.base = base;
		this.firstColor = firstColor;
		setUnlocalizedNameWithPrefix(name + "_slab");
	}

	private static String[] getTypes(int firstColor, String name) {
		String[] types = new String[8];
		for (int i = 0; i < types.length; i++) {
			types[i] = ModRecipes.dye_names[firstColor + i] + "_" + name;
		}
		return types;
	}

	@Override
	public MapColor getMapColor(int meta) {
		return base.getMapColor(firstColor + meta % 8);
	}

	@Override
	public IIcon getIcon(int side, int meta) {
		return base.getIcon(side, firstColor + meta % 8);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		base.registerBlockIcons(reg); //The base block may not be registered
	}
}
