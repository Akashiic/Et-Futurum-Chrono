package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Structure blocks leave it out when they save a structure, so the block that is there when the structure is loaded stays.
 */
public class BlockStructureVoid extends BaseBlock {

	private static final float MIN = 5 / 16.0F;
	private static final float MAX = 11 / 16.0F;

	public BlockStructureVoid() {
		super(Material.circuits);
		setHardness(0);
		setLightOpacity(0);
		setNames("structure_void");
		setBlockBounds(MIN, MIN, MIN, MAX, MAX, MAX);
		canBlockGrass = false;
	}

	@Override
	public boolean isReplaceable(IBlockAccess world, int x, int y, int z) {
		return true;
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
		return null;
	}

	@Override
	public Item getItemDropped(int meta, Random random, int fortune) {
		return null;
	}

	@Override
	public int getRenderType() {
		return -1;
	}

	@Override
	public boolean isOpaqueCube() {
		return false;
	}

	@Override
	public boolean renderAsNormalBlock() {
		return false;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public String getItemIconName() {
		return getTextureName();
	}
}
