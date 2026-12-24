package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelModernZombieVillager;
import ganymedes01.etfuturum.client.model.ModelVillagerZombie;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.entities.EntityZombieVillager;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.util.ResourceLocation;

public class VillagerZombieRenderer extends RenderBiped {

	private static final ResourceLocation BUTCHER = new ResourceLocation("textures/entity/zombie_villager/zombie_butcher.png");
	private static final ResourceLocation FARMER = new ResourceLocation("textures/entity/zombie_villager/zombie_farmer.png");
	private static final ResourceLocation LIBRARIAN = new ResourceLocation("textures/entity/zombie_villager/zombie_librarian.png");
	private static final ResourceLocation PRIEST = new ResourceLocation("textures/entity/zombie_villager/zombie_priest.png");
	private static final ResourceLocation SMITH = new ResourceLocation("textures/entity/zombie_villager/zombie_smith.png");
	private static final ResourceLocation VILLAGER = new ResourceLocation("textures/entity/zombie_villager/zombie_villager.png");

	/** Zombies that only know that they were villagers. */
	private static final int NO_PROFESSION = 5;

	private final BabyZombieRenderer<EntityZombie> babyRenderer = BabyZombies.createVillager(EntityZombie::isConverting);
	private final VillagerClothes clothes = new VillagerClothes("zombie_villager_adult", false);

	public VillagerZombieRenderer() {
		super(ConfigEntities.enableModernVillagers ? new ModelModernZombieVillager() : new ModelVillagerZombie(0), 0.5F);
	}

	/**
	 * MCP name: {@code createArmorModels}
	 */
	@Override
	protected void func_82421_b() {
		if (ConfigEntities.enableModernVillagers) {
			field_82423_g = ModelModernZombieVillager.createArmor(1);
			field_82425_h = ModelModernZombieVillager.createArmor(0.5F);
		} else {
			super.func_82421_b();
		}
	}

	@Override
	public void setRenderManager(RenderManager manager) {
		super.setRenderManager(manager);
		babyRenderer.setRenderManager(manager);
	}

	@Override
	public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks) {
		if (ConfigEntities.enableModernBabies && entity.isChild()) {
			babyRenderer.doRender(entity, x, y, z, yaw, partialTicks);
		} else {
			super.doRender(entity, x, y, z, yaw, partialTicks);
		}
	}

	/**
	 * It shakes while it is being cured.
	 */
	@Override
	protected void rotateCorpse(EntityLivingBase entity, float age, float yaw, float partialTicks) {
		if (((EntityZombie) entity).isConverting()) {
			yaw += (float) (Math.cos(entity.ticksExisted * 3.25D) * Math.PI * 0.25D);
		}
		super.rotateCorpse(entity, age, yaw, partialTicks);
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity) {
		int type = entity instanceof EntityZombieVillager villager ? villager.getType() : NO_PROFESSION;
		if (ConfigEntities.enableModernVillagers) {
			return clothes.getTexture(entity, type);
		}
		switch (type) {
			case 0:
				return FARMER;
			case 1:
				return LIBRARIAN;
			case 2:
				return PRIEST;
			case 3:
				return SMITH;
			case 4:
				return BUTCHER;
			case 5:
			default:
				return VILLAGER;
		}
	}
}
