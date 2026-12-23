package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.client.model.quad.FurnitureModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.lib.RenderIDs;
import net.minecraft.block.BlockBed;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import java.util.Random;

/**
 * A bed for one night that doesn't change where the player respawns.
 */
public class BlockStrawBed extends BlockBed implements IQuadModelBlock {

	private static final float FOOT_HEIGHT = 0.25F;
	private static final float HEAD_HEIGHT = 0.3125F;

	public BlockStrawBed() {
		disableStats();
		setHardness(0.2F);
		setBlockName(Utils.getUnlocalisedName("straw_bed"));
		setBlockTextureName("straw_bed");
		setCreativeTab(EtFuturum.creativeTabBlocks);
		Utils.setBlockSound(this, ModSounds.soundStrawBed);
		blockMaterial = Material.cloth;
	}

	/**
	 * Removes both halves without a drop.
	 */
	public void destroy(World world, int x, int y, int z) {
		if (world.getBlock(x, y, z) != this) {
			return;
		}
		int meta = world.getBlockMetadata(x, y, z);
		int[] offset = field_149981_a[getDirection(meta)];
		int otherX = isBlockHeadOfBed(meta) ? x - offset[0] : x + offset[0];
		int otherZ = isBlockHeadOfBed(meta) ? z - offset[1] : z + offset[1];
		world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MODERN_ASSET_VER + ":block.straw_bed.break_leave", 1, 1);
		//The foot drops the item when the head is gone, so it has to be the first
		if (isBlockHeadOfBed(meta)) {
			if (world.getBlock(otherX, y, otherZ) == this) {
				world.setBlockToAir(otherX, y, otherZ);
			}
			world.setBlockToAir(x, y, z);
		} else {
			world.setBlockToAir(x, y, z);
			if (world.getBlock(otherX, y, otherZ) == this) {
				world.setBlockToAir(otherX, y, otherZ);
			}
		}
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		if (!world.isRemote && (!world.provider.canRespawnHere() || world.getBiomeGenForCoords(x, z) == BiomeGenBase.hell)) {
			destroy(world, x, y, z);
			return true;
		}
		return super.onBlockActivated(world, x, y, z, player, side, hitX, hitY, hitZ);
	}

	@Override
	public boolean isBed(IBlockAccess world, int x, int y, int z, EntityLivingBase player) {
		return true;
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
		setBlockBounds(0, 0, 0, 1, isBlockHeadOfBed(world.getBlockMetadata(x, y, z)) ? HEAD_HEIGHT : FOOT_HEIGHT, 1);
	}

	@Override
	public Item getItemDropped(int meta, Random random, int fortune) {
		return isBlockHeadOfBed(meta) ? null : Item.getItemFromBlock(this);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public Item getItem(World world, int x, int y, int z) {
		return Item.getItemFromBlock(this);
	}

	@Override
	public int getRenderType() {
		return RenderIDs.QUAD_MODEL;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		return (isBlockHeadOfBed(meta) ? FurnitureModels.STRAW_BED_HEAD : FurnitureModels.STRAW_BED_FOOT)[getDirection(meta) + 2 & 3];
	}

	@Override
	public QuadModel getItemModel() {
		return FurnitureModels.STRAW_BED_ITEM;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getModelIcon(int icon, int meta) {
		return blockIcon;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		return blockIcon;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		blockIcon = reg.registerIcon("straw_bed");
	}
}
