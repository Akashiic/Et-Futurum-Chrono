package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.core.utils.helpers.BlockPos;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.world.World;

public abstract class EntityAIMoveToBlock extends EntityAIBase {

	/** Tasks that don't run are asked in every third tick. */
	private static final int TICKS_PER_CHECK = 3;

	private final EntityCreature theEntity;
	private final double movementSpeed;
	/** In ticks, although it is only counted when this is asked. */
	protected int runDelay;
	private int timeoutCounter;
	private int maxStayTicks;
	protected BlockPos destinationBlock;
	private boolean isAboveDestination;
	private final int searchLength;
	private final int searchHeight;

	public EntityAIMoveToBlock(EntityCreature creature, double speedIn, int length) {
		this(creature, speedIn, length, 1);
	}

	public EntityAIMoveToBlock(EntityCreature creature, double speedIn, int length, int height) {
		destinationBlock = BlockPos.ORIGIN;
		theEntity = creature;
		movementSpeed = speedIn;
		searchLength = length;
		searchHeight = height;
		setMutexBits(5);
	}

	@Override
	public boolean shouldExecute() {
		if (runDelay > 0) {
			runDelay -= TICKS_PER_CHECK;
			return false;
		}
		runDelay = getSearchDelay();
		return searchForDestination();
	}

	protected int getSearchDelay() {
		return 200 + theEntity.getRNG().nextInt(200);
	}

	/**
	 * @return The first height that is searched, one block above it. It goes up and down by turns from there.
	 */
	protected int getSearchStart() {
		return 0;
	}

	@Override
	public boolean continueExecuting() {
		return timeoutCounter >= -maxStayTicks && timeoutCounter <= 1200 && shouldMoveTo(theEntity.worldObj, destinationBlock);
	}

	@Override
	public void startExecuting() {
		theEntity.getNavigator().tryMoveToXYZ(destinationBlock.getX() + 0.5D, getTargetY(), destinationBlock.getZ() + 0.5D, movementSpeed);
		timeoutCounter = 0;
		maxStayTicks = theEntity.getRNG().nextInt(theEntity.getRNG().nextInt(1200) + 1200) + 1200;
	}

	@Override
	public void resetTask() {
	}

	@Override
	public void updateTask() {
		if (!isAtDestination()) {
			isAboveDestination = false;
			timeoutCounter++;

			if (timeoutCounter % 40 == 0)
				theEntity.getNavigator().tryMoveToXYZ(destinationBlock.getX() + 0.5D, getTargetY(), destinationBlock.getZ() + 0.5D, movementSpeed);
		} else {
			isAboveDestination = true;
			timeoutCounter--;
		}
	}

	protected boolean isAtDestination() {
		return theEntity.getDistanceSq(destinationBlock.getX() + 0.5D, destinationBlock.getY() + 1.5D, destinationBlock.getZ() + 0.5D) < 1;
	}

	protected boolean getIsAboveDestination() {
		return isAboveDestination;
	}

	private boolean searchForDestination() {
		int i = searchLength;
		BlockPos blockpos = new BlockPos(theEntity);

		for (int j = getSearchStart(); j <= searchHeight; j = j > 0 ? -j : 1 - j)
			for (int k = 0; k < i; ++k)
				for (int l = 0; l <= k; l = l > 0 ? -l : 1 - l)
					for (int i1 = l < k && l > -k ? k : 0; i1 <= k; i1 = i1 > 0 ? -i1 : 1 - i1) {
						BlockPos blockpos1 = blockpos.add(l, j - 1, i1);

						if (theEntity.isWithinHomeDistance(blockpos1.getX(), blockpos1.getY(), blockpos1.getZ()) && shouldMoveTo(theEntity.worldObj, blockpos1)) {
							destinationBlock = blockpos1;
							return true;
						}
					}

		return false;
	}

	/**
	 * @return The height to walk to, on top of the block if it is not overridden
	 */
	protected int getTargetY() {
		return destinationBlock.getY() + 1;
	}

	protected abstract boolean shouldMoveTo(World worldIn, BlockPos pos);
}