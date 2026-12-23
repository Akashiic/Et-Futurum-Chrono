package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.core.utils.helpers.BlockEntityData;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.tileentities.TileEntityCreakingHeart;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRotatedPillar;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

/**
 * Wakes up at night if there is a pale oak log on both ends. The metadata is the state, plus the axis like for logs. The creaking doesn't exist yet,
 * so it doesn't spawn one.
 */
public class BlockCreakingHeart extends BlockRotatedPillar {

	private static final int STATE_MASK = 3;
	private static final int AXIS_MASK = 12;
	private static final int AXIS_X = 4;
	private static final int AXIS_Z = 8;
	private static final int UPROOTED = 0;
	private static final int DORMANT = 1;
	private static final int AWAKE = 2;
	private static final int STATES = 3;

	private static final int NIGHT_START = 12600;
	private static final int NIGHT_END = 23401;
	private static final int DAY_LENGTH = 24000;
	private static final int IDLE_SOUND_CHANCE = 16;
	private static final int MIN_EXPERIENCE = 20;
	private static final int RANDOM_EXPERIENCE = 5;
	private static final int MAX_RESIN = 9;

	@SideOnly(Side.CLIENT)
	private IIcon[] sides;
	@SideOnly(Side.CLIENT)
	private IIcon[] tops;

	public BlockCreakingHeart() {
		super(Material.wood);
		setHardness(10);
		setHarvestLevel("axe", 0);
		setBlockName(Utils.getUnlocalisedName("creaking_heart"));
		setBlockTextureName("creaking_heart");
		setCreativeTab(EtFuturum.creativeTabBlocks);
		Utils.setBlockSound(this, ModSounds.soundCreakingHeart);
	}

	private static boolean isLog(World world, int x, int y, int z) {
		return ModBlocks.PALE_OAK_LOG.isEnabled() && world.getBlock(x, y, z) == ModBlocks.PALE_OAK_LOG.get();
	}

	private static boolean hasRequiredLogs(World world, int x, int y, int z, int axis) {
		int offsetX = axis == AXIS_X ? 1 : 0;
		int offsetZ = axis == AXIS_Z ? 1 : 0;
		int offsetY = 1 - offsetX - offsetZ;
		for (int i = -1; i <= 1; i += 2) {
			int logX = x + offsetX * i;
			int logY = y + offsetY * i;
			int logZ = z + offsetZ * i;
			if (!isLog(world, logX, logY, logZ) || (world.getBlockMetadata(logX, logY, logZ) & AXIS_MASK) != axis) {
				return false;
			}
		}
		return true;
	}

	private static boolean isSurroundedByLogs(World world, int x, int y, int z) {
		for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
			if (!isLog(world, x + side.offsetX, y + side.offsetY, z + side.offsetZ)) {
				return false;
			}
		}
		return true;
	}

	private static boolean isNight(World world) {
		long time = world.getWorldTime() % DAY_LENGTH;
		return !world.provider.hasNoSky && time >= NIGHT_START && time < NIGHT_END;
	}

	public void updateState(World world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		int axis = meta & AXIS_MASK;
		int state = !hasRequiredLogs(world, x, y, z, axis) ? UPROOTED : isNight(world) ? AWAKE : DORMANT;
		if (state != (meta & STATE_MASK)) {
			world.setBlockMetadataWithNotify(x, y, z, axis | state, 3);
		}
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		if (!world.isRemote) {
			updateState(world, x, y, z);
		}
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		BlockEntityData.apply(world, x, y, z, placer, stack);
		if (!world.isRemote) {
			updateState(world, x, y, z);
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void randomDisplayTick(World world, int x, int y, int z, Random random) {
		if ((world.getBlockMetadata(x, y, z) & STATE_MASK) == AWAKE && random.nextInt(IDLE_SOUND_CHANCE) == 0 && isSurroundedByLogs(world, x, y, z)) {
			world.playSound(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":block.creaking_heart.idle", 1, 1, false);
		}
	}

	@Override
	public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest) {
		if (!world.isRemote && !player.capabilities.isCreativeMode && world.getTileEntity(x, y, z) instanceof TileEntityCreakingHeart heart && heart.isNatural()) {
			dropXpOnBlockBreak(world, x, y, z, MIN_EXPERIENCE + world.rand.nextInt(RANDOM_EXPERIENCE));
		}
		return super.removedByPlayer(world, player, x, y, z, willHarvest);
	}

	@Override
	public Item getItemDropped(int meta, Random random, int fortune) {
		return ModBlocks.RESIN_CLUMP.isEnabled() ? ModBlocks.RESIN_CLUMP.getItem() : super.getItemDropped(meta, random, fortune);
	}

	@Override
	public int quantityDropped(int meta, int fortune, Random random) {
		return ModBlocks.RESIN_CLUMP.isEnabled() ? Math.min(1 + random.nextInt(3) + random.nextInt(fortune + 1), MAX_RESIN) : 1;
	}

	@Override
	public int damageDropped(int meta) {
		return 0;
	}

	@Override
	protected ItemStack createStackedBlock(int meta) {
		return new ItemStack(this);
	}

	@Override
	public boolean canSilkHarvest(World world, EntityPlayer player, int x, int y, int z, int meta) {
		return true;
	}

	/**
	 * It depends on the distance of the creaking, so it always is 0 without one.
	 */
	@Override
	public boolean hasComparatorInputOverride() {
		return true;
	}

	@Override
	public boolean hasTileEntity(int meta) {
		return true;
	}

	@Override
	public TileEntity createTileEntity(World world, int meta) {
		return new TileEntityCreakingHeart();
	}

	@Override
	@SideOnly(Side.CLIENT)
	protected IIcon getSideIcon(int state) {
		return sides[state % STATES];
	}

	@Override
	@SideOnly(Side.CLIENT)
	protected IIcon getTopIcon(int state) {
		return tops[state % STATES];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		String[] names = {"", "_dormant", "_awake"};
		sides = new IIcon[STATES];
		tops = new IIcon[STATES];
		for (int i = 0; i < STATES; i++) {
			sides[i] = reg.registerIcon(getTextureName() + names[i]);
			tops[i] = reg.registerIcon(getTextureName() + "_top" + names[i]);
		}
		blockIcon = sides[0];
	}
}
