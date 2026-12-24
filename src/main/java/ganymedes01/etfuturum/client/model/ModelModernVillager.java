package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.entities.villager.VillagerData;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelVillager;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * Villagers of newer versions, which can wear hats and have a longer robe.
 */
public class ModelModernVillager extends ModelVillager {

	private static final int TEXTURE_SIZE = 64;
	private static final float HAT_SIZE = 0.51F;

	public ModelModernVillager() {
		super(0, 0, TEXTURE_SIZE, TEXTURE_SIZE);
		villagerHead.addChild(createHat(this, HAT_SIZE));

		villagerBody = part(this, 16, 20);
		villagerBody.addBox(-4, 0, -3, 8, 12, 6, 0);
		villagerBody.setTextureOffset(0, 38).addBox(-4, 0, -3, 8, 20, 6, 0.5F);

		villagerArms = part(this, 44, 22);
		villagerArms.addBox(-8, -2, -2, 4, 8, 4, 0);
		villagerArms.mirror = true;
		villagerArms.addBox(4, -2, -2, 4, 8, 4, 0);
		villagerArms.mirror = false;
		villagerArms.setTextureOffset(40, 38).addBox(-4, 2, -2, 8, 4, 4, 0);
	}

	@Override
	public void setRotationAngles(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale, Entity entity) {
		super.setRotationAngles(limbSwing, limbSwingAmount, age, headYaw, headPitch, scale, entity);
		shakeHead(villagerHead, entity, age);
	}

	/**
	 * It has nothing to trade.
	 */
	static void shakeHead(ModelRenderer head, Entity villager, float age) {
		VillagerData data = VillagerData.get(villager);
		boolean isUnhappy = data != null && data.isUnhappy();
		head.rotateAngleZ = isUnhappy ? 0.3F * MathHelper.sin(0.45F * age) : 0;
		if (isUnhappy) {
			head.rotateAngleX = 0.4F;
		}
	}

	static ModelRenderer part(ModelBase model, int u, int v) {
		return new ModelRenderer(model, u, v).setTextureSize(TEXTURE_SIZE, TEXTURE_SIZE);
	}

	static ModelRenderer createHat(ModelBase model, float size) {
		ModelRenderer hat = part(model, 32, 0);
		hat.addBox(-4, -10, -4, 8, 10, 8, size);
		ModelRenderer rim = part(model, 30, 47);
		rim.addBox(-8, -8, -6, 16, 16, 1, 0);
		rim.rotateAngleX = (float) -Math.PI / 2;
		hat.addChild(rim);
		return hat;
	}
}
