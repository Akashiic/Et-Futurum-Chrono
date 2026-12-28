package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.model.quad.PlantModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.compat.CompatMisc;
import ganymedes01.etfuturum.core.utils.HorizontalFacing;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.entities.ProjectileHits;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.lib.RenderIDs;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFarmland;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

/**
 * The leaf tilts and lets entities fall if they stand on it for too long. The metadata is the direction plus the tilt * 4.
 */
public class BlockBigDripleaf extends Block implements IQuadModelBlock, IGrowable, IProjectileTarget {

	private static final int TILT_NONE = 0;
	private static final int TILT_UNSTABLE = 1;
	public static final int TILT_PARTIAL = 2;
	public static final int TILT_FULL = 3;
	private static final int[] TICKS_UNTIL_NEXT_TILT = {-1, 10, 10, 100};

	private static final int MIN_HEIGHT = 2;
	private static final int MAX_HEIGHT = 5;
	private static final double MIN_ENTITY_HEIGHT = 0.6875D;
	private static final String[] ICON_NAMES = {"top", "tip", "side", "stem"};

	@SideOnly(Side.CLIENT)
	private IIcon[] icons;

	public BlockBigDripleaf() {
		super(Material.plants);
		setBlockName(Utils.getUnlocalisedName("big_dripleaf"));
		setBlockTextureName("big_dripleaf");
		setHardness(0.1F);
		setHarvestLevel("axe", 0);
		Utils.setBlockSound(this, ModSounds.soundBigDripleaf);
		setCreativeTab(EtFuturum.creativeTabBlocks);
	}

	/**
	 * @return true if both kinds of dripleaves can grow on the block
	 */
	static boolean isSoil(Block ground) {
		return ground == Blocks.clay || ground == Blocks.grass || ground == Blocks.dirt || ground == Blocks.mycelium || ground instanceof BlockFarmland
				|| ground == ModBlocks.MOSS_BLOCK.get() || ground == ModBlocks.ROOTED_DIRT.get() || ground == ModBlocks.COARSE_DIRT.get()
				|| ground == ModBlocks.MUD.get() || ground == ModBlocks.MUDDY_MANGROVE_ROOTS.get();
	}

	static boolean isDripleafPart(Block block) {
		return block == ModBlocks.BIG_DRIPLEAF.get() || block == ModBlocks.BIG_DRIPLEAF_STEM.get();
	}

	private static boolean canGrowInto(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		return y < world.getHeight() && (block.isAir(world, x, y, z) || block == Blocks.water || block == Blocks.flowing_water || block == ModBlocks.SMALL_DRIPLEAF.get());
	}

	private static void placePart(World world, int x, int y, int z, Block part, int facing) {
		boolean waterlogged = CompatMisc.canPlaceWaterlogged(world, x, y, z) || CompatMisc.isWaterlogged(world, x, y, z);
		world.setBlock(x, y, z, part, facing, 3);
		if (waterlogged) {
			CompatMisc.fillWater(world, x, y, z);
		}
	}

	/**
	 * Places a dripleaf with a height of up to 5 blocks, less if there is not enough space.
	 *
	 * @param y The height of the lowest part
	 */
	public void placeWithRandomHeight(World world, Random random, int x, int y, int z, int facing) {
		int maxHeight = MathHelper.getRandomIntegerInRange(random, MIN_HEIGHT, MAX_HEIGHT);
		int height = 0;
		while (height < maxHeight && canGrowInto(world, x, y + height, z)) {
			height++;
		}
		//From top to bottom, because the stem needs something above it
		for (int partY = y + height - 1; partY >= y; partY--) {
			world.setBlock(x, partY, z, partY == y + height - 1 ? this : ModBlocks.BIG_DRIPLEAF_STEM.get(), facing, 2);
		}
	}

	/**
	 * Turns the leaf into a stem and places a new leaf above it.
	 */
	static boolean growTaller(World world, int x, int leafY, int z, boolean simulate) {
		if (world.getBlock(x, leafY, z) != ModBlocks.BIG_DRIPLEAF.get() || !canGrowInto(world, x, leafY + 1, z)) {
			return false;
		}
		if (!simulate) {
			int facing = world.getBlockMetadata(x, leafY, z) & 3;
			placePart(world, x, leafY + 1, z, ModBlocks.BIG_DRIPLEAF.get(), facing); //This turns the block below it into a stem
		}
		return true;
	}

	@Override
	public boolean canPlaceBlockAt(World world, int x, int y, int z) {
		return super.canPlaceBlockAt(world, x, y, z) && canBlockStay(world, x, y, z);
	}

	@Override
	public boolean canBlockStay(World world, int x, int y, int z) {
		Block ground = world.getBlock(x, y - 1, z);
		return isDripleafPart(ground) || isSoil(ground);
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		boolean onDripleaf = isDripleafPart(world.getBlock(x, y - 1, z));
		world.setBlockMetadataWithNotify(x, y, z, onDripleaf ? world.getBlockMetadata(x, y - 1, z) & 3 : HorizontalFacing.getFacingTowards(placer), 2);
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		int meta = world.getBlockMetadata(x, y, z);
		if (!canBlockStay(world, x, y, z)) {
			dropBlockAsItem(world, x, y, z, meta, 0);
			world.setBlockToAir(x, y, z);
		} else if (world.getBlock(x, y + 1, z) == this) {
			placePart(world, x, y, z, ModBlocks.BIG_DRIPLEAF_STEM.get(), meta & 3);
		} else if (world.isBlockIndirectlyGettingPowered(x, y, z)) {
			setTilt(world, x, y, z, TILT_NONE);
		}
	}

	public static int getTilt(int meta) {
		return meta >> 2;
	}

	private void setTilt(World world, int x, int y, int z, int tilt) {
		int meta = world.getBlockMetadata(x, y, z);
		if (world.isRemote || getTilt(meta) == tilt) {
			return;
		}
		world.setBlockMetadataWithNotify(x, y, z, meta & 3 | tilt << 2, 2);
		if (tilt != TILT_UNSTABLE) {
			String sound = tilt == TILT_NONE ? ":block.big_dripleaf.tilt_up" : ":block.big_dripleaf.tilt_down";
			world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + sound, 1.0F, 0.8F + world.rand.nextFloat() * 0.4F);
			VibrationManager.emit(world, VibrationEvent.BLOCK_CHANGE, x, y, z, null, this);
		}
		if (tilt != TILT_NONE) {
			world.scheduleBlockUpdate(x, y, z, this, TICKS_UNTIL_NEXT_TILT[tilt]);
		}
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		int tilt = getTilt(world.getBlockMetadata(x, y, z));
		if (tilt != TILT_NONE) {
			setTilt(world, x, y, z, tilt == TILT_FULL || world.isBlockIndirectlyGettingPowered(x, y, z) ? TILT_NONE : tilt + 1);
		}
	}

	@Override
	public void onProjectileHit(World world, int x, int y, int z, Entity projectile, MovingObjectPosition hit) {
		setTilt(world, x, y, z, TILT_FULL);
	}

	@Override
	public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
		if (world.isRemote) {
			return;
		}
		if (ProjectileHits.isUnhandledProjectile(entity)) {
			setTilt(world, x, y, z, TILT_FULL);
		} else if (getTilt(world.getBlockMetadata(x, y, z)) == TILT_NONE && entity.onGround && entity.boundingBox.minY > y + MIN_ENTITY_HEIGHT && !world.isBlockIndirectlyGettingPowered(x, y, z)) {
			setTilt(world, x, y, z, TILT_UNSTABLE);
		}
	}

	@Override
	public int damageDropped(int meta) {
		return 0;
	}

	@Override
	public int getDamageValue(World world, int x, int y, int z) {
		return 0;
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
		int tilt = getTilt(world.getBlockMetadata(x, y, z));
		return tilt == TILT_FULL ? null : AxisAlignedBB.getBoundingBox(x, y + 0.6875D, z, x + 1, y + (tilt == TILT_PARTIAL ? 0.8125D : 0.9375D), z + 1);
	}

	/**
	 * Also contains the stem, so the block can be reached from below.
	 */
	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
		setBlockBounds(0, 0, 0, 1, getTilt(world.getBlockMetadata(x, y, z)) >= TILT_PARTIAL ? 0.8125F : 0.9375F, 1);
	}

	/**
	 * MCP name: {@code canFertilize}
	 */
	@Override
	public boolean func_149851_a(World world, int x, int y, int z, boolean isClient) {
		return growTaller(world, x, y, z, true);
	}

	/**
	 * MCP name: {@code shouldFertilize}
	 */
	@Override
	public boolean func_149852_a(World world, Random random, int x, int y, int z) {
		return true;
	}

	/**
	 * MCP name: {@code fertilize}
	 */
	@Override
	public void func_149853_b(World world, Random random, int x, int y, int z) {
		growTaller(world, x, y, z, false);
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
	public int getMobilityFlag() {
		return 1; //Pistons break it
	}

	@Override
	public int getRenderType() {
		return RenderIDs.QUAD_MODEL;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		return switch (getTilt(meta)) {
			case TILT_PARTIAL -> PlantModels.BIG_DRIPLEAF_PARTIAL_TILT[meta & 3];
			case TILT_FULL -> PlantModels.BIG_DRIPLEAF_FULL_TILT[meta & 3];
			default -> PlantModels.BIG_DRIPLEAF[meta & 3];
		};
	}

	@Override
	public QuadModel getItemModel() {
		return PlantModels.BIG_DRIPLEAF[0];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		return icons[0];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getModelIcon(int icon, int meta) {
		return icons[icon];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		icons = new IIcon[ICON_NAMES.length];
		for (int i = 0; i < icons.length; i++) {
			icons[i] = reg.registerIcon(getTextureName() + "_" + ICON_NAMES[i]);
		}
	}
}
