package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.model.quad.SeaModels;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.List;

/**
 * The metadata is the type.
 */
public class BlockCoral extends BlockCoralPlant implements ISubBlocksBlock {

	private static final float[][] BOX = {{2, 0, 2, 14, 15, 14}};

	private final String[] types;

	public BlockCoral(boolean dead) {
		super(dead, dead ? "dead_coral" : "coral", CoralTypes.getNames("coral", dead));
		types = CoralTypes.getNames("coral", dead);
	}

	@Override
	protected Block getDeadBlock() {
		return ModBlocks.DEAD_CORAL.get();
	}

	@Override
	protected boolean canStay(World world, int x, int y, int z) {
		return canBlockStay(world, x, y, z);
	}

	@Override
	public boolean canBlockStay(World world, int x, int y, int z) {
		return world.isSideSolid(x, y - 1, z, ForgeDirection.UP);
	}

	@Override
	public int damageDropped(int meta) {
		return meta;
	}

	@Override
	protected float[][] getBoxes(IBlockAccess world, int x, int y, int z) {
		return BOX;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		return SeaModels.CROSS;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getModelIcon(int icon, int meta) {
		return super.getModelIcon(meta % types.length, meta);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		return getModelIcon(0, meta);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public String getItemIconName() {
		return null;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
		for (int type = 0; type < types.length; type++) {
			list.add(new ItemStack(item, 1, type));
		}
	}

	@Override
	public IIcon[] getIcons() {
		return null; //Only used by blocks that extend BaseSubtypesBlock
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
