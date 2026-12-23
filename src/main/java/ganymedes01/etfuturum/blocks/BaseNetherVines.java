package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.lib.RenderIDs;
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

import java.util.ArrayList;
import java.util.Random;

/**
 * Vines that grow in one vertical direction. Metadata 1 means the vine doesn't grow by itself any more.
 */
public abstract class BaseNetherVines extends BaseBlock implements IShearable, IGrowable {

	private static final int MAX_LENGTH = 25;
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

	@Override
	public void updateTick(World world, int x, int y, int z, Random rand) {
		super.updateTick(world, x, y, z, rand);
		//We only want the tip to handle updates.
		if (rand.nextFloat() <= .1F && world.getBlockMetadata(x, y, z) == 0 && canGrowInto(world, x, y + growth, z)) {
			for (int i = 1; i <= MAX_LENGTH; i++) {
				//If the vine is already 25 blocks long, stop.
				if (world.getBlock(x, y - growth * i, z) != this) {
					break;
				}
				if (i == MAX_LENGTH) {
					return;
				}
			}
			world.setBlock(x, y + growth, z, this, 0, 2);
		}
	}

	private boolean canGrowInto(World world, int x, int y, int z) {
		return y >= 0 && y < world.getHeight() && world.isAirBlock(x, y, z);
	}

	private int findTip(World world, int x, int y, int z) {
		while (!isTip(world, x, y, z)) {
			y += growth;
		}
		return y;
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
		int meta = world.getBlockMetadata(x, tip, z);
		for (double chance = 1; rand.nextDouble() < chance; chance *= BONEMEAL_GROWTH_FALLOFF) {
			tip += growth;
			if (!canGrowInto(world, x, tip, z)) {
				return;
			}
			world.setBlock(x, tip, z, this, meta, 2);
		}
	}

	@Override
	public boolean isLadder(IBlockAccess world, int x, int y, int z, EntityLivingBase entity) {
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
		return world.getBlock(x, y - growth, z).isOpaqueCube() || world.getBlock(x, y - growth, z) == this;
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
		}
	}

	public void setVineToAir(World world, int x, int y, int z) {
		if (!world.isRemote) {
			this.dropBlockAsItem(world, x, y, z, 0, 0);
			world.setBlockToAir(x, y, z);
		}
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
