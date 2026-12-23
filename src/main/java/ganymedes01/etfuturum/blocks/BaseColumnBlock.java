package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;

/**
 * A block whose sides, top and bottom have different textures, and which can't be rotated. See {@link BasePillar} for the ones that can.
 */
public class BaseColumnBlock extends BaseBlock {

	private final String topTexture;
	private final String bottomTexture;
	private IIcon topIcon;
	private IIcon bottomIcon;

	public BaseColumnBlock(Material material, String name, String sideTexture, String topTexture, String bottomTexture) {
		super(material);
		setUnlocalizedNameWithPrefix(name);
		setBlockTextureName(sideTexture);
		this.topTexture = topTexture;
		this.bottomTexture = bottomTexture;
	}

	@Override
	public IIcon getIcon(int side, int meta) {
		return side == 0 ? bottomIcon : side == 1 ? topIcon : blockIcon;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		super.registerBlockIcons(reg);
		topIcon = reg.registerIcon(topTexture);
		bottomIcon = reg.registerIcon(bottomTexture);
	}
}
