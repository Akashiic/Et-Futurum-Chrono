package ganymedes01.etfuturum.client.renderer.entity;

import cpw.mods.fml.common.registry.VillagerRegistry;
import ganymedes01.etfuturum.client.model.ModelBabyVillager;
import ganymedes01.etfuturum.client.model.ModelModernVillager;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderVillager;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.util.ResourceLocation;

/**
 * Renders the villagers of Minecraft. Babies have a model of their own and no profession yet. Adults whose profession has a texture from another mod look
 * like in this version, because that texture is made for the old model.
 */
public class ModernVillagerRenderer extends RenderVillager {

	private static final int VANILLA_PROFESSIONS = 5;
	private static final float BABY_SHADOW_SIZE = 0.25F;

	private final ModelBase modernModel = new ModelModernVillager();
	private final ModelBase babyModel = new ModelBabyVillager();
	private final VillagerClothes clothes = new VillagerClothes("villager_adult", true);
	private final VillagerClothes babyClothes = new VillagerClothes("villager_baby", true);

	private static boolean isModernBaby(EntityVillager villager) {
		return ConfigEntities.enableModernBabies && villager.isChild();
	}

	private static boolean isModernAdult(EntityVillager villager) {
		if (!ConfigEntities.enableModernVillagers || villager.isChild()) {
			return false;
		}
		int profession = villager.getProfession();
		return profession >= 0 && profession < VANILLA_PROFESSIONS || VillagerRegistry.getVillagerSkin(profession, null) == null;
	}

	@Override
	public void doRender(EntityVillager villager, double x, double y, double z, float yaw, float partialTicks) {
		mainModel = isModernBaby(villager) ? babyModel : isModernAdult(villager) ? modernModel : villagerModel;
		super.doRender(villager, x, y, z, yaw, partialTicks);
	}

	@Override
	protected void preRenderCallback(EntityVillager villager, float partialTicks) {
		if (isModernBaby(villager)) {
			shadowSize = BABY_SHADOW_SIZE;
		} else {
			super.preRenderCallback(villager, partialTicks);
		}
	}

	@Override
	protected ResourceLocation getEntityTexture(EntityVillager villager) {
		if (isModernBaby(villager)) {
			return babyClothes.getTexture(villager);
		}
		return isModernAdult(villager) ? clothes.getTexture(villager, villager.getProfession()) : super.getEntityTexture(villager);
	}
}
