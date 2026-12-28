package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.core.utils.helpers.BlockPos;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.entity.EntityCreature;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

/**
 * Looks for turtle eggs and jumps on them until they break. They have to be enabled.
 */
public class EntityAIBreakTurtleEgg extends EntityAIMoveToBlock {

	private static final int SEARCH_LENGTH = 24;
	private static final int SEARCH_HEIGHT = 3;
	private static final int BREAK_TICKS = 60;
	private static final int WAIT_AFTER_EGG_FOUND = 20;
	private static final double REACH = 1.14D;
	private static final double JUMP_SPEED = 0.3D;

	private final EntityCreature mob;
	private int ticks;

	public EntityAIBreakTurtleEgg(EntityCreature mob, double speed) {
		super(mob, speed, SEARCH_LENGTH, SEARCH_HEIGHT);
		this.mob = mob;
	}

	@Override
	public boolean shouldExecute() {
		if (!mob.worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing") || !super.shouldExecute()) {
			return false;
		}
		runDelay = WAIT_AFTER_EGG_FOUND;
		return true;
	}

	@Override
	public void startExecuting() {
		super.startExecuting();
		ticks = 0;
	}

	@Override
	public void updateTask() {
		super.updateTask();
		int x = destinationBlock.getX();
		int y = destinationBlock.getY();
		int z = destinationBlock.getZ();
		if (mob.getDistanceSq(x + 0.5D, mob.posY, z + 0.5D) > REACH * REACH || Math.abs(mob.boundingBox.minY - y) > 1.5D) {
			return;
		}
		if (ticks % 2 == 0) {
			mob.motionY = -JUMP_SPEED;
			if (ticks % 6 == 0) {
				mob.worldObj.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":entity.zombie.destroy_egg", 0.5F, 0.9F + mob.getRNG().nextFloat() * 0.2F);
			}
		} else {
			mob.motionY = JUMP_SPEED;
			((WorldServer) mob.worldObj).func_147487_a/*spawnParticles*/("iconcrack_" + Item.getIdFromItem(Items.egg), x + 0.5D, y + 0.7D, z + 0.5D, 3, 0.04D, 0.04D, 0.04D, 0.15D);
		}
		if (++ticks > BREAK_TICKS) {
			mob.worldObj.setBlockToAir(x, y, z);
			mob.worldObj.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":entity.turtle.egg_break", 0.7F, 0.9F + mob.getRNG().nextFloat() * 0.2F);
			((WorldServer) mob.worldObj).func_147487_a/*spawnParticles*/("explode", x + 0.5D, y, z + 0.5D, 20, 0, 0, 0, 0.02D);
			mob.fallDistance = 1;
		}
	}

	@Override
	protected boolean shouldMoveTo(World world, BlockPos pos) {
		int x = pos.getX();
		int y = pos.getY();
		int z = pos.getZ();
		return world.blockExists(x, y, z) && world.getBlock(x, y, z) == ModBlocks.TURTLE_EGG.get() && world.isAirBlock(x, y + 1, z) && world.isAirBlock(x, y + 2, z);
	}
}
