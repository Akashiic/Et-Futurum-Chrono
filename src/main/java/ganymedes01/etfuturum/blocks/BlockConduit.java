package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.tileentities.TileEntityConduit;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/**
 * The tile entity has all its functions and its renderer draws it.
 */
public class BlockConduit extends BlockQuadModel {

	private static final float[][] BOX = {{5, 5, 5, 11, 11, 11}};
	private static final QuadModel EMPTY_MODEL = new QuadModel();

	public BlockConduit() {
		super(Material.coral, "conduit", "conduit");
		setHardness(3.0F);
		setLightLevel(1);
		setBlockSound(Block.soundTypePiston);
	}

	@Override
	public boolean hasTileEntity(int meta) {
		return true;
	}

	@Override
	public TileEntity createTileEntity(World world, int meta) {
		return new TileEntityConduit();
	}

	@Override
	public int getMobilityFlag() {
		return 2; //Pistons can't move it
	}

	@Override
	protected float[][] getBoxes(IBlockAccess world, int x, int y, int z) {
		return BOX;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		return EMPTY_MODEL;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public String getItemIconName() {
		return null;
	}
}
