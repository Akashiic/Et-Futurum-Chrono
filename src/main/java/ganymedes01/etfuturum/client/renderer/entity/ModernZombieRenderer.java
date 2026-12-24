package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderZombie;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntityZombie;

/**
 * Renders the zombies of Minecraft, whose babies have models of their own, and the villagers among them.
 */
public class ModernZombieRenderer extends RenderZombie {

	private final BabyZombieRenderer<EntityZombie> babyRenderer = BabyZombies.create("zombie_baby", EntityZombie::isConverting);
	private final VillagerZombieRenderer villagerRenderer = new VillagerZombieRenderer();

	@Override
	public void setRenderManager(RenderManager manager) {
		super.setRenderManager(manager);
		babyRenderer.setRenderManager(manager);
		villagerRenderer.setRenderManager(manager);
	}

	@Override
	public void doRender(EntityZombie zombie, double x, double y, double z, float yaw, float partialTicks) {
		boolean isModern = zombie.isChild() ? ConfigEntities.enableModernBabies : ConfigEntities.enableModernVillagers && zombie.isVillager();
		if (isModern && !(zombie instanceof EntityPigZombie)) {
			(zombie.isVillager() ? villagerRenderer : babyRenderer).doRender(zombie, x, y, z, yaw, partialTicks);
		} else {
			super.doRender(zombie, x, y, z, yaw, partialTicks);
		}
	}
}
