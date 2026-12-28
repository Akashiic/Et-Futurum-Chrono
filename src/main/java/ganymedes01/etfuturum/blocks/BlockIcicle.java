package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.model.quad.PlantModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.particle.CustomParticles;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.lib.RenderIDs;
import ganymedes01.etfuturum.shapes.PlantOffset;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Grows only downwards, and everything except for the block that holds it falls down if it is too warm.
 */
public class BlockIcicle extends BaseSpeleothem implements IQuadModelBlock {

	private static final int MAX_GROWTH_LENGTH = 4;
	private static final int MAX_LIGHT = 4;
	private static final float DRIP_CHANCE = 0.02F;
	private static final int SNOW_COLOR = 0xFFF9FEFE;

	@SideOnly(Side.CLIENT)
	private IIcon[] icons;
	@SideOnly(Side.CLIENT)
	private IIcon sideIcon;
	@SideOnly(Side.CLIENT)
	private IIcon topIcon;

	public BlockIcicle() {
		super(Material.packedIce, "icicle", ModSounds.soundIcicle);
		this.setHardness(0.5F);
		this.setHarvestLevel("pickaxe", 0);
	}

	@Override
	public PlantOffset getOffset() {
		return PlantOffset.NONE;
	}

	@Override
	protected Block getBlockToGrowOn() {
		return Blocks.packed_ice;
	}

	@Override
	protected int getMaxGrowthLength() {
		return MAX_GROWTH_LENGTH;
	}

	@Override
	public String getLandingSound() {
		return Reference.MODERN_ASSET_VER + ":block.icicle.land";
	}

	@Override
	protected boolean growsStalagmites() {
		return false;
	}

	@Override
	protected boolean canGrow(World world, int x, int y, int z) {
		return super.canGrow(world, x, y, z) && !wouldMelt(world, x, y, z);
	}

	private boolean wouldMelt(World world, int x, int y, int z) {
		return world.provider.isHellWorld || world.getSavedLightValue(EnumSkyBlock.Block, x, y, z) > MAX_LIGHT || isMagma(world, x, y - 1, z) || isMagma(world, x, y - 2, z);
	}

	private static boolean isMagma(World world, int x, int y, int z) {
		return ModBlocks.MAGMA.isEnabled() && world.getBlock(x, y, z) == ModBlocks.MAGMA.get();
	}

	/**
	 * @return true if the block behind it is not an icicle that points in the same direction
	 */
	private boolean isAttached(IBlockAccess world, int x, int y, int z, boolean hanging) {
		return !isSpeleothem(world, x, hanging ? y + 1 : y - 1, z, hanging);
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		if (!world.isRemote) {
			int meta = world.getBlockMetadata(x, y, z);
			boolean hanging = isHanging(meta);
			if (!isAttached(world, x, y, z, hanging) && wouldMelt(world, x, y, z)) {
				boolean tip = getThickness(meta) == TIP || getThickness(meta) == TIP_MERGE;
				if (!hanging || tip && !world.isAirBlock(x, y - 1, z)) {
					world.func_147480_a/*destroyBlock*/(x, y, z, true);
				} else {
					dropStalactite(world, x, y, z);
				}
				return;
			}
		}
		super.updateTick(world, x, y, z, random);
	}

	@Override
	public void onFallenUpon(World world, int x, int y, int z, Entity entity, float distance) {
		hurtFallenEntity(world, x, y, z, entity, distance);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void randomDisplayTick(World world, int x, int y, int z, Random random) {
		if (isUnmergedTip(world, x, y, z, true) && random.nextFloat() <= DRIP_CHANCE) {
			CustomParticles.spawnFallingDustParticle(world, x + 0.5D, y + 0.25D, z + 0.5D, SNOW_COLOR);
		}
	}

	@Override
	public int getRenderType() {
		return RenderIDs.QUAD_MODEL_2D_ITEM;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		boolean hanging = isHanging(world.getBlockMetadata(x, y, z));
		if (isAttached(world, x, y, z, hanging)) {
			return hanging ? PlantModels.ICICLE_HANGING_ATTACHED : PlantModels.ICICLE_STANDING_ATTACHED;
		}
		return hanging ? PlantModels.ICICLE_HANGING : PlantModels.ICICLE_STANDING;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getModelIcon(int icon, int meta) {
		if (icon == 1) {
			return sideIcon;
		}
		return icon == 2 ? topIcon : getIcon(0, meta);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		return icons[getThickness(meta)];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		icons = new IIcon[] {
				reg.registerIcon(getTextureName() + "_tip"),
				reg.registerIcon(getTextureName() + "_frustum"),
				reg.registerIcon(getTextureName() + "_middle"),
				reg.registerIcon(getTextureName() + "_base"),
				reg.registerIcon(getTextureName() + "_tip_merge")
		};
		sideIcon = reg.registerIcon(getTextureName() + "_side");
		topIcon = reg.registerIcon(getTextureName() + "_top");
		blockIcon = icons[0];
	}
}
