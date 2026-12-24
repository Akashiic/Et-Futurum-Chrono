package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.entities.EntityBogged;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelSkeleton;
import net.minecraft.entity.Entity;

/**
 * A skeleton with mushrooms on its head.
 */
public class ModelBogged extends ModelSkeleton {

	private static final float RADIANS = (float) Math.PI / 180;

	private final ModelRenderer mushrooms = new ModelRenderer(this);

	public ModelBogged() {
		bipedHead.addChild(mushrooms);
		addMushroom(16, -3, 3, -8, 3, 0, 45, 0);
		addMushroom(16, -3, 3, -8, 3, 0, 135, 0);
		addMushroom(22, -3, -3, -8, -3, 0, 45, 0);
		addMushroom(22, -3, -3, -8, -3, 0, 135, 0);
		addMushroom(28, -4, -2, -1, 4, -90, 0, 45);
		addMushroom(28, -4, -2, -1, 4, -90, 0, 135);
	}

	private void addMushroom(int textureY, float top, float x, float y, float z, float angleX, float angleY, float angleZ) {
		ModelRenderer mushroom = new ModelRenderer(this, 50, textureY);
		mushroom.addBox(-3, top, 0, 6, 4, 0);
		mushroom.setRotationPoint(x, y, z);
		mushroom.rotateAngleX = angleX * RADIANS;
		mushroom.rotateAngleY = angleY * RADIANS;
		mushroom.rotateAngleZ = angleZ * RADIANS;
		mushrooms.addChild(mushroom);
	}

	@Override
	public void setRotationAngles(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale, Entity entity) {
		super.setRotationAngles(limbSwing, limbSwingAmount, age, headYaw, headPitch, scale, entity);
		mushrooms.showModel = !(entity instanceof EntityBogged bogged && bogged.isSheared());
	}
}
