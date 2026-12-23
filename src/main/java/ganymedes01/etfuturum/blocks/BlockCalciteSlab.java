package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;

/**
 * The polished calcite slab has its own texture on the sides.
 */
public class BlockCalciteSlab extends BaseSlab {

	private static final int POLISHED = 1;

	@SideOnly(Side.CLIENT)
	private IIcon polishedSideIcon;

	public BlockCalciteSlab(boolean isDouble, Material material, String... names) {
		super(isDouble, material, names);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		super.registerBlockIcons(reg);
		polishedSideIcon = reg.registerIcon("polished_calcite_slab_side");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		return side > 1 && meta % 8 == POLISHED ? polishedSideIcon : super.getIcon(side, meta);
	}
}
