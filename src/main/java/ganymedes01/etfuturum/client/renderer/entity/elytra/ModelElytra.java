package ganymedes01.etfuturum.client.renderer.entity.elytra;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

public class ModelElytra extends ModelBase {
	private final ModelRenderer rightWing;
	private final ModelRenderer leftWing = new ModelRenderer(this, 22, 0);

	public ModelElytra() {
		this.leftWing.addBox(-10.0F, 0.0F, 0.0F, 10, 20, 2, 1.0F);
		this.rightWing = new ModelRenderer(this, 22, 0);
		this.rightWing.mirror = true;
		this.rightWing.addBox(0.0F, 0.0F, 0.0F, 10, 20, 2, 1.0F);
	}

	/**
	 * @param animation null if the wings of this one don't move
	 */
	void setAngles(ElytraAnimation animation, boolean isSneaking, float partialTicks) {
		leftWing.rotationPointX = 5;
		leftWing.rotationPointY = isSneaking ? 3 : 0;
		leftWing.rotateAngleX = animation == null ? ElytraAnimation.PITCH : animation.getPitch(partialTicks);
		leftWing.rotateAngleY = animation == null ? 0 : animation.getYaw(partialTicks);
		leftWing.rotateAngleZ = animation == null ? ElytraAnimation.ROLL : animation.getRoll(partialTicks);
		rightWing.rotationPointX = -leftWing.rotationPointX;
		rightWing.rotationPointY = leftWing.rotationPointY;
		rightWing.rotateAngleX = leftWing.rotateAngleX;
		rightWing.rotateAngleY = -leftWing.rotateAngleY;
		rightWing.rotateAngleZ = -leftWing.rotateAngleZ;
	}

	void render(float scale) {
		GL11.glDisable(GL12.GL_RESCALE_NORMAL);
		GL11.glDisable(GL11.GL_CULL_FACE);
		leftWing.render(scale);
		rightWing.render(scale);
	}
}
