package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.lib.RenderIDs;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.IShearable;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.ArrayList;
import java.util.Random;

/**
 * Vines that grow in one vertical direction. Only the tip grows, it gets one age older with each block and stops at 25.
 * <p>
 * The metadata of a tip is half its age. The missing bit is whether the age is even, which is the same as whether the height is: both go up or down
 * by one with each block that grows.
 */
public abstract class BaseNetherVines extends BaseBlock implements IShearable, IGrowable {

	public static final int MAX_AGE = 25;
	private static final int YOUNGEST = 0; //Age 0 and 1. Vines placed before there were ages have this as well.
	private static final int FULLY_GROWN = 1;
	private static final int BODY = 14;
	private static final float GROWTH_CHANCE = 0.1F;
	private static final double BONEMEAL_GROWTH_FALLOFF = 0.826D;

	/**
	 * 1 when the vine grows up, -1 when it grows down
	 */
	private final int growth;
	private IIcon topIcon;

	protected BaseNetherVines(String name, int growth) {
		super(Material.plants);
		this.growth = growth;
		setBlockSound(ModSounds.soundWeepingVines);
		setNames(name);
		setCreativeTab(EtFuturum.creativeTabBlocks);
		setTickRandomly(true);
	}

	protected boolean isTip(IBlockAccess world, int x, int y, int z) {
		return world.getBlock(x, y + growth, z) != this;
	}

	private static int getAge(int meta, int y) {
		if (meta == FULLY_GROWN) {
			return MAX_AGE;
		}
		return (meta == YOUNGEST ? 0 : (meta - 1) * 2) + (y & 1);
	}

	private static int getMetaForAge(int age) {
		if (age >= MAX_AGE) {
			return FULLY_GROWN;
		}
		return age < 2 ? YOUNGEST : age / 2 + 1;
	}

	/**
	 * @return The metadata of a tip with a random age. The height decides whether the age is even.
	 */
	private static int getRandomTip(Random rand, int y, int minAge, int maxAge) {
		int first = (minAge & 1) == (y & 1) ? minAge : minAge + 1;
		return getMetaForAge(first + rand.nextInt((maxAge - first) / 2 + 1) * 2);
	}

	private static int getRandomTip(Random rand, int y) {
		return getRandomTip(rand, y, 0, MAX_AGE - 1);
	}

	/**
	 * Places a whole vine for world generation. It is shorter if there isn't enough room.
	 *
	 * @param length How many blocks there are besides the tip
	 */
	public void placeColumn(World world, Random rand, int x, int y, int z, int length, int minAge, int maxAge) {
		for (int i = 0; i <= length; i++, y += growth) {
			if (!world.isAirBlock(x, y, z)) {
				continue;
			}
			if (i == length || !world.isAirBlock(x, y + growth, z)) {
				world.setBlock(x, y, z, this, getRandomTip(rand, y, minAge, maxAge), 2);
				return;
			}
			world.setBlock(x, y, z, this, BODY, 2);
		}
	}

	@Override
	public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
		return isTip(world, x, y, z) ? getRandomTip(world.rand, y) : BODY;
	}

	@Override
	public void onBlockAdded(World world, int x, int y, int z) {
		super.onBlockAdded(world, x, y, z);
		if (!world.isRemote && world.getBlock(x, y - growth, z) == this) {
			world.setBlockMetadataWithNotify(x, y - growth, z, BODY, 4);
		}
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random rand) {
		super.updateTick(world, x, y, z, rand);
		//We only want the tip to handle updates.
		if (!isTip(world, x, y, z)) {
			return;
		}
		int age = getAge(world.getBlockMetadata(x, y, z), y);
		if (age < MAX_AGE && rand.nextFloat() < GROWTH_CHANCE && canGrowInto(world, x, y + growth, z)) {
			world.setBlock(x, y + growth, z, this, getMetaForAge(age + 1), 3);
		}
	}

	private boolean canGrowInto(World world, int x, int y, int z) {
		return y < world.getHeight() && world.isAirBlock(x, y, z) && world.blockExists(x, y, z);
	}

	private int findTip(World world, int x, int y, int z) {
		while (!isTip(world, x, y, z)) {
			y += growth;
		}
		return y;
	}

	/**
	 * Shears cut off the end that grows.
	 */
	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		ItemStack stack = player.getHeldItem();
		if (stack == null || !(stack.getItem() instanceof ItemShears) || !isTip(world, x, y, z) || getAge(world.getBlockMetadata(x, y, z), y) >= MAX_AGE) {
			return false;
		}
		if (!world.isRemote) {
			world.setBlockMetadataWithNotify(x, y, z, FULLY_GROWN, 3);
			world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MODERN_ASSET_VER + ":block.growing_plant.crop", 1, 1);
			VibrationManager.emit(world, VibrationEvent.BLOCK_CHANGE, x + 0.5D, y + 0.5D, z + 0.5D, player, this);
			stack.damageItem(1, player);
		}
		return true;
	}

	/**
	 * MCP name: {@code canFertilize}
	 */
	@Override
	public boolean func_149851_a(World world, int x, int y, int z, boolean isClient) {
		return canGrowInto(world, x, findTip(world, x, y, z) + growth, z);
	}

	/**
	 * MCP name: {@code shouldFertilize}
	 */
	@Override
	public boolean func_149852_a(World world, Random rand, int x, int y, int z) {
		return true;
	}

	/**
	 * MCP name: {@code fertilize}
	 */
	@Override
	public void func_149853_b(World world, Random rand, int x, int y, int z) {
		int tip = findTip(world, x, y, z);
		int age = getAge(world.getBlockMetadata(x, tip, z), tip);
		for (double chance = 1; rand.nextDouble() < chance; chance *= BONEMEAL_GROWTH_FALLOFF) {
			tip += growth;
			if (!canGrowInto(world, x, tip, z)) {
				return;
			}
			world.setBlock(x, tip, z, this, getMetaForAge(++age), 3);
		}
	}

	@Override
	public boolean isLadder(IBlockAccess world, int x, int y, int z, EntityLivingBase entity) {
		return true;
	}

	@Override
	protected boolean canSilkHarvest() {
		return true;
	}

	@Override
	public int quantityDropped(int meta, int fortune, Random random) {
		//We do this because we don't want the block to use this logic if it's broken by shears. Without BugTorch installed this will run even when shearing them.
		//This is because Forge made a huge sin and shearing does not cancel the normal block drops. This causes duping.
		EntityPlayer harvester = harvesters.get();
		boolean sheared = harvester != null && harvester.getHeldItem() != null && harvester.getHeldItem().getItem() instanceof ItemShears;
		return !sheared && random.nextFloat() < .33F + fortune * .22F ? 1 : 0;
	}

	@Override
	public int quantityDropped(Random random) {
		//Just to have all the logic in one spot. This should only fire when not broken by a player, so 0 for the args should be fine.
		return quantityDropped(0, 0, random);
	}

	@Override
	public boolean canPlaceBlockAt(World world, int x, int y, int z) {
		return world.getBlock(x, y - growth, z) == this || world.isSideSolid(x, y - growth, z, growth > 0 ? ForgeDirection.UP : ForgeDirection.DOWN);
	}

	@Override
	public boolean canBlockStay(World world, int x, int y, int z) {
		return canPlaceBlockAt(world, x, y, z);
	}

	@Override
	public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
		super.onNeighborBlockChange(worldIn, x, y, z, neighbor);
		if (!canBlockStay(worldIn, x, y, z)) {
			setVineToAir(worldIn, x, y, z);
		} else if (!worldIn.isRemote && worldIn.getBlockMetadata(x, y, z) == BODY && isTip(worldIn, x, y, z)) {
			worldIn.setBlockMetadataWithNotify(x, y, z, getRandomTip(worldIn.rand, y), 4); //The rest of it is gone, so it grows again
		}
	}

	public void setVineToAir(World world, int x, int y, int z) {
		if (!world.isRemote) {
			this.dropBlockAsItem(world, x, y, z, 0, 0);
			world.setBlockToAir(x, y, z);
		}
	}

	@Override
	public abstract void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z);

	@Override
	public AxisAlignedBB getSelectedBoundingBoxFromPool(World world, int x, int y, int z) {
		setBlockBoundsBasedOnState(world, x, y, z);
		return super.getSelectedBoundingBoxFromPool(world, x, y, z);
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World worldIn, int x, int y, int z) {
		return null;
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
	public int getRenderType() {
		return RenderIDs.EXTENDED_CROSSED_SQUARES;
	}

	@Override
	public boolean isShearable(ItemStack item, IBlockAccess world, int x, int y, int z) {
		return true;
	}

	@Override
	public ArrayList<ItemStack> onSheared(ItemStack item, IBlockAccess world, int x, int y, int z, int fortune) {
		ArrayList<ItemStack> ret = new ArrayList<>();
		ret.add(new ItemStack(this));
		return ret;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		blockIcon = reg.registerIcon(getTextureName() + "_plant");
		topIcon = reg.registerIcon(getTextureName());
	}

	@Override
	public IIcon getIcon(IBlockAccess world, int x, int y, int z, int meta) {
		return isTip(world, x, y, z) ? topIcon : blockIcon;
	}
}
