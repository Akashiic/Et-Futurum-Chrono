package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.model.quad.SeaModels;
import ganymedes01.etfuturum.shapes.PlantOffset;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.ArrayList;

/**
 * Two blocks high, the upper half is the block that has the same block below it. It has no item, it grows from seagrass.
 */
public class BlockTallSeagrass extends BlockSeagrass {

	private static final float[][] LOWER_BOX = {{2, 0, 2, 14, 16, 14}};
	private static final float[][] UPPER_BOX = {{2, 0, 2, 14, 15, 14}};

	public BlockTallSeagrass() {
		super("tall_seagrass", "tall_seagrass_bottom", "tall_seagrass_top");
		setCreativeTab(null);
	}

	public static void place(World world, int x, int y, int z) {
		Block block = ModBlocks.TALL_SEAGRASS.get();
		world.setBlock(x, y, z, block, 0, 2);
		world.setBlock(x, y + 1, z, block, 0, 2);
		world.notifyBlocksOfNeighborChange(x, y, z, block);
		world.notifyBlocksOfNeighborChange(x, y + 1, z, block);
	}

	private boolean isUpper(IBlockAccess world, int x, int y, int z) {
		return world.getBlock(x, y - 1, z) == this;
	}

	@Override
	public boolean canBlockStay(World world, int x, int y, int z) {
		return isUpper(world, x, y, z) || world.getBlock(x, y + 1, z) == this && isGround(world, x, y - 1, z);
	}

	@Override
	public boolean func_149851_a/*canFertilize*/(World world, int x, int y, int z, boolean isClient) {
		return false;
	}

	@Override
	public ArrayList<ItemStack> onSheared(ItemStack item, IBlockAccess world, int x, int y, int z, int fortune) {
		ArrayList<ItemStack> drops = super.onSheared(item, world, x, y, z, fortune);
		drops.addAll(super.onSheared(item, world, x, y, z, fortune));
		return drops;
	}

	@Override
	public Item getItem(World world, int x, int y, int z) {
		return ModBlocks.SEAGRASS.getItem();
	}

	@Override
	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
		return ModBlocks.SEAGRASS.newItemStack();
	}

	@Override
	protected float[][] getBoxes(IBlockAccess world, int x, int y, int z) {
		return isUpper(world, x, y, z) ? UPPER_BOX : LOWER_BOX;
	}

	@Override
	public PlantOffset getModelOffset() {
		return PlantOffset.HORIZONTAL;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		return isUpper(world, x, y, z) ? SeaModels.TALL_SEAGRASS_TOP : SeaModels.SEAGRASS;
	}
}
