package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.client.model.quad.PlantModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.core.utils.PlantRules;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFarmland;
import net.minecraft.block.IGrowable;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.EnumPlantType;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

/**
 * The metadata without {@link #UPPER} is the age. The crop needs a second block from {@link #MIN_TALL_AGE} on.
 */
public class BlockPitcherCrop extends BlockTallPlant implements IGrowable {

	private static final int MIN_TALL_AGE = 3;
	private static final int MAX_AGE = 4;
	private static final int MIN_LIGHT = 8;

	private static final String[] ICON_NAMES = {"side", "top", "bottom", "bottom_stage_1", "bottom_stage_2", "bottom_stage_3", "bottom_stage_4", "top_stage_3", "top_stage_4"};

	@SideOnly(Side.CLIENT)
	private IIcon[] icons;

	public BlockPitcherCrop() {
		super("pitcher_crop", ModSounds.soundCrops);
		setCreativeTab(null);
		setTickRandomly(true);
		disableStats();
	}

	private static int getAge(int meta) {
		return Math.min(meta & 7, MAX_AGE);
	}

	@Override
	protected boolean hasUpperHalf(int lowerMeta) {
		return getAge(lowerMeta) >= MIN_TALL_AGE;
	}

	@Override
	public boolean canBlockStay(World world, int x, int y, int z) {
		boolean isUpperHalf = world.getBlock(x, y, z) == this && isUpper(world.getBlockMetadata(x, y, z));
		return super.canBlockStay(world, x, y, z) && (isUpperHalf || PlantRules.hasLightToStay(world, x, y, z));
	}

	@Override
	protected boolean canPlaceBlockOn(Block ground) {
		return ground instanceof BlockFarmland;
	}

	@Override
	public EnumPlantType getPlantType(IBlockAccess world, int x, int y, int z) {
		return EnumPlantType.Crop;
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		super.updateTick(world, x, y, z, random);
		if (world.getBlock(x, y, z) == this && canGrow(world, x, y, z) && random.nextInt((int) (25.0F / getGrowthSpeed(world, x, y, z)) + 1) == 0) {
			grow(world, x, y, z);
		}
	}

	/**
	 * @param y The height of the lower half
	 */
	private boolean canGrow(World world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		if (isUpper(meta) || getAge(meta) >= MAX_AGE || PlantRules.getLightForCrops(world, x, y + 1, z) < MIN_LIGHT) {
			return false;
		}
		return !hasUpperHalf(meta + 1) || y + 1 < world.getHeight() && (world.isAirBlock(x, y + 1, z) || world.getBlock(x, y + 1, z) == this);
	}

	private void grow(World world, int x, int y, int z) {
		int newMeta = world.getBlockMetadata(x, y, z) + 1;
		if (hasUpperHalf(newMeta)) {
			place(world, x, y, z, newMeta, 3);
		} else {
			world.setBlockMetadataWithNotify(x, y, z, newMeta, 2);
		}
	}

	/**
	 * The same rules as for wheat: more farmland nearby is good, wet farmland is better, and crops of the same kind should be in rows.
	 */
	private float getGrowthSpeed(World world, int x, int y, int z) {
		float speed = 1;
		for (int offX = -1; offX <= 1; offX++) {
			for (int offZ = -1; offZ <= 1; offZ++) {
				Block ground = world.getBlock(x + offX, y - 1, z + offZ);
				if (ground.canSustainPlant(world, x + offX, y - 1, z + offZ, ForgeDirection.UP, this)) {
					float bonus = ground.isFertile(world, x + offX, y - 1, z + offZ) ? 3 : 1;
					speed += offX == 0 && offZ == 0 ? bonus : bonus / 4;
				}
			}
		}
		boolean alongX = isSameCrop(world, x - 1, y, z) || isSameCrop(world, x + 1, y, z);
		boolean alongZ = isSameCrop(world, x, y, z - 1) || isSameCrop(world, x, y, z + 1);
		boolean diagonal = isSameCrop(world, x - 1, y, z - 1) || isSameCrop(world, x + 1, y, z - 1) || isSameCrop(world, x - 1, y, z + 1) || isSameCrop(world, x + 1, y, z + 1);
		return diagonal || alongX && alongZ ? speed / 2 : speed;
	}

	private boolean isSameCrop(World world, int x, int y, int z) {
		return world.getBlock(x, y, z) == this;
	}

	private static int getLowerY(World world, int x, int y, int z) {
		return isUpper(world.getBlockMetadata(x, y, z)) ? y - 1 : y;
	}

	/**
	 * MCP name: {@code canFertilize}
	 */
	@Override
	public boolean func_149851_a(World world, int x, int y, int z, boolean isClient) {
		int lowerY = getLowerY(world, x, y, z);
		return world.getBlock(x, lowerY, z) == this && canGrow(world, x, lowerY, z);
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
		int lowerY = getLowerY(world, x, y, z);
		if (canGrow(world, x, lowerY, z)) { //Machines of other mods fertilize without asking
			grow(world, x, lowerY, z);
		}
	}

	@Override
	public Item getItemDropped(int meta, Random random, int fortune) {
		if (isUpper(meta)) {
			return null;
		}
		return getAge(meta) == MAX_AGE ? Item.getItemFromBlock(ModBlocks.PITCHER_PLANT.get()) : ModItems.PITCHER_POD.get();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public Item getItem(World world, int x, int y, int z) {
		return ModItems.PITCHER_POD.get();
	}

	/**
	 * Only the bulb on the ground is solid.
	 */
	@Override
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		if (isUpper(meta)) {
			return null;
		}
		boolean bulb = getAge(meta) == 0;
		double min = bulb ? 0.3125D : 0.1875D;
		return AxisAlignedBB.getBoundingBox(x + min, y - 0.0625D, z + min, x + 1 - min, y + (bulb ? 0.1875D : 0.3125D), z + 1 - min);
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		int age = getAge(meta);
		float min = age == 0 ? 0.3125F : 0.1875F;
		float height = age == 0 ? 0.1875F : isUpper(meta) ? age == MAX_AGE ? 0.9375F : 0.6875F : age == 1 ? 0.875F : 1;
		setBlockBounds(min, isUpper(meta) ? 0 : -0.0625F, min, 1 - min, height, 1 - min);
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		return (isUpper(meta) ? PlantModels.PITCHER_CROP_UPPER : PlantModels.PITCHER_CROP_LOWER)[getAge(meta)];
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
