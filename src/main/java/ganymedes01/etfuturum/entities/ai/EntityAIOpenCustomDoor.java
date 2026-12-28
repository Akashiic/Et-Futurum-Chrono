package ganymedes01.etfuturum.entities.ai;

import net.minecraft.block.BlockDoor;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/*
 * Copy paste from vanilla and adapted to work with other doors
 */
public class EntityAIOpenCustomDoor extends EntityAICustomDoorInteract {

	/**
	 * Doors of other mods take a while to close, and are still open until then. Longer than the 6 ticks of the wooden doors of MalisisDoors.
	 */
	private static final int CLOSING_TIME = 10;

	/**
	 * When the doors of a world were last closed by a mob. Holds only those that may still be closing.
	 */
	private static final Map<World, Map<ChunkCoordinates, Long>> CLOSING = new WeakHashMap<>();

	/**
	 * If the entity close the door
	 */
	boolean closeDoor;
	/**
	 * The temporisation before the entity close the door (in ticks, always 20 = 1 second)
	 */
	int closeDoorTemporisation;

	public EntityAIOpenCustomDoor(EntityLiving p_i1644_1_, boolean p_i1644_2_) {
		super(p_i1644_1_);
		theEntity = p_i1644_1_;
		closeDoor = p_i1644_2_;
	}

	@Override
	public boolean continueExecuting() {
		return closeDoor && closeDoorTemporisation > 0 && super.continueExecuting();
	}

	@Override
	public void startExecuting() {
		closeDoorTemporisation = 20;
		doorBlock.func_150014_a(theEntity.worldObj, entityPosX, entityPosY, entityPosZ, true);
	}

	@Override
	public void resetTask() {
		if (closeDoor)
			close(theEntity.worldObj, doorBlock, entityPosX, entityPosY, entityPosZ);
	}

	/**
	 * Only a door that is open and not closing yet: MalisisDoors takes the call to close for a switch, and the second mob to go through a door would open it again.
	 */
	private static void close(World world, BlockDoor door, int x, int y, int z) {
		if (world.getBlock(x, y, z) != door || (door.func_150012_g(world, x, y, z) & 4) == 0) {
			return;
		}
		long now = world.getTotalWorldTime();
		Map<ChunkCoordinates, Long> closing = CLOSING.computeIfAbsent(world, w -> new HashMap<>());
		// The other way round is a clock that was set back
		closing.values().removeIf(since -> now - since > CLOSING_TIME || since > now);
		if (closing.putIfAbsent(new ChunkCoordinates(x, y, z), now) == null) {
			door.func_150014_a(world, x, y, z, false);
		}
	}

	@Override
	public void updateTask() {
		--closeDoorTemporisation;
		super.updateTask();
	}
}