package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.model.quad.TechnicalBlockModels;
import ganymedes01.etfuturum.core.utils.HorizontalFacing;
import ganymedes01.etfuturum.lib.RenderIDs;
import ganymedes01.etfuturum.tileentities.TileEntityJigsaw;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/**
 * Marks where the parts of a structure fit together. The metadata is the direction of the top for a front that points down, plus 4 for a front that
 * points up. With a horizontal front it is 8 plus the direction of the front.
 */
public class BlockJigsaw extends BlockOperator implements IQuadModelBlock {

	private static final int FRONT_DOWN = 0;
	private static final int FRONT_UP = 4;
	private static final int FRONT_HORIZONTAL = 8;

	@SideOnly(Side.CLIENT)
	private IIcon[] icons;

	public BlockJigsaw() {
		super("jigsaw");
	}

	public static boolean isVertical(int meta) {
		return meta < FRONT_HORIZONTAL;
	}

	@Override
	public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
		return switch (side) {
			case 0 -> FRONT_DOWN;
			case 1 -> FRONT_UP;
			case 2 -> FRONT_HORIZONTAL;
			case 3 -> FRONT_HORIZONTAL + 2;
			case 4 -> FRONT_HORIZONTAL + 3;
			default -> FRONT_HORIZONTAL + 1;
		};
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		int meta = world.getBlockMetadata(x, y, z);
		if (meta < FRONT_HORIZONTAL) {
			world.setBlockMetadataWithNotify(x, y, z, meta | (HorizontalFacing.getFacingTowards(placer) + 2 & 3), 3);
		}
		super.onBlockPlacedBy(world, x, y, z, placer, stack);
	}

	@Override
	public TileEntity createTileEntity(World world, int meta) {
		return new TileEntityJigsaw();
	}

	@Override
	public int getRenderType() {
		return RenderIDs.QUAD_MODEL;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		return TechnicalBlockModels.JIGSAW[world.getBlockMetadata(x, y, z) % TechnicalBlockModels.JIGSAW.length];
	}

	@Override
	public QuadModel getItemModel() {
		return TechnicalBlockModels.JIGSAW[FRONT_HORIZONTAL];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getModelIcon(int icon, int meta) {
		return icons[icon];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		return blockIcon;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		String[] names = {"side", "top", "bottom", "lock"};
		icons = new IIcon[names.length];
		for (int i = 0; i < names.length; i++) {
			icons[i] = reg.registerIcon("jigsaw_" + names[i]);
		}
		blockIcon = icons[0];
	}
}
