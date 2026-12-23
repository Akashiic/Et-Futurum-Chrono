package ganymedes01.etfuturum.blocks.sculk;

import com.google.common.collect.Sets;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Moves the experience absorbed by a sculk catalyst through the world as "charges" and turns the blocks it reaches into sculk.
 * A charge steps over sculk blocks, each converted block costs one point, and it slowly decays when there is nothing left to convert.
 */
public class SculkSpreader {
	public static final int MAX_CHARGE = 1000;
	private static final int MAX_CHARGES = 32;
	/**
	 * Charges this close to the catalyst decay by one point at a time
	 */
	private static final int CATALYST_RADIUS = 4;
	private static final int MAX_DECAY_RADIUS = 24;
	private static final int CHARGE_DECAY_RATE = 10;
	private static final int ADDITIONAL_DECAY_RATE = 5;
	private static final float MAX_DECAY_FACTOR = 0.5F;
	/**
	 * How many updates a charge survives without standing on sculk
	 */
	private static final int UNSUPPORTED_UPDATES = 2;

	/**
	 * Offsets to all neighbors that share a face or an edge with a block
	 */
	private static final int[][] NEIGHBORS = new int[18][];

	static {
		int i = 0;
		for (int x = -1; x <= 1; x++) {
			for (int y = -1; y <= 1; y++) {
				for (int z = -1; z <= 1; z++) {
					int distance = Math.abs(x) + Math.abs(y) + Math.abs(z);
					if (distance == 1 || distance == 2) {
						NEIGHBORS[i++] = new int[]{x, y, z};
					}
				}
			}
		}
	}

	private static Set<Block> replaceableBlocks;

	private final List<Charge> charges = new ArrayList<>();

	public static boolean isReplaceable(Block block, int meta) {
		if (block == ModBlocks.STONE.get()) {
			return meta == 1 || meta == 3 || meta == 5; //Granite, diorite and andesite but not the polished versions
		}
		if (block == ModBlocks.TUFF.get() || block == ModBlocks.BLACKSTONE.get()) {
			return meta == 0;
		}
		return getReplaceableBlocks().contains(block);
	}

	private static Set<Block> getReplaceableBlocks() {
		if (replaceableBlocks == null) {
			Set<Block> set = Sets.newIdentityHashSet();
			Collections.addAll(set, Blocks.stone, Blocks.dirt, Blocks.grass, Blocks.mycelium, Blocks.sand, Blocks.gravel, Blocks.clay, Blocks.sandstone,
					Blocks.hardened_clay, Blocks.stained_hardened_clay, Blocks.netherrack, Blocks.soul_sand, Blocks.end_stone);
			for (ModBlocks block : new ModBlocks[]{ModBlocks.DEEPSLATE, ModBlocks.MUD, ModBlocks.MUDDY_MANGROVE_ROOTS, ModBlocks.MOSS_BLOCK, ModBlocks.COARSE_DIRT,
					ModBlocks.NYLIUM, ModBlocks.BASALT, ModBlocks.SMOOTH_BASALT, ModBlocks.SOUL_SOIL, ModBlocks.CALCITE, ModBlocks.DRIPSTONE_BLOCK, ModBlocks.RED_SANDSTONE}) {
				if (block.isEnabled()) {
					set.add(block.get());
				}
			}
			replaceableBlocks = set;
		}
		return replaceableBlocks;
	}

	public void addCharges(int x, int y, int z, int amount) {
		while (amount > 0 && charges.size() < MAX_CHARGES) {
			int charge = Math.min(amount, MAX_CHARGE);
			charges.add(new Charge(x, y, z, charge));
			amount -= charge;
		}
	}

	public boolean isEmpty() {
		return charges.isEmpty();
	}

	public int getTotalCharge() {
		int total = 0;
		for (Charge charge : charges) {
			total += charge.amount;
		}
		return total;
	}

	/**
	 * @return true if anything that has to be saved changed
	 */
	public boolean update(World world, int originX, int originY, int originZ) {
		if (charges.isEmpty()) {
			return false;
		}
		List<Charge> remaining = new ArrayList<>(charges.size());
		for (Charge charge : charges) {
			if (world.blockExists(charge.x, charge.y, charge.z)) {
				charge.update(world, originX, originY, originZ);
			}
			if (charge.amount > 0 && !mergeInto(remaining, charge)) {
				remaining.add(charge);
			}
		}
		charges.clear();
		charges.addAll(remaining);
		return true;
	}

	private static boolean mergeInto(List<Charge> charges, Charge charge) {
		for (Charge other : charges) {
			if (other.x == charge.x && other.y == charge.y && other.z == charge.z && other.amount + charge.amount <= MAX_CHARGE) {
				other.amount += charge.amount;
				other.delay = Math.min(other.delay, charge.delay);
				return true;
			}
		}
		return false;
	}

	public void readFromNBT(NBTTagCompound compound) {
		charges.clear();
		NBTTagList list = compound.getTagList("Charges", Constants.NBT.TAG_COMPOUND);
		for (int i = 0; i < list.tagCount() && i < MAX_CHARGES; i++) {
			NBTTagCompound tag = list.getCompoundTagAt(i);
			Charge charge = new Charge(tag.getInteger("X"), tag.getInteger("Y"), tag.getInteger("Z"), MathHelper.clamp_int(tag.getInteger("Charge"), 0, MAX_CHARGE));
			charge.unsupportedUpdates = tag.getByte("Unsupported");
			charges.add(charge);
		}
	}

	public void writeToNBT(NBTTagCompound compound) {
		NBTTagList list = new NBTTagList();
		for (Charge charge : charges) {
			NBTTagCompound tag = new NBTTagCompound();
			tag.setInteger("X", charge.x);
			tag.setInteger("Y", charge.y);
			tag.setInteger("Z", charge.z);
			tag.setInteger("Charge", charge.amount);
			tag.setByte("Unsupported", (byte) charge.unsupportedUpdates);
			list.appendTag(tag);
		}
		compound.setTag("Charges", list);
	}

	/**
	 * Decay of a charge that stands on plain sculk. The further away from the catalyst, the more of it is lost at once.
	 */
	public static int decay(Charge charge, int originX, int originY, int originZ, Random rand) {
		if (rand.nextInt(CHARGE_DECAY_RATE) != 0 || rand.nextInt(ADDITIONAL_DECAY_RATE) != 0) {
			return charge.amount;
		}
		int dX = charge.x - originX;
		int dY = charge.y - originY;
		int dZ = charge.z - originZ;
		float outerDistance = MathHelper.sqrt_float(dX * dX + dY * dY + dZ * dZ) - CATALYST_RADIUS;
		if (outerDistance <= 0) {
			return charge.amount - 1;
		}
		float maxReach = MAX_DECAY_RADIUS - CATALYST_RADIUS;
		float factor = Math.min(1.0F, (outerDistance * outerDistance) / (maxReach * maxReach));
		return charge.amount - Math.max(1, (int) (charge.amount * factor * MAX_DECAY_FACTOR));
	}

	/**
	 * Sculk only spreads to blocks that have at least one open side.
	 */
	private static boolean isExposed(World world, int x, int y, int z) {
		for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
			Block block = world.getBlock(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ);
			Material material = block.getMaterial();
			if (material != Material.lava && !world.isSideSolid(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ, dir.getOpposite(), false) && !block.isOpaqueCube()) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Charges can always move through faces but need a gap in at least one of the two shared neighbors to go around an edge.
	 */
	private static boolean canMove(World world, int x, int y, int z, int[] offset) {
		if (Math.abs(offset[0]) + Math.abs(offset[1]) + Math.abs(offset[2]) == 1) {
			return true;
		}
		return (offset[0] != 0 && isOpen(world, x, y, z, offset[0], 0, 0))
				|| (offset[1] != 0 && isOpen(world, x, y, z, 0, offset[1], 0))
				|| (offset[2] != 0 && isOpen(world, x, y, z, 0, 0, offset[2]));
	}

	private static boolean isOpen(World world, int x, int y, int z, int offsetX, int offsetY, int offsetZ) {
		return !world.getBlock(x + offsetX, y + offsetY, z + offsetZ).isNormalCube(world, x + offsetX, y + offsetY, z + offsetZ);
	}

	public static class Charge {
		private int x;
		private int y;
		private int z;
		private int amount;
		private int delay;
		private int unsupportedUpdates;

		private Charge(int x, int y, int z, int amount) {
			this.x = x;
			this.y = y;
			this.z = z;
			this.amount = amount;
		}

		public int getX() {
			return x;
		}

		public int getY() {
			return y;
		}

		public int getZ() {
			return z;
		}

		public int getAmount() {
			return amount;
		}

		private void update(World world, int originX, int originY, int originZ) {
			if (delay > 0) {
				delay--;
				return;
			}
			delay = 1;

			int start = world.rand.nextInt(NEIGHBORS.length);
			int step = world.rand.nextBoolean() ? 5 : 7; //Both are coprime to 18, so every neighbor is visited once in a varying order
			int[] sculkNeighbor = null;
			for (int i = 0; i < NEIGHBORS.length; i++) {
				int[] offset = NEIGHBORS[(start + i * step) % NEIGHBORS.length];
				int blockX = x + offset[0];
				int blockY = y + offset[1];
				int blockZ = z + offset[2];
				if (blockY < 0 || blockY >= world.getHeight() || !world.blockExists(blockX, blockY, blockZ) || !canMove(world, x, y, z, offset)) {
					continue;
				}
				Block block = world.getBlock(blockX, blockY, blockZ);
				if (block instanceof ISculkSpreadable) {
					sculkNeighbor = offset;
				} else if (isReplaceable(block, world.getBlockMetadata(blockX, blockY, blockZ)) && isExposed(world, blockX, blockY, blockZ)) {
					convert(world, blockX, blockY, blockZ);
					return;
				}
			}

			Block current = world.getBlock(x, y, z);
			if (current instanceof ISculkSpreadable) {
				unsupportedUpdates = 0;
				amount = ((ISculkSpreadable) current).useSculkCharge(world, this, originX, originY, originZ, world.rand);
			} else if (sculkNeighbor == null && ++unsupportedUpdates >= UNSUPPORTED_UPDATES) {
				amount = 0;
			}

			if (sculkNeighbor != null) {
				moveTo(x + sculkNeighbor[0], y + sculkNeighbor[1], z + sculkNeighbor[2]);
			}
		}

		private void convert(World world, int blockX, int blockY, int blockZ) {
			Block sculk = ModBlocks.SCULK.get();
			world.setBlock(blockX, blockY, blockZ, sculk, 0, 3);
			world.addBlockEvent(blockX, blockY, blockZ, sculk, 0, 0); //Particles
			world.playSoundEffect(blockX + 0.5D, blockY + 0.5D, blockZ + 0.5D, Reference.MCAssetVer + ":block.sculk.spread", 1.0F, 1.0F);
			amount--;
			moveTo(blockX, blockY, blockZ);
		}

		private void moveTo(int x, int y, int z) {
			this.x = x;
			this.y = y;
			this.z = z;
			unsupportedUpdates = 0;
		}
	}
}
