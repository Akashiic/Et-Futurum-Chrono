package ganymedes01.etfuturum.client;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.entities.ZombieDrowning;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraftforge.client.event.RenderLivingEvent;

/**
 * Lets the zombies of vanilla shake before they turn into drowned or frostbites, without a renderer of their own.
 */
public class DrowningZombieShaker {

	private float angle;

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void beforeRender(RenderLivingEvent.Pre event) {
		if (event.entity instanceof EntityZombie zombie && ZombieDrowning.isTurningIntoMonster(zombie)) {
			angle = (float) (Math.cos(zombie.ticksExisted * 3.25D) * Math.PI * 0.4D);
			turn(zombie, angle);
		}
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public void afterRender(RenderLivingEvent.Post event) {
		if (angle != 0 && event.entity instanceof EntityZombie) {
			turn(event.entity, -angle);
			angle = 0;
		}
	}

	private static void turn(EntityLivingBase entity, float angle) {
		entity.renderYawOffset += angle;
		entity.prevRenderYawOffset += angle;
		entity.rotationYawHead += angle;
		entity.prevRotationYawHead += angle;
	}
}
