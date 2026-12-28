package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.blocks.BlockInfestedDeepslate;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSilverfish;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.monster.EntitySilverfish;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.Facing;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import org.apache.commons.lang3.tuple.ImmutablePair;

/**
 * What silverfish do in newer versions. They had no tasks before.
 */
public final class SilverfishTasks {

	private static final int TARGET_CHANCE = 3;
	private static final int FRIENDS_RANGE = 10;
	private static final int FRIENDS_HEIGHT = 5;

	private SilverfishTasks() {
	}

	public static void addTo(EntitySilverfish silverfish) {
		silverfish.tasks.addTask(1, new EntityAISwimming(silverfish));
		silverfish.tasks.addTask(1, new EntityAIClimbPowderSnow(silverfish));
		silverfish.tasks.addTask(4, new EntityAIAttackOnCollide(silverfish, 1, false));
		silverfish.tasks.addTask(5, new HideInStone(silverfish));
		silverfish.targetTasks.addTask(1, new EntityAIHurtByTarget(silverfish, true));
		silverfish.targetTasks.addTask(2, new EntityAINearestAttackableTarget(silverfish, EntityPlayer.class, TARGET_CHANCE, true));
	}

	private static boolean isDeepslate(Block block) {
		return ModBlocks.INFESTED_DEEPSLATE.isEnabled() && BlockInfestedDeepslate.func_150196_a(block);
	}

	public static boolean canHideIn(Block block) {
		return BlockSilverfish.func_150196_a(block) || isDeepslate(block);
	}

	private static boolean canChangeBlocks(World world) {
		return world.getGameRules().getGameRuleBooleanValue("mobGriefing");
	}

	/**
	 * Lets others out of the blocks around it, on average two.
	 */
	public static void wakeFriends(EntitySilverfish silverfish) {
		World world = silverfish.worldObj;
		int x = MathHelper.floor_double(silverfish.posX);
		int y = MathHelper.floor_double(silverfish.boundingBox.minY);
		int z = MathHelper.floor_double(silverfish.posZ);
		for (int dy = 0; Math.abs(dy) <= FRIENDS_HEIGHT; dy = getNext(dy)) {
			for (int dx = 0; Math.abs(dx) <= FRIENDS_RANGE; dx = getNext(dx)) {
				for (int dz = 0; Math.abs(dz) <= FRIENDS_RANGE; dz = getNext(dz)) {
					if (world.getBlock(x + dx, y + dy, z + dz) instanceof BlockSilverfish block) {
						wake(world, block, x + dx, y + dy, z + dz);
						if (silverfish.getRNG().nextBoolean()) {
							return;
						}
					}
				}
			}
		}
	}

	/**
	 * @return 1, -1, 2, -2 and so on
	 */
	private static int getNext(int offset) {
		return (offset <= 0 ? 1 : 0) - offset;
	}

	private static void wake(World world, BlockSilverfish block, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		if (canChangeBlocks(world)) {
			world.func_147480_a/*destroyBlock*/(x, y, z, false);
			block.onBlockDestroyedByPlayer(world, x, y, z, meta);
		} else if (block == Blocks.monster_egg) {
			ImmutablePair<?, ?> host = BlockSilverfish.func_150197_b(meta);
			world.setBlock(x, y, z, (Block) host.getLeft(), (Integer) host.getRight(), 3);
		} else if (block instanceof BlockInfestedDeepslate) {
			world.setBlock(x, y, z, ModBlocks.DEEPSLATE.get(), meta, 3);
		}
	}

	/**
	 * Walks around, and sometimes goes into a block next to it.
	 */
	private static class HideInStone extends EntityAIWander {

		private static final int CHANCE = 3;

		private final EntitySilverfish silverfish;
		private boolean isHiding;
		private int x;
		private int y;
		private int z;

		private HideInStone(EntitySilverfish silverfish) {
			super(silverfish, 1);
			this.silverfish = silverfish;
		}

		@Override
		public boolean shouldExecute() {
			isHiding = false;
			if (silverfish.getAttackTarget() != null || !silverfish.getNavigator().noPath()) {
				return false;
			}
			if (canChangeBlocks(silverfish.worldObj) && silverfish.getRNG().nextInt(CHANCE) == 0) {
				int side = silverfish.getRNG().nextInt(6);
				x = MathHelper.floor_double(silverfish.posX) + Facing.offsetsXForSide[side];
				y = MathHelper.floor_double(silverfish.boundingBox.minY + 0.5D) + Facing.offsetsYForSide[side];
				z = MathHelper.floor_double(silverfish.posZ) + Facing.offsetsZForSide[side];
				isHiding = canHideIn(silverfish.worldObj.getBlock(x, y, z));
				if (isHiding) {
					return true;
				}
			}
			return super.shouldExecute();
		}

		@Override
		public boolean continueExecuting() {
			return !isHiding && super.continueExecuting();
		}

		@Override
		public void startExecuting() {
			if (!isHiding) {
				super.startExecuting();
				return;
			}
			World world = silverfish.worldObj;
			Block host = world.getBlock(x, y, z);
			if (isDeepslate(host)) {
				world.setBlock(x, y, z, ModBlocks.INFESTED_DEEPSLATE.get(), world.getBlockMetadata(x, y, z), 3);
			} else {
				world.setBlock(x, y, z, Blocks.monster_egg, BlockSilverfish.func_150195_a(host, world.getBlockMetadata(x, y, z)), 3);
			}
			silverfish.spawnExplosionParticle();
			silverfish.setDead();
		}
	}
}
