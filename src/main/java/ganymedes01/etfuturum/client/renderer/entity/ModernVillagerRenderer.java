package ganymedes01.etfuturum.client.renderer.entity;

import cpw.mods.fml.common.registry.VillagerRegistry;
import ganymedes01.etfuturum.client.model.ModelBabyVillager;
import ganymedes01.etfuturum.client.model.ModelModernVillager;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockDirectional;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelVillager;
import net.minecraft.client.renderer.entity.RenderVillager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.util.Direction;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * Renders the villagers of Minecraft. Babies have a model of their own and no profession yet. Adults whose profession has a texture from another mod look
 * like in this version, because that texture is made for the old model.
 */
public class ModernVillagerRenderer extends RenderVillager {

	private static final int VANILLA_PROFESSIONS = 5;
	private static final float BABY_SHADOW_SIZE = 0.25F;
	private static final float ADULT_LENGTH = 1.9F;
	private static final float BABY_LENGTH = 1;
	/** From the middle of the head of the bed to the top of its own. */
	private static final float HEAD_DISTANCE = 0.4F;
	private static final float HEIGHT_IN_BED = 0.125F;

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

	/**
	 * Lays it on its back in the bed that it sleeps in.
	 */
	@Override
	protected void rotateCorpse(EntityLivingBase villager, float age, float yaw, float partialTicks) {
		if (!villager.isPlayerSleeping()) {
			super.rotateCorpse(villager, age, yaw, partialTicks);
			return;
		}
		int x = MathHelper.floor_double(villager.posX);
		int y = MathHelper.floor_double(villager.posY);
		int z = MathHelper.floor_double(villager.posZ);
		int direction = villager.worldObj.getBlock(x, y, z) instanceof BlockBed ? BlockDirectional.getDirection(villager.worldObj.getBlockMetadata(x, y, z)) : 0;
		float length = (((EntityVillager) villager).isChild() ? BABY_LENGTH : ADULT_LENGTH) - HEAD_DISTANCE;
		GL11.glTranslatef(-Direction.offsetX[direction] * length, HEIGHT_IN_BED, -Direction.offsetZ[direction] * length);
		GL11.glRotatef(90 - direction * 90, 0, 1, 0);
		GL11.glRotatef(90, 0, 0, 1);
		GL11.glRotatef(270, 0, 1, 0);
	}

	@Override
	protected void renderEquippedItems(EntityLivingBase villager, float partialTicks) {
		super.renderEquippedItems(villager, partialTicks);
		if (mainModel instanceof ModelVillager model) {
			MobEquipmentRenderer.renderInCrossedArms(villager, villager.getHeldItem(), model.villagerArms);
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
