package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.entities.EntityCushion;
import ganymedes01.etfuturum.recipes.ModRecipes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class CushionRenderer extends Render {

	private static final ResourceLocation[] TEXTURES = new ResourceLocation[ModRecipes.dye_names.length];
	private static final int NAME_DISTANCE = 64;

	static {
		for (int i = 0; i < TEXTURES.length; i++) {
			TEXTURES[i] = new ResourceLocation("textures/entity/cushion/" + ModRecipes.dye_names[i] + ".png");
		}
	}

	private final ModelRenderer cushion;

	public CushionRenderer() {
		ModelBase model = new ModelBase() {
		};
		model.textureWidth = 64;
		model.textureHeight = 64;
		cushion = new ModelRenderer(model, 0, 0);
		cushion.addBox(-31, -4, -1, 16, 4, 16, -0.005F);
		cushion.setRotationPoint(23, 4, -7);
	}

	@Override
	public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
		GL11.glPushMatrix();
		GL11.glTranslated(x, y, z);
		GL11.glRotatef(180 - entity.rotationYaw, 0, 1, 0);
		GL11.glRotatef(180, 1, 0, 0);
		GL11.glTranslatef(0, -0.25F, 0);
		bindEntityTexture(entity);
		cushion.render(0.0625F);
		GL11.glPopMatrix();
		MovingObjectPosition target = Minecraft.getMinecraft().objectMouseOver;
		if (((EntityCushion) entity).hasCustomName() && target != null && target.entityHit == entity && Minecraft.isGuiEnabled()) {
			func_147906_a(entity, ((EntityCushion) entity).getCustomName(), x, y, z, NAME_DISTANCE);
		}
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity) {
		return TEXTURES[((EntityCushion) entity).getColor()];
	}
}
