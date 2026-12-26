package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.core.utils.Utils;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.IShearable;

import java.util.ArrayList;
import java.util.Random;

public class BlockNetherSprouts extends BlockNetherPlant implements IShearable {

	public BlockNetherSprouts() {
		super(ModSounds.soundNetherSprouts, 0.75F, 0.1875F);
		setBlockName(Utils.getUnlocalisedName("nether_sprouts"));
		setBlockTextureName("nether_sprouts");
	}

	@Override
	public boolean isReplaceable(IBlockAccess world, int x, int y, int z) {
		return true;
	}

	@Override
	public boolean canReplace(World world, int x, int y, int z, int side, ItemStack stack) {
		//It gives way to other blocks, but not to itself
		return world.getBlock(x, y, z) != this && super.canReplace(world, x, y, z, side, stack);
	}

	@Override
	public int quantityDropped(Random random) {
		return 0;
	}

	@Override
	public boolean isShearable(ItemStack item, IBlockAccess world, int x, int y, int z) {
		return true;
	}

	@Override
	public ArrayList<ItemStack> onSheared(ItemStack item, IBlockAccess world, int x, int y, int z, int fortune) {
		ArrayList<ItemStack> ret = new ArrayList<>();
		ret.add(new ItemStack(this, 1, world.getBlockMetadata(x, y, z)));
		return ret;
	}

	@Override
	public String getItemIconName() {
		return getTextureName();
	}
}
