package ganymedes01.etfuturum.client.renderer.entity;

import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderZombie;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntityZombie;

/**
 * Renders the zombies of Minecraft, whose babies have models of their own.
 */
public class ModernZombieRenderer extends RenderZombie {

	private final BabyZombieRenderer<EntityZombie> babyRenderer = BabyZombies.create("zombie_baby", EntityZombie::isConverting);
	private final BabyZombieRenderer<EntityZombie> babyVillagerRenderer = BabyZombies.createVillager(EntityZombie::isConverting);

	@Override
	public void setRenderManager(RenderManager manager) {
		super.setRenderManager(manager);
		babyRenderer.setRenderManager(manager);
		babyVillagerRenderer.setRenderManager(manager);
	}

	@Override
	public void doRender(EntityZombie zombie, double x, double y, double z, float yaw, float partialTicks) {
		if (zombie.isChild() && !(zombie instanceof EntityPigZombie)) {
			(zombie.isVillager() ? babyVillagerRenderer : babyRenderer).doRender(zombie, x, y, z, yaw, partialTicks);
		} else {
			super.doRender(zombie, x, y, z, yaw, partialTicks);
		}
	}
}
