package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.blocks.sculk.ISculkSpreadable;
import ganymedes01.etfuturum.blocks.sculk.SculkSpreader;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.compat.CompatBelowCore;
import ganymedes01.etfuturum.compat.CompatMisc;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.tileentities.TileEntityGlowLichen;
import ganymedes01.etfuturum.tileentities.TileEntitySculkVein;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFire;
import net.minecraft.block.BlockPistonMoving;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.MaterialLogic;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.ForgeEventFactory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * The first thing that appears where sculk spreads to. Charges on a vein turn the blocks it is attached to into sculk.
 */
public class BlockSculkVein extends BlockMultiface implements ISculkSpreadable {

	private static final int ALL_FACES = TileEntityGlowLichen.fullSideMap;

	public BlockSculkVein() {
		super(new MaterialLogic(MapColor.blackColor), "sculk_vein"); //Like vines but does not burn
		setHardness(0.2F);
		Utils.setBlockSound(this, ModSounds.soundSculkVein);
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new TileEntitySculkVein();
	}

	@Override
	public int getMobilityFlag() {
		return 1; //Pistons break it
	}

	@Override
	public Item getItemDropped(int meta, Random random, int fortune) {
		return null;
	}

	@Override
	public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest) {
		return willHarvest || super.removedByPlayer(world, player, x, y, z, false); //The drops depend on the tile entity, the block is removed after they are known
	}

	/**
	 * Drops one vein for each side if it is broken with silk touch.
	 */
	@Override
	public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int meta) {
		player.addStat(StatList.mineBlockStatArray[getIdFromBlock(this)], 1);
		player.addExhaustion(0.025F);
		int faces = Integer.bitCount(getVeinFaces(world, x, y, z));
		if (faces > 0 && EnchantmentHelper.getSilkTouchModifier(player)) {
			ArrayList<ItemStack> drops = new ArrayList<>();
			drops.add(new ItemStack(this, faces));
			ForgeEventFactory.fireBlockHarvesting(drops, world, this, x, y, z, meta, 0, 1.0F, true, player);
			for (ItemStack drop : drops) {
				dropBlockAsItem(world, x, y, z, drop);
			}
		}
		world.setBlockToAir(x, y, z);
	}

	/**
	 * @return A bit for each side that has a vein, 0 if the block is no sculk vein
	 */
	public static int getVeinFaces(World world, int x, int y, int z) {
		if (world.getBlock(x, y, z) instanceof BlockSculkVein) {
			TileEntity tile = world.getTileEntity(x, y, z);
			if (tile instanceof TileEntityGlowLichen) {
				return ((TileEntityGlowLichen) tile).getSideMap();
			}
		}
		return 0;
	}

	private static boolean hasFace(int faces, ForgeDirection face) {
		return (faces & 1 << face.ordinal()) != 0;
	}

	/**
	 * @return true if the block is a vein that is attached to at least one block that can be turned into sculk
	 */
	public static boolean hasReplaceableSupport(World world, int x, int y, int z) {
		int faces = getVeinFaces(world, x, y, z);
		for (ForgeDirection face : ForgeDirection.VALID_DIRECTIONS) {
			if (hasFace(faces, face) && canConvert(world, x + face.offsetX, y + face.offsetY, z + face.offsetZ)) {
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean isReplaceable(IBlockAccess world, int x, int y, int z) {
		return true;
	}

	private static boolean canConvert(World world, int x, int y, int z) {
		return world.blockExists(x, y, z) && SculkSpreader.isReplaceable(world.getBlock(x, y, z), world.getBlockMetadata(x, y, z));
	}

	@Override
	public int useSculkCharge(World world, SculkSpreader.Charge charge, int originX, int originY, int originZ, Random rand) {
		if (convertSupport(world, charge.getX(), charge.getY(), charge.getZ(), rand)) {
			return charge.getAmount() - 1;
		}
		return rand.nextInt(SculkSpreader.CHARGE_DECAY_RATE) == 0 ? charge.getAmount() / 2 : charge.getAmount();
	}

	/**
	 * Turns one of the blocks this vein is attached to into sculk and surrounds it with new veins.
	 */
	private boolean convertSupport(World world, int x, int y, int z, Random rand) {
		int faces = getVeinFaces(world, x, y, z);
		List<ForgeDirection> sides = Arrays.asList(ForgeDirection.VALID_DIRECTIONS.clone());
		Collections.shuffle(sides, rand);
		for (ForgeDirection side : sides) {
			int blockX = x + side.offsetX;
			int blockY = y + side.offsetY;
			int blockZ = z + side.offsetZ;
			if (!hasFace(faces, side) || !canConvert(world, blockX, blockY, blockZ)) {
				continue;
			}
			AxisAlignedBB oldBounds = world.getBlock(blockX, blockY, blockZ).getCollisionBoundingBoxFromPool(world, blockX, blockY, blockZ);
			double oldHeight = oldBounds == null ? blockY : oldBounds.maxY;
			world.setBlock(blockX, blockY, blockZ, ModBlocks.SCULK.get(), 0, 3);
			pushEntitiesUp(world, blockX, blockY, blockZ, oldHeight);
			SculkSpreader.playSpreadSound(world, blockX, blockY, blockZ);
			spread(world, blockX, blockY, blockZ);
			for (ForgeDirection neighbor : ForgeDirection.VALID_DIRECTIONS) {
				if (neighbor != side.getOpposite()) { //The vein the charge is on is handled when the charge leaves
					onSculkDischarged(world, blockX + neighbor.offsetX, blockY + neighbor.offsetY, blockZ + neighbor.offsetZ);
				}
			}
			return true;
		}
		return false;
	}

	/**
	 * Entities that stood on a block that was not a full cube would fall into the sculk.
	 */
	private static void pushEntitiesUp(World world, int x, int y, int z, double oldHeight) {
		if (oldHeight >= y + 1) {
			return;
		}
		List<Entity> entities = world.getEntitiesWithinAABB(Entity.class, AxisAlignedBB.getBoundingBox(x, oldHeight, z, x + 1, y + 1, z + 1));
		for (Entity entity : entities) {
			double offset = y + 1 - entity.boundingBox.minY;
			if (offset > 0 && !entity.noClip) {
				if (entity instanceof EntityPlayerMP) {
					((EntityPlayerMP) entity).setPositionAndUpdate(entity.posX, entity.posY + offset, entity.posZ);
				} else {
					entity.setPosition(entity.posX, entity.posY + offset, entity.posZ);
				}
			}
		}
	}

	/**
	 * Removes the sides that are attached to sculk.
	 */
	@Override
	public void onSculkDischarged(World world, int x, int y, int z) {
		int faces = getVeinFaces(world, x, y, z);
		int newFaces = faces;
		for (ForgeDirection face : ForgeDirection.VALID_DIRECTIONS) {
			if (hasFace(faces, face) && world.getBlock(x + face.offsetX, y + face.offsetY, z + face.offsetZ) == ModBlocks.SCULK.get()) {
				newFaces &= ~(1 << face.ordinal());
			}
		}
		if (newFaces != faces) {
			((TileEntityGlowLichen) world.getTileEntity(x, y, z)).setSideMap(newFaces);
		}
	}

	/**
	 * Spreads from all sides of a vein, or from all sides of any other block, to the blocks around it.
	 *
	 * @return true if at least one new side was placed
	 */
	public boolean spread(World world, int x, int y, int z) {
		boolean isVein = world.getBlock(x, y, z) == this;
		int faces = isVein ? getVeinFaces(world, x, y, z) : ALL_FACES;
		boolean spread = false;
		for (ForgeDirection face : ForgeDirection.VALID_DIRECTIONS) {
			if (!hasFace(faces, face)) {
				continue;
			}
			for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
				if (dir == face || dir == face.getOpposite() || (isVein && hasFace(faces, dir))) {
					continue;
				}
				int nextX = x + dir.offsetX;
				int nextY = y + dir.offsetY;
				int nextZ = z + dir.offsetZ;
				spread |= tryPlaceFace(world, x, y, z, x, y, z, dir) //Inner corner
						|| tryPlaceFace(world, x, y, z, nextX, nextY, nextZ, face) //Straight on
						|| tryPlaceFace(world, x, y, z, nextX + face.offsetX, nextY + face.offsetY, nextZ + face.offsetZ, dir.getOpposite()); //Around the edge
			}
		}
		return spread;
	}

	/**
	 * Attaches a vein to all blocks around a position.
	 *
	 * @return true if at least one new side was placed
	 */
	public boolean coverPosition(World world, int x, int y, int z) {
		boolean spread = false;
		for (ForgeDirection face : ForgeDirection.VALID_DIRECTIONS) {
			spread |= tryPlaceFace(world, x, y, z, x, y, z, face);
		}
		return spread;
	}

	/**
	 * Places a vein that was removed again, as far as the blocks it was attached to are still there.
	 */
	public boolean regrow(World world, int x, int y, int z, int faces) {
		if (!world.isAirBlock(x, y, z) && !CompatMisc.canPlaceWaterlogged(world, x, y, z)) {
			return false;
		}
		int newFaces = 0;
		for (ForgeDirection face : ForgeDirection.VALID_DIRECTIONS) {
			if (hasFace(faces, face) && isDirectionSolid(world, x, y, z, face)) {
				newFaces |= 1 << face.ordinal();
			}
		}
		if (newFaces == 0) {
			return false;
		}
		placeFaces(world, x, y, z, newFaces);
		return true;
	}

	/**
	 * @param sourceX Position of the block the vein spreads from
	 * @param face    The side of the new vein, it is attached to the block in this direction
	 */
	private boolean tryPlaceFace(World world, int sourceX, int sourceY, int sourceZ, int x, int y, int z, ForgeDirection face) {
		int supportX = x + face.offsetX;
		int supportY = y + face.offsetY;
		int supportZ = z + face.offsetZ;
		if (y < CompatBelowCore.getMinY(world) || y >= world.getHeight() || !world.blockExists(x, y, z) || !world.blockExists(supportX, supportY, supportZ)) {
			return false;
		}
		Block support = world.getBlock(supportX, supportY, supportZ);
		if (support == ModBlocks.SCULK.get() || support == ModBlocks.SCULK_CATALYST.get() || support instanceof BlockPistonMoving || !isDirectionSolid(world, x, y, z, face)) {
			return false;
		}
		if (Math.abs(sourceX - x) + Math.abs(sourceY - y) + Math.abs(sourceZ - z) == 2
				&& world.isSideSolid(sourceX - face.offsetX, sourceY - face.offsetY, sourceZ - face.offsetZ, face)) {
			return false; //The edge is covered by another block
		}
		int oldFaces = getVeinFaces(world, x, y, z);
		if (hasFace(oldFaces, face) || (oldFaces == 0 && !canReplace(world, x, y, z))) {
			return false;
		}
		placeFaces(world, x, y, z, oldFaces | 1 << face.ordinal());
		return true;
	}

	private static boolean canReplace(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		if (block.getMaterial().isLiquid()) {
			return CompatMisc.canPlaceWaterlogged(world, x, y, z);
		}
		return block.isReplaceable(world, x, y, z) && !(block instanceof BlockFire);
	}

	private void placeFaces(World world, int x, int y, int z, int faces) {
		if (world.getBlock(x, y, z) != this) {
			boolean waterlogged = CompatMisc.canPlaceWaterlogged(world, x, y, z);
			world.setBlock(x, y, z, this, 0, 2);
			if (waterlogged) {
				CompatMisc.fillWater(world, x, y, z);
			}
		}
		TileEntity tile = world.getTileEntity(x, y, z);
		if (tile instanceof TileEntityGlowLichen) {
			((TileEntityGlowLichen) tile).setSideMap(faces);
		}
	}

	@Override
	public boolean onBlockEventReceived(World world, int x, int y, int z, int id, int param) {
		SculkSpreader.onBlockEvent(world, x, y, z, id, param);
		return true;
	}
}
