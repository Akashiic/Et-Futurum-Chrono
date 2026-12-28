package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.model.quad.TechnicalBlockModels;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.core.utils.helpers.BlockEntityData;
import ganymedes01.etfuturum.lib.RenderIDs;
import ganymedes01.etfuturum.tileentities.TileEntityDirectionalCommandBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCommandBlock;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

/**
 * The repeating command block, which runs its command in each tick, and the chain command block, which runs it after the command block behind it.
 * The metadata is the side of the front, plus 8 if it only runs when the command block behind it was successful.
 */
public class BlockDirectionalCommandBlock extends BlockCommandBlock implements IQuadModelBlock, IOperatorBlock {

	private static final int SIDE_MASK = 7;
	private static final int CONDITIONAL = 8;
	private static final int MAX_CHAIN_LENGTH = 65536;

	private final boolean chain;
	@SideOnly(Side.CLIENT)
	private IIcon[] icons;

	public BlockDirectionalCommandBlock(String type, boolean chain) {
		this.chain = chain;
		setBlockUnbreakable();
		setResistance(6000000);
		setStepSound(soundTypeMetal);
		setBlockName(Utils.getUnlocalisedName(type + "_command_block"));
		setBlockTextureName(type + "_command_block");
		setCreativeTab(EtFuturum.creativeTabBlocks);
	}

	public boolean isChain() {
		return chain;
	}

	private static TileEntityDirectionalCommandBlock getTile(IBlockAccess world, int x, int y, int z) {
		return world.getTileEntity(x, y, z) instanceof TileEntityDirectionalCommandBlock tile ? tile : null;
	}

	public static ForgeDirection getFront(int meta) {
		return ForgeDirection.getOrientation(meta & SIDE_MASK);
	}

	/**
	 * The normal command block uses bit 1 of the metadata for the redstone power and the other ones for its front, 0 if it was not placed by a player.
	 *
	 * @return {@link ForgeDirection#UNKNOWN} if it has no front
	 */
	public static ForgeDirection getImpulseFront(int meta) {
		return meta >> 1 == 0 ? ForgeDirection.UNKNOWN : ForgeDirection.getOrientation((meta >> 1) - 1);
	}

	public static void setImpulseFront(World world, int x, int y, int z, int side) {
		world.setBlockMetadataWithNotify(x, y, z, world.getBlockMetadata(x, y, z) & 1 | side + 1 << 1, 2);
	}

	public static boolean isConditional(int meta) {
		return (meta & CONDITIONAL) != 0;
	}

	public static void setConditional(World world, int x, int y, int z, boolean conditional) {
		world.setBlockMetadataWithNotify(x, y, z, world.getBlockMetadata(x, y, z) & SIDE_MASK | (conditional ? CONDITIONAL : 0), 3);
	}

	/**
	 * Runs the chain command blocks that follow a command block that just ran.
	 *
	 * @param front The direction to the first chain command block
	 */
	public static void executeChain(World world, int x, int y, int z, ForgeDirection front) {
		for (int i = 0; i < MAX_CHAIN_LENGTH; i++) {
			x += front.offsetX;
			y += front.offsetY;
			z += front.offsetZ;
			if (!(world.getBlock(x, y, z) instanceof BlockDirectionalCommandBlock block) || !block.chain) {
				return;
			}
			TileEntityDirectionalCommandBlock tile = getTile(world, x, y, z);
			if (tile == null) {
				return;
			}
			front = getFront(world.getBlockMetadata(x, y, z));
			if (tile.isActive()) {
				if (tile.updateCondition()) {
					if (!tile.execute()) {
						return; //It already ran in this tick, so the chain is a loop
					}
				} else {
					tile.resetSuccessCount();
				}
				world.func_147453_f/*updateNeighborsAboutBlockChange*/(x, y, z, block);
			}
		}
	}

	/**
	 * Runs all chains that start at a normal command block.
	 */
	public static void executeChains(World world, int x, int y, int z) {
		ForgeDirection front = getImpulseFront(world.getBlockMetadata(x, y, z));
		if (front != ForgeDirection.UNKNOWN) {
			executeChain(world, x, y, z, front);
			return;
		}
		for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
			int nextX = x + side.offsetX;
			int nextY = y + side.offsetY;
			int nextZ = z + side.offsetZ;
			if (world.getBlock(nextX, nextY, nextZ) instanceof BlockDirectionalCommandBlock && getFront(world.getBlockMetadata(nextX, nextY, nextZ)) == side) {
				executeChain(world, x, y, z, side);
			}
		}
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		TileEntityDirectionalCommandBlock tile = new TileEntityDirectionalCommandBlock();
		tile.setAlwaysActive(chain);
		return tile;
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		super.onBlockPlacedBy(world, x, y, z, placer, stack);
		world.setBlockMetadataWithNotify(x, y, z, BlockPistonBase.determineOrientation(world, x, y, z, placer), 3);
		BlockEntityData.apply(world, x, y, z, placer, stack);
		onNeighborBlockChange(world, x, y, z, this);
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		return BlockOperator.openEditor(world, x, y, z, player);
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		TileEntityDirectionalCommandBlock tile = getTile(world, x, y, z);
		if (!world.isRemote && tile != null) {
			tile.setPowered(world.isBlockIndirectlyGettingPowered(x, y, z));
			startIfActive(world, x, y, z, tile);
		}
	}

	/**
	 * Has to be called when it might have become active.
	 */
	public void startIfActive(World world, int x, int y, int z, TileEntityDirectionalCommandBlock tile) {
		if (!chain && tile.isActive()) {
			world.scheduleBlockUpdate(x, y, z, this, tickRate(world));
		}
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		TileEntityDirectionalCommandBlock tile = getTile(world, x, y, z);
		if (world.isRemote || chain || tile == null || !tile.isActive()) {
			return;
		}
		if (tile.updateCondition()) {
			if (tile.execute()) {
				executeChain(world, x, y, z, getFront(world.getBlockMetadata(x, y, z)));
			}
		} else {
			tile.resetSuccessCount();
		}
		world.func_147453_f/*updateNeighborsAboutBlockChange*/(x, y, z, this);
		if (world.getBlock(x, y, z) == this) { //The command can remove it
			world.scheduleBlockUpdate(x, y, z, this, tickRate(world));
		}
	}

	@Override
	public int getRenderType() {
		return RenderIDs.QUAD_MODEL;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		return TechnicalBlockModels.COMMAND_BLOCK[world.getBlockMetadata(x, y, z) % TechnicalBlockModels.COMMAND_BLOCK.length];
	}

	@Override
	public QuadModel getItemModel() {
		return TechnicalBlockModels.COMMAND_BLOCK[ForgeDirection.NORTH.ordinal()];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getModelIcon(int icon, int meta) {
		return icons[icon];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		String[] names = {"side", "front", "back", "conditional"};
		icons = new IIcon[names.length];
		for (int i = 0; i < names.length; i++) {
			icons[i] = reg.registerIcon(getTextureName() + "_" + names[i]);
		}
		blockIcon = icons[0];
	}
}
