package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.enchantment.SoulSpeed;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;

/**
 * Soul sand and honey slow down whoever moves on them.
 */
public final class SlowBlocks {

	private static final double SPEED = 0.4D;
	private static final double GROUND_DEPTH = 0.500001D;

	private SlowBlocks() {
	}

	public static void slowDown(Entity entity) {
		if (entity.motionX == 0 && entity.motionZ == 0 || entity instanceof EntityPlayer player && player.capabilities.isFlying) {
			return;
		}
		int x = MathHelper.floor_double(entity.posX);
		int z = MathHelper.floor_double(entity.posZ);
		Block here = entity.worldObj.getBlock(x, MathHelper.floor_double(entity.boundingBox.minY), z);
		if (!isSlow(here)) {
			if (here.getMaterial() == Material.water || !isSlow(entity.worldObj.getBlock(x, MathHelper.floor_double(entity.boundingBox.minY - GROUND_DEPTH), z))) {
				return;
			}
		}
		if (entity instanceof EntityLivingBase living && SoulSpeed.ignoresSoulSand(living)) {
			return;
		}
		entity.motionX *= SPEED;
		entity.motionZ *= SPEED;
	}

	private static boolean isSlow(Block block) {
		return block == Blocks.soul_sand || block == ModBlocks.HONEY_BLOCK.get();
	}
}
