package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.DryFoliageColors;
import ganymedes01.etfuturum.client.model.quad.PlantModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.core.utils.HorizontalFacing;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

/**
 * Up to 4 leaves can be on the same block. The metadata is their direction * 4, plus the number of leaves - 1.
 */
public class BlockLeafLitter extends BlockSmallPlant {

	public BlockLeafLitter() {
		super("leaf_litter", ModSounds.soundLeafLitter, true, 16, 1);
		setHasItemTexture();
	}

	@Override
	public boolean canBlockStay(World world, int x, int y, int z) {
		return world.isSideSolid(x, y - 1, z, ForgeDirection.UP);
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		world.setBlockMetadataWithNotify(x, y, z, HorizontalFacing.getFacingTowards(placer) << 2, 2);
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		ItemStack stack = player.getHeldItem();
		//If there is no space for another one it would be replaced by it, so nothing else may happen
		return BlockPinkPetals.addSegment(this, world, x, y, z, player) || stack != null && stack.getItem() == Item.getItemFromBlock(this);
	}

	@Override
	public int quantityDropped(int meta, int fortune, Random random) {
		return (meta & 3) + 1;
	}

	@Override
	public int damageDropped(int meta) {
		return 0;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		return PlantModels.LEAF_LITTER[meta & 3][meta >> 2];
	}

	@Override
	public double getMaxModelOffset() {
		return 0;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public int colorMultiplier(IBlockAccess world, int x, int y, int z) {
		return DryFoliageColors.getColor(world, x, z);
	}
}
