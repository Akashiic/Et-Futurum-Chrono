package ganymedes01.etfuturum.potion;

import ganymedes01.etfuturum.blocks.BlockCampfire;
import ganymedes01.etfuturum.blocks.BlockCandleBase;
import ganymedes01.etfuturum.entities.EntityAxolotl;
import ganymedes01.etfuturum.entities.EntityStrider;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFire;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntitySnowman;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Facing;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

/**
 * Thrown bottles of water put out fires and hurt whoever can't stand water.
 */
public final class SplashWater {

	private static final double RANGE = 4;
	private static final int EXTINGUISH_EFFECT = 1004;
	private static final int BOTTOM = 0;
	private static final int TOP = 1;

	private SplashWater() {
	}

	public static boolean isWater(ItemStack stack) {
		return stack != null && isWater(stack.getItemDamage()) && !stack.hasTagCompound();
	}

	public static boolean isWater(int metadata) {
		return ModernPotion.get(metadata) == ModernPotion.WATER;
	}

	/**
	 * Only for the server.
	 */
	public static void splash(EntityPotion bottle, MovingObjectPosition hit) {
		World world = bottle.worldObj;
		for (EntityLivingBase entity : world.getEntitiesWithinAABB(EntityLivingBase.class, bottle.boundingBox.expand(RANGE, RANGE / 2, RANGE))) {
			if (entity instanceof EntityAxolotl axolotl) {
				axolotl.rehydrate();
			}
			if (bottle.getDistanceSqToEntity(entity) >= RANGE * RANGE) {
				continue;
			}
			if (entity instanceof EntityEnderman) {
				//It would dodge the bottle
				entity.attackEntityFrom(DamageSource.drown, 1);
			} else if (entity instanceof EntityBlaze || entity instanceof EntitySnowman || entity instanceof EntityStrider) {
				entity.attackEntityFrom(DamageSource.causeIndirectMagicDamage(bottle, bottle.getThrower()), 1);
			}
			if (entity.isBurning() && entity.isEntityAlive()) {
				entity.extinguish();
			}
		}
		if (hit.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
			int x = hit.blockX + Facing.offsetsXForSide[hit.sideHit];
			int y = hit.blockY + Facing.offsetsYForSide[hit.sideHit];
			int z = hit.blockZ + Facing.offsetsZForSide[hit.sideHit];
			douse(world, x, y, z, bottle);
			douse(world, hit.blockX, hit.blockY, hit.blockZ, bottle);
			for (int side = 0; side < 6; side++) {
				if (side != BOTTOM && side != TOP) {
					douse(world, x + Facing.offsetsXForSide[side], y, z + Facing.offsetsZForSide[side], bottle);
				}
			}
		}
	}

	private static void douse(World world, int x, int y, int z, EntityPotion bottle) {
		Block block = world.getBlock(x, y, z);
		if (block == Blocks.fire || block instanceof BlockFire) {
			world.playAuxSFX(EXTINGUISH_EFFECT, x, y, z, 0);
			world.setBlockToAir(x, y, z);
		} else if (block instanceof BlockCandleBase candle) {
			candle.blowOut(world, x, y, z);
		} else if (block instanceof BlockCampfire campfire) {
			campfire.douse(world, x, y, z, bottle.getThrower());
		}
	}
}
