package ganymedes01.etfuturum.blocks.sculk;

import com.google.common.collect.Sets;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.blocks.BlockSculkVein;
import ganymedes01.etfuturum.client.particle.CustomParticles;
import ganymedes01.etfuturum.compat.CompatBelowCore;
import ganymedes01.etfuturum.compat.CompatMisc;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Moves the experience absorbed by a sculk catalyst through the world as "charges".
 * A charge walks over sculk and sculk veins and covers the blocks around it with new veins. Veins turn the block they are attached to into sculk,
 * which costs one point each. Charges on sculk that is far enough away from the catalyst sometimes grow a sculk sensor or a sculk shrieker.
 */
public class SculkSpreader {
	public static final int MAX_CHARGE = 1000;
	private static final int MAX_CHARGES = 32;
	private static final int MAX_DISTANCE = 1024;
	/**
	 * Charges this close to the catalyst decay by one point at a time and do not grow anything
	 */
	private static final int NO_GROWTH_RADIUS = 4;
	private static final int MAX_DECAY_RADIUS = 24;
	public static final int CHARGE_DECAY_RATE = 10;
	private static final int ADDITIONAL_DECAY_RATE = 5;
	private static final float MAX_DECAY_FACTOR = 0.5F;
	private static final int GROWTH_COST = 10;
	private static final int SHRIEKER_RATE = 11;
	private static final int MAX_NEARBY_GROWTHS = 2;

	private static final int EVENT_DISCHARGE = 0;
	private static final int EVENT_CHARGE = 1;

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
			if (charge.isTooFarAway(originX, originY, originZ)) {
				continue;
			}
			if (world.blockExists(charge.x, charge.y, charge.z)) {
				charge.update(world, originX, originY, originZ);
			}
			if (charge.amount <= 0) {
				sendEvent(world, charge, EVENT_DISCHARGE, 0);
			} else if (!mergeInto(remaining, charge)) {
				remaining.add(charge);
			}
		}
		for (Charge charge : remaining) {
			if (charge.faces != Charge.UNKNOWN_FACES) {
				int particles = (int) (Math.log1p(charge.amount) / 2.3D);
				sendEvent(world, charge, EVENT_CHARGE, Math.min(particles, 3) << 6 | charge.faces);
			}
		}
		charges.clear();
		charges.addAll(remaining);
		return true;
	}

	private static void sendEvent(World world, Charge charge, int event, int param) {
		if (world.blockExists(charge.x, charge.y, charge.z)) {
			Block block = world.getBlock(charge.x, charge.y, charge.z);
			if (block instanceof ISculkSpreadable) {
				world.addBlockEvent(charge.x, charge.y, charge.z, block, event, param);
			}
		}
	}

	/**
	 * Shows the particles of a charge. Has to be called when a block receives an event.
	 */
	public static void onBlockEvent(World world, int x, int y, int z, int event, int param) {
		if (world.isRemote) {
			if (event == EVENT_CHARGE) {
				CustomParticles.spawnSculkCharge(world, x, y, z, (param >> 6 & 3) + 1, param & 63);
			} else if (event == EVENT_DISCHARGE) {
				CustomParticles.spawnSculkDischarge(world, x, y, z);
			}
		}
	}

	private static boolean mergeInto(List<Charge> charges, Charge charge) {
		for (Charge other : charges) {
			if (other.x == charge.x && other.y == charge.y && other.z == charge.z && other.amount + charge.amount <= MAX_CHARGE) {
				other.amount += charge.amount;
				other.updateDelay = Math.min(other.updateDelay, charge.updateDelay);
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
			if (tag.hasKey("Faces")) {
				charge.decayDelay = tag.getByte("DecayDelay");
				charge.updateDelay = tag.getByte("UpdateDelay");
				charge.faces = tag.getByte("Faces");
			}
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
			tag.setByte("DecayDelay", (byte) charge.decayDelay);
			tag.setByte("UpdateDelay", (byte) charge.updateDelay);
			tag.setByte("Faces", (byte) charge.faces);
			list.appendTag(tag);
		}
		compound.setTag("Charges", list);
	}

	/**
	 * What happens to a charge on plain sculk: it either grows something on top of the block or decays.
	 * The further away from the catalyst, the more of it is lost at once.
	 */
	public static int growOrDecay(World world, Charge charge, int originX, int originY, int originZ, Random rand) {
		if (rand.nextInt(CHARGE_DECAY_RATE) != 0) {
			return charge.amount;
		}
		float distance = MathHelper.sqrt_float(square(charge.x - originX) + square(charge.y - originY) + square(charge.z - originZ));
		if (distance >= NO_GROWTH_RADIUS && canGrow(world, charge.x, charge.y, charge.z)) {
			if (rand.nextInt(GROWTH_COST) < charge.amount) {
				grow(world, charge.x, charge.y + 1, charge.z, rand);
			}
			return Math.max(0, charge.amount - GROWTH_COST);
		}
		if (rand.nextInt(ADDITIONAL_DECAY_RATE) != 0) {
			return charge.amount;
		}
		if (distance < NO_GROWTH_RADIUS) {
			return charge.amount - 1;
		}
		float factor = Math.min(1.0F, square(distance - NO_GROWTH_RADIUS) / square(MAX_DECAY_RADIUS - NO_GROWTH_RADIUS));
		return charge.amount - Math.max(1, (int) (charge.amount * factor * MAX_DECAY_FACTOR));
	}

	private static float square(float value) {
		return value * value;
	}

	private static boolean canGrow(World world, int x, int y, int z) {
		if (y + 1 >= world.getHeight() || (!world.isAirBlock(x, y + 1, z) && !CompatMisc.canPlaceWaterlogged(world, x, y + 1, z))
				|| !world.checkChunksExist(x - 4, y, z - 4, x + 4, y, z + 4)) {
			return false;
		}
		int growths = 0;
		for (int blockX = x - 4; blockX <= x + 4; blockX++) {
			for (int blockY = y; blockY <= y + 2; blockY++) {
				for (int blockZ = z - 4; blockZ <= z + 4; blockZ++) {
					Block block = world.getBlock(blockX, blockY, blockZ);
					if ((block == ModBlocks.SCULK_SENSOR.get() || block == ModBlocks.SCULK_SHRIEKER.get()) && ++growths > MAX_NEARBY_GROWTHS) {
						return false;
					}
				}
			}
		}
		return true;
	}

	private static void grow(World world, int x, int y, int z, Random rand) {
		Block block = rand.nextInt(SHRIEKER_RATE) == 0 ? ModBlocks.SCULK_SHRIEKER.get() : ModBlocks.SCULK_SENSOR.get();
		boolean waterlogged = CompatMisc.canPlaceWaterlogged(world, x, y, z);
		world.setBlock(x, y, z, block, 0, 3);
		if (waterlogged) {
			CompatMisc.fillWater(world, x, y, z);
		}
		world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, block.stepSound.func_150496_b(), 1.0F, block.stepSound.getPitch() * 0.8F);
	}

	public static void playSpreadSound(World world, int x, int y, int z) {
		world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":block.sculk.spread", 1.0F, 1.0F);
	}

	/**
	 * Charges can always move through faces but need a gap in at least one of the two shared neighbors to go around an edge.
	 */
	private static boolean canMove(World world, int x, int y, int z, int[] offset) {
		if (Math.abs(offset[0]) + Math.abs(offset[1]) + Math.abs(offset[2]) == 1) {
			return true;
		}
		return (offset[0] != 0 && isOpen(world, x, y, z, offset[0] < 0 ? ForgeDirection.WEST : ForgeDirection.EAST))
				|| (offset[1] != 0 && isOpen(world, x, y, z, offset[1] < 0 ? ForgeDirection.DOWN : ForgeDirection.UP))
				|| (offset[2] != 0 && isOpen(world, x, y, z, offset[2] < 0 ? ForgeDirection.NORTH : ForgeDirection.SOUTH));
	}

	private static boolean isOpen(World world, int x, int y, int z, ForgeDirection dir) {
		return !world.isSideSolid(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ, dir.getOpposite());
	}

	public static class Charge {
		/**
		 * Charges that did not reach any sculk yet
		 */
		private static final int UNKNOWN_FACES = -1;

		private int x;
		private int y;
		private int z;
		private int amount;
		private int updateDelay;
		/**
		 * How many updates the charge survives without standing on sculk
		 */
		private int decayDelay = 1;
		/**
		 * The sides of the vein the charge was last on, 0 on all other sculk blocks
		 */
		private int faces = UNKNOWN_FACES;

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

		private boolean isTooFarAway(int originX, int originY, int originZ) {
			return Math.max(Math.max(Math.abs(x - originX), Math.abs(y - originY)), Math.abs(z - originZ)) > MAX_DISTANCE;
		}

		private void update(World world, int originX, int originY, int originZ) {
			if (amount <= 0) {
				return;
			}
			if (updateDelay > 0) {
				updateDelay--;
				return;
			}
			if (spreadVeins(world)) {
				playSpreadSound(world, x, y, z);
			}
			Block block = world.getBlock(x, y, z);
			ISculkSpreadable sculk = block instanceof ISculkSpreadable ? (ISculkSpreadable) block : null;
			if (sculk != null) {
				amount = sculk.useSculkCharge(world, this, originX, originY, originZ, world.rand);
			} else if (decayDelay <= 0) {
				amount = 0;
			}
			if (amount <= 0) {
				if (sculk != null) {
					sculk.onSculkDischarged(world, x, y, z);
				}
				return;
			}

			int[] movement = findMovement(world);
			if (movement != null) {
				if (sculk != null) {
					sculk.onSculkDischarged(world, x, y, z);
				}
				x += movement[0];
				y += movement[1];
				z += movement[2];
			}
			if (world.getBlock(x, y, z) instanceof ISculkSpreadable) {
				faces = BlockSculkVein.getVeinFaces(world, x, y, z);
			}
			decayDelay = sculk != null ? 1 : Math.max(decayDelay - 1, 0);
			updateDelay = 1;
		}

		private boolean spreadVeins(World world) {
			BlockSculkVein vein = (BlockSculkVein) ModBlocks.SCULK_VEIN.get();
			if (!(world.getBlock(x, y, z) instanceof ISculkSpreadable)) {
				if (faces == UNKNOWN_FACES) {
					return vein.coverPosition(world, x, y, z);
				}
				if (faces != 0) { //Something removed the vein the charge was on
					return vein.regrow(world, x, y, z, faces);
				}
			}
			return vein.spread(world, x, y, z);
		}

		/**
		 * @return The offset to a random sculk block next to this one, veins that still have something to convert are preferred
		 */
		private int[] findMovement(World world) {
			int[] movement = null;
			List<int[]> offsets = Arrays.asList(NEIGHBORS.clone());
			Collections.shuffle(offsets, world.rand);
			for (int[] offset : offsets) {
				int blockX = x + offset[0];
				int blockY = y + offset[1];
				int blockZ = z + offset[2];
				if (blockY < CompatBelowCore.getMinY(world) || blockY >= world.getHeight() || !world.blockExists(blockX, blockY, blockZ)
						|| !(world.getBlock(blockX, blockY, blockZ) instanceof ISculkSpreadable) || !canMove(world, x, y, z, offset)) {
					continue;
				}
				movement = offset;
				if (BlockSculkVein.hasReplaceableSupport(world, blockX, blockY, blockZ)) {
					break;
				}
			}
			return movement;
		}
	}
}
