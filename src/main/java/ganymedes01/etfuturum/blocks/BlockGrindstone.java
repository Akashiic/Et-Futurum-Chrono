package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.client.model.quad.FurnitureModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.core.utils.HorizontalFacing;
import ganymedes01.etfuturum.lib.GUIIDs;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * The metadata is the direction of the front, plus 4 on a wall or 8 on the ceiling.
 */
public class BlockGrindstone extends BlockQuadModel {

	private static final int WALL = 4;
	private static final int CEILING = 8;
	private static final float[][][][] BOXES = {
			HorizontalFacing.turnBoxes(new float[]{4, 4, 2, 12, 16, 14}, new float[]{2, 0, 6, 4, 9, 10}, new float[]{2, 7, 5, 4, 13, 11}, new float[]{12, 0, 6, 14, 9, 10}, new float[]{12, 7, 5, 14, 13, 11}),
			HorizontalFacing.turnBoxes(new float[]{4, 2, 0, 12, 14, 12}, new float[]{2, 6, 7, 4, 10, 16}, new float[]{2, 5, 3, 4, 11, 9}, new float[]{12, 6, 7, 14, 10, 16}, new float[]{12, 5, 3, 14, 11, 9}),
			HorizontalFacing.turnBoxes(new float[]{4, 0, 2, 12, 12, 14}, new float[]{2, 7, 6, 4, 16, 10}, new float[]{2, 3, 5, 4, 9, 11}, new float[]{12, 7, 6, 14, 16, 10}, new float[]{12, 3, 5, 14, 9, 11})
	};

	public BlockGrindstone() {
		super(Material.iron, "grindstone", "log_big_oak", "grindstone_pivot", "grindstone_round", "grindstone_side");
		setHardness(2.0F);
		setResistance(10.0F);
		setHarvestLevel("pickaxe", 0);
		setBlockSound(Block.soundTypePiston);
	}

	@Override
	public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
		return switch (side) {
			case 0 -> CEILING;
			case 1 -> 0;
			default -> WALL | HorizontalFacing.getFacing(ForgeDirection.getOrientation(side));
		};
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		int meta = world.getBlockMetadata(x, y, z);
		if ((meta & WALL) == 0) {
			world.setBlockMetadataWithNotify(x, y, z, meta & CEILING | (HorizontalFacing.getFacingTowards(placer) + 2 & 3), 3);
		}
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		if (!world.isRemote) {
			player.openGui(EtFuturum.instance, GUIIDs.GRINDSTONE, world, x, y, z);
		}
		return true;
	}

	@Override
	public int damageDropped(int meta) {
		return 0;
	}

	@Override
	public int getMobilityFlag() {
		return 2; //Pistons can't move it
	}

	@Override
	protected float[][] getBoxes(IBlockAccess world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		return BOXES[Math.min(meta >> 2, 2)][meta & 3];
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		return FurnitureModels.GRINDSTONE[Math.min(meta >> 2, 2)][meta & 3];
	}

	@Override
	public QuadModel getItemModel() {
		return FurnitureModels.GRINDSTONE[0][0];
	}
}
