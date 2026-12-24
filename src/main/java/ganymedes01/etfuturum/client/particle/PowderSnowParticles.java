package ganymedes01.etfuturum.client.particle;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.ModBlocks;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;

import java.util.Random;

/**
 * Lets snowflakes fly up where someone walks through powder snow.
 */
public class PowderSnowParticles {

	private static final double SPREAD = 1 / 12D;

	@SubscribeEvent
	public void onLivingUpdate(LivingUpdateEvent event) {
		EntityLivingBase entity = event.entityLiving;
		if (!entity.worldObj.isRemote || entity.posX == entity.prevPosX && entity.posZ == entity.prevPosZ) {
			return;
		}
		Random random = CustomParticles.rand;
		int y = MathHelper.floor_double(entity.boundingBox.minY + 0.001D);
		if (random.nextBoolean() && entity.worldObj.getBlock(MathHelper.floor_double(entity.posX), y, MathHelper.floor_double(entity.posZ)) == ModBlocks.POWDER_SNOW.get()) {
			CustomParticles.spawnSnowflake(entity.worldObj, entity.posX, y + 1, entity.posZ, (random.nextFloat() * 2 - 1) * SPREAD, 0.05D, (random.nextFloat() * 2 - 1) * SPREAD);
		}
	}
}
