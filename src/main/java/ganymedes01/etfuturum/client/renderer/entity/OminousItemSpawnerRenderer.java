package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.renderer.ItemDisplayRenderer;
import ganymedes01.etfuturum.entities.EntityOminousItemSpawner;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class OminousItemSpawnerRenderer extends Render {

	private static final float GROW_TICKS = 50;
	private static final float SPIN = 40;

	@Override
	public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
		ItemStack item = ((EntityOminousItemSpawner) entity).getItem();
		if (item == null || item.getItem() == null) {
			return;
		}
		float age = entity.ticksExisted + partialTicks;
		float scale = Math.min(age / GROW_TICKS, 1);
		GL11.glPushMatrix();
		GL11.glTranslated(x, y, z);
		GL11.glScalef(scale, scale, scale);
		GL11.glRotatef(age * SPIN % 360, 0, 1, 0);
		GL11.glTranslatef(0, 0.125F, 0);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
		ItemDisplayRenderer.render(item, 0.5F, 0.25F);
		GL11.glPopMatrix();
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity) {
		return TextureMap.locationItemsTexture;
	}
}
