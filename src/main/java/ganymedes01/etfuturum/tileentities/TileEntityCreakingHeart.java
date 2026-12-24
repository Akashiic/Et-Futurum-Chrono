package ganymedes01.etfuturum.tileentities;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.blocks.BlockCreakingHeart;
import ganymedes01.etfuturum.client.particle.CustomParticles;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.core.utils.helpers.BlockPos;
import ganymedes01.etfuturum.entities.EntityCreaking;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.UUID;

/**
 * Checks if the heart has to wake up or go to sleep, and spawns the creaking that protects it at night. Also knows if it was generated with a tree.
 */
public class TileEntityCreakingHeart extends TileEntity {

	private static final int UPDATE_INTERVAL = 20;
	private static final int PLAYER_RANGE = 32;
	private static final double MAX_CREAKING_DISTANCE = 34;
	private static final int SPAWN_TRIES = 5;
	private static final int SPAWN_RANGE = 16;
	private static final int SPAWN_HEIGHT = 8;
	/** How long an unloaded creaking is waited for after the heart was loaded. */
	private static final int LOADING_TIME = 30;

	private static final int HURT_EVENT = 1;
	private static final int HURT_TIME = 100;
	private static final int HURT_PARTICLE_TIME = 50;
	private static final int HURT_SOUND_INTERVAL = 10;
	private static final int RESIN_DISTANCE = 2;
	private static final int MAX_RESIN_POSITIONS = 64;
	private static final int ORANGE = 0xFC7812;
	private static final int GRAY = 0x5F5F5F;

	private boolean natural;
	private UUID creakingId;
	private EntityCreaking creaking;
	private int waitingTime;
	private int hurtTime;
	private double hurtX, hurtY, hurtZ;
	private int comparatorOutput;

	public boolean isNatural() {
		return natural;
	}

	/**
	 * @param natural If breaking it gives experience, for generated ones
	 */
	public void setNatural(boolean natural) {
		this.natural = natural;
		markDirty();
	}

	@Override
	public void updateEntity() {
		if (worldObj.isRemote) {
			if (hurtTime > 0) {
				if (hurtTime-- > HURT_TIME - HURT_PARTICLE_TIME) {
					spawnTrail(true);
					spawnTrail(false);
				}
			}
			return;
		}
		updateComparator();
		if (hurtTime > 0) {
			if (hurtTime % HURT_SOUND_INTERVAL == 0) {
				playHurtSound();
			}
			hurtTime--;
		}
		if ((worldObj.getTotalWorldTime() + xCoord + zCoord) % UPDATE_INTERVAL == 0 && getBlockType() instanceof BlockCreakingHeart heart) {
			updateCreaking(heart);
		}
	}

	private void updateCreaking(BlockCreakingHeart heart) {
		EntityCreaking protector = getCreaking();
		heart.updateState(worldObj, xCoord, yCoord, zCoord, creakingId != null);
		if (protector != null) {
			if (!BlockCreakingHeart.isNight(worldObj) && !protector.isNoDespawnRequired() || getCreakingDistance() > MAX_CREAKING_DISTANCE || protector.isPlayerStuckInside()) {
				removeCreaking(null);
			}
		} else if (creakingId == null && heart.isAwake(worldObj, xCoord, yCoord, zCoord) && canSpawn()) {
			spawnCreaking();
		}
	}

	private boolean canSpawn() {
		return ConfigEntities.enableCreakings && worldObj.difficultySetting != EnumDifficulty.PEACEFUL && worldObj.getGameRules().getGameRuleBooleanValue("doMobSpawning")
				&& worldObj.getClosestPlayer(xCoord, yCoord, zCoord, PLAYER_RANGE) != null;
	}

	private void spawnCreaking() {
		for (int i = 0; i < SPAWN_TRIES; i++) {
			int x = xCoord + MathHelper.getRandomIntegerInRange(worldObj.rand, -SPAWN_RANGE, SPAWN_RANGE);
			int z = zCoord + MathHelper.getRandomIntegerInRange(worldObj.rand, -SPAWN_RANGE, SPAWN_RANGE);
			if (!worldObj.blockExists(x, yCoord, z)) {
				continue;
			}
			for (int y = yCoord + SPAWN_HEIGHT; y >= yCoord - SPAWN_HEIGHT; y--) {
				if (!worldObj.isAirBlock(x, y, z) || !World.doesBlockHaveSolidTopSurface(worldObj, x, y - 1, z)) {
					continue;
				}
				EntityCreaking spawned = new EntityCreaking(worldObj);
				spawned.setLocationAndAngles(x + 0.5D, y, z + 0.5D, worldObj.rand.nextFloat() * 360, 0);
				if (!worldObj.getCollidingBoundingBoxes(spawned, spawned.boundingBox).isEmpty() || worldObj.isAnyLiquid(spawned.boundingBox)) {
					break;
				}
				spawned.setHeart(new BlockPos(xCoord, yCoord, zCoord));
				spawned.onSpawnWithEgg(null);
				creaking = spawned;
				creakingId = spawned.getUniqueID();
				markDirty();
				worldObj.spawnEntityInWorld(spawned);
				spawned.spawnExplosionParticle();
				spawned.playSound(Reference.MCAssetVer + ":entity.creaking.spawn", 1, 1);
				worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, Reference.MCAssetVer + ":block.creaking_heart.spawn", 1, 1);
				return;
			}
		}
	}

	public boolean hasCreaking() {
		return creakingId != null;
	}

	private EntityCreaking getCreaking() {
		if (creakingId == null) {
			return null;
		}
		if (creaking != null && !creaking.isDead) {
			return creaking;
		}
		creaking = null;
		for (Entity entity : worldObj.loadedEntityList) {
			if (entity instanceof EntityCreaking found && !found.isDead && creakingId.equals(found.getUniqueID())) {
				creaking = found;
				waitingTime = 0;
				return creaking;
			}
		}
		waitingTime += UPDATE_INTERVAL;
		if (waitingTime > LOADING_TIME) {
			setNoCreaking();
		}
		return null;
	}

	private void setNoCreaking() {
		creaking = null;
		creakingId = null;
		waitingTime = 0;
		markDirty();
	}

	public boolean isProtector(EntityCreaking entity) {
		if (creakingId == null || !creakingId.equals(entity.getUniqueID())) {
			return false;
		}
		creaking = entity;
		return true;
	}

	/**
	 * @param source What broke the heart, or null if the creaking just goes away
	 */
	public void removeCreaking(DamageSource source) {
		if (worldObj.isRemote) {
			return;
		}
		EntityCreaking protector = getCreaking();
		if (protector != null) {
			if (source == null) {
				protector.tearDown();
			} else {
				protector.dieWithHeart(source);
			}
		}
		setNoCreaking();
	}

	/* The comparator output */

	private double getCreakingDistance() {
		return creaking.getDistance(xCoord + 0.5D, yCoord, zCoord + 0.5D);
	}

	private void updateComparator() {
		int output = 0;
		if (creaking != null && !creaking.isDead) {
			output = 15 - (int) (Math.min(getCreakingDistance(), PLAYER_RANGE) / PLAYER_RANGE * 15);
		}
		if (output != comparatorOutput) {
			comparatorOutput = output;
			worldObj.func_147453_f/*updateNeighborsAboutBlockChange*/(xCoord, yCoord, zCoord, getBlockType());
		}
	}

	public int getComparatorOutput() {
		return comparatorOutput;
	}

	/* What happens when a player hits the creaking */

	public void onCreakingHurt(EntityCreaking entity) {
		if (hurtTime > 0) {
			return;
		}
		if (getBlockType() instanceof BlockCreakingHeart heart && heart.isAwake(worldObj, xCoord, yCoord, zCoord)) {
			int count = MathHelper.getRandomIntegerInRange(worldObj.rand, 2, 3);
			for (int i = 0; i < count; i++) {
				spreadResin();
			}
		}
		hurtTime = HURT_TIME;
		setHurtPosition(entity);
		worldObj.addBlockEvent(xCoord, yCoord, zCoord, getBlockType(), HURT_EVENT, entity.getEntityId());
	}

	private void setHurtPosition(EntityCreaking entity) {
		hurtX = entity.posX;
		hurtY = entity.boundingBox.minY + entity.height / 2;
		hurtZ = entity.posZ;
	}

	private void playHurtSound() {
		if (creaking != null && !creaking.isDead) {
			setHurtPosition(creaking);
		}
		double progress = 0.2D + 0.8D * (HURT_TIME - hurtTime) / HURT_TIME;
		worldObj.playSoundEffect(hurtX + (xCoord + 0.5D - hurtX) * progress, hurtY + (yCoord + 0.5D - hurtY) * progress, hurtZ + (zCoord + 0.5D - hurtZ) * progress,
				Reference.MCAssetVer + ":block.creaking_heart.hurt", hurtTime / 2F / HURT_TIME + 0.5F, 1);
	}

	@Override
	public boolean receiveClientEvent(int event, int value) {
		if (event != HURT_EVENT) {
			return super.receiveClientEvent(event, value);
		}
		if (worldObj.isRemote && worldObj.getEntityByID(value) instanceof EntityCreaking entity) {
			creaking = entity;
			hurtTime = HURT_TIME;
			for (int i = 0; i < 20; i++) {
				spawnTrail(false);
			}
		}
		return true;
	}

	private void spawnTrail(boolean toCreaking) {
		if (creaking == null || creaking.isDead) {
			return;
		}
		double x = creaking.posX + (worldObj.rand.nextDouble() - 0.5D) * creaking.width;
		double y = creaking.boundingBox.minY + worldObj.rand.nextDouble() * creaking.height;
		double z = creaking.posZ + (worldObj.rand.nextDouble() - 0.5D) * creaking.width;
		double heartX = xCoord + worldObj.rand.nextDouble();
		double heartY = yCoord + worldObj.rand.nextDouble();
		double heartZ = zCoord + worldObj.rand.nextDouble();
		int time = worldObj.rand.nextInt(40) + 10;
		if (toCreaking) {
			CustomParticles.spawnTrail(worldObj, heartX, heartY, heartZ, x, y, z, ORANGE, time);
		} else {
			CustomParticles.spawnTrail(worldObj, x, y, z, heartX, heartY, heartZ, GRAY, time);
		}
	}

	/**
	 * Puts a resin clump on the nearest pale oak log that is connected to the heart and has space for it.
	 */
	private void spreadResin() {
		if (!ModBlocks.RESIN_CLUMP.isEnabled()) {
			return;
		}
		Map<BlockPos, Integer> distances = new HashMap<>();
		Queue<BlockPos> positions = new ArrayDeque<>();
		BlockPos start = new BlockPos(xCoord, yCoord, zCoord);
		distances.put(start, 0);
		positions.add(start);
		for (int i = 0; i < MAX_RESIN_POSITIONS && !positions.isEmpty(); i++) {
			BlockPos pos = positions.remove();
			int distance = distances.get(pos);
			if (distance > 0 && placeResin(pos)) {
				return;
			}
			if (distance == RESIN_DISTANCE) {
				continue;
			}
			for (ForgeDirection side : getShuffledSides()) {
				BlockPos next = new BlockPos(pos.getX() + side.offsetX, pos.getY() + side.offsetY, pos.getZ() + side.offsetZ);
				if (!distances.containsKey(next) && BlockCreakingHeart.isLog(worldObj, next.getX(), next.getY(), next.getZ())) {
					distances.put(next, distance + 1);
					positions.add(next);
				}
			}
		}
	}

	private boolean placeResin(BlockPos log) {
		for (ForgeDirection side : getShuffledSides()) {
			int x = log.getX() + side.offsetX;
			int y = log.getY() + side.offsetY;
			int z = log.getZ() + side.offsetZ;
			boolean isNew = worldObj.isAirBlock(x, y, z);
			if (!isNew && worldObj.getBlock(x, y, z) != ModBlocks.RESIN_CLUMP.get()) {
				continue;
			}
			int sideBit = 1 << side.getOpposite().ordinal();
			if (isNew) {
				worldObj.setBlock(x, y, z, ModBlocks.RESIN_CLUMP.get(), 0, 3);
			}
			if (worldObj.getTileEntity(x, y, z) instanceof TileEntityGlowLichen resin && (isNew || (resin.getSideMap() & sideBit) == 0)) {
				resin.setSideMap(isNew ? sideBit : resin.getSideMap() | sideBit);
				worldObj.markBlockForUpdate(x, y, z);
				Block.SoundType sound = ModBlocks.RESIN_CLUMP.get().stepSound;
				worldObj.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, sound.func_150496_b/*getPlaceSound*/(), (sound.getVolume() + 1) / 2, sound.getPitch() * 0.8F);
				return true;
			}
		}
		return false;
	}

	private List<ForgeDirection> getShuffledSides() {
		List<ForgeDirection> sides = Arrays.asList(ForgeDirection.VALID_DIRECTIONS.clone());
		Collections.shuffle(sides, worldObj.rand);
		return sides;
	}

	@Override
	public boolean shouldRefresh(Block oldBlock, Block newBlock, int oldMeta, int newMeta, World world, int x, int y, int z) {
		return oldBlock != newBlock;
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		natural = nbt.getBoolean("natural");
		creakingId = nbt.hasKey("creakingMost") ? new UUID(nbt.getLong("creakingMost"), nbt.getLong("creakingLeast")) : null;
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setBoolean("natural", natural);
		if (creakingId != null) {
			nbt.setLong("creakingMost", creakingId.getMostSignificantBits());
			nbt.setLong("creakingLeast", creakingId.getLeastSignificantBits());
		}
	}
}
