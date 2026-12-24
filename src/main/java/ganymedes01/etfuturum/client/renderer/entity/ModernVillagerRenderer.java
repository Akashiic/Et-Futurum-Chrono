package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelBabyVillager;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderVillager;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.util.ResourceLocation;

/**
 * Renders the villagers of Minecraft, whose babies have a model of their own and no profession yet.
 */
public class ModernVillagerRenderer extends RenderVillager {

	private static final float BABY_SHADOW_SIZE = 0.25F;

	private final ModelBase babyModel = new ModelBabyVillager();
	private final VillagerClothes babyClothes = new VillagerClothes("villager_baby");

	@Override
	public void doRender(EntityVillager villager, double x, double y, double z, float yaw, float partialTicks) {
		mainModel = villager.isChild() ? babyModel : villagerModel;
		super.doRender(villager, x, y, z, yaw, partialTicks);
	}

	@Override
	protected void preRenderCallback(EntityVillager villager, float partialTicks) {
		if (villager.isChild()) {
			shadowSize = BABY_SHADOW_SIZE;
		} else {
			super.preRenderCallback(villager, partialTicks);
		}
	}

	@Override
	protected ResourceLocation getEntityTexture(EntityVillager villager) {
		return villager.isChild() ? babyClothes.getTexture(villager) : super.getEntityTexture(villager);
	}
}
