package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.model.quad.BambooFenceModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.lib.RenderIDs;
import net.minecraft.block.Block;
import net.minecraft.block.BlockWall;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

/**
 * The only fence gate with its own texture and shape.
 */
public class BlockBambooFenceGate extends BlockWoodFenceGate implements IQuadModelBlock {

	private static final int IN_WALL = 8;

	@SideOnly(Side.CLIENT)
	private IIcon modelIcon;

	public BlockBambooFenceGate(Block planks, int meta) {
		super("bamboo", planks, meta, true);
		setBlockTextureName("bamboo_fence_gate");
	}

	@Override
	public int getRenderType() {
		return FMLCommonHandler.instance().getEffectiveSide() == Side.CLIENT ? RenderIDs.QUAD_MODEL : super.getRenderType();
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z) & 7;
		boolean alongX = (meta & 1) == 0;
		boolean inWall = alongX ? world.getBlock(x - 1, y, z) instanceof BlockWall || world.getBlock(x + 1, y, z) instanceof BlockWall
				: world.getBlock(x, y, z - 1) instanceof BlockWall || world.getBlock(x, y, z + 1) instanceof BlockWall;
		return BambooFenceModels.GATE[inWall ? meta | IN_WALL : meta];
	}

	@Override
	public QuadModel getItemModel() {
		return BambooFenceModels.GATE_ITEM;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getModelIcon(int icon, int meta) {
		return modelIcon;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		return blockIcon;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		modelIcon = reg.registerIcon(getTextureName());
		blockIcon = reg.registerIcon(getTextureName() + "_particle");
	}
}
