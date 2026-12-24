package ganymedes01.etfuturum.entities.ai;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLiving;
import net.minecraft.world.EnumDifficulty;

/**
 * Breaks wooden doors, those of this mod as well. Unlike zombies, it does so in normal difficulty too.
 */
public class EntityAIBreakCustomDoor extends EntityAICustomDoorInteract {

	private static final int BREAK_TIME = 240;
	private static final int BREAK_STAGES = 10;
	private static final double RANGE_SQ = 4;

	private int time;
	private int stage;

	public EntityAIBreakCustomDoor(EntityLiving mob) {
		super(mob);
		setMutexBits(1);
	}

	@Override
	protected boolean canOpen(BlockDoor door, int x, int y, int z) {
		return door.getMaterial() == Material.wood;
	}

	private boolean isOpen() {
		return doorBlock.func_150015_f/*isDoorOpen*/(theEntity.worldObj, entityPosX, entityPosY, entityPosZ);
	}

	@Override
	public boolean shouldExecute() {
		return theEntity.worldObj.difficultySetting.getDifficultyId() >= EnumDifficulty.NORMAL.getDifficultyId()
				&& theEntity.worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing") && super.shouldExecute() && !isOpen();
	}

	@Override
	public boolean continueExecuting() {
		return time <= BREAK_TIME && theEntity.worldObj.getBlock(entityPosX, entityPosY, entityPosZ) == doorBlock && !isOpen()
				&& theEntity.getDistanceSq(entityPosX, entityPosY, entityPosZ) < RANGE_SQ;
	}

	@Override
	public void startExecuting() {
		super.startExecuting();
		time = 0;
		stage = -1;
	}

	@Override
	public void resetTask() {
		theEntity.worldObj.destroyBlockInWorldPartially(theEntity.getEntityId(), entityPosX, entityPosY, entityPosZ, -1);
	}

	@Override
	public void updateTask() {
		super.updateTask();
		if (theEntity.getRNG().nextInt(20) == 0) {
			theEntity.worldObj.playAuxSFX(1010, entityPosX, entityPosY, entityPosZ, 0);
			theEntity.swingItem();
		}
		time++;
		int newStage = time * BREAK_STAGES / BREAK_TIME;
		if (newStage != stage) {
			theEntity.worldObj.destroyBlockInWorldPartially(theEntity.getEntityId(), entityPosX, entityPosY, entityPosZ, newStage);
			stage = newStage;
		}
		if (time == BREAK_TIME) {
			theEntity.worldObj.setBlockToAir(entityPosX, entityPosY, entityPosZ);
			theEntity.worldObj.playAuxSFX(1012, entityPosX, entityPosY, entityPosZ, 0);
			theEntity.worldObj.playAuxSFX(2001, entityPosX, entityPosY, entityPosZ, Block.getIdFromBlock(doorBlock));
		}
	}
}
