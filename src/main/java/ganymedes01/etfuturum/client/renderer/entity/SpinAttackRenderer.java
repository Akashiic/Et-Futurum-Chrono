package ganymedes01.etfuturum.client.renderer.entity;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.storage.EtFuturumPlayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderPlayerEvent;
import org.lwjgl.opengl.GL11;

/**
 * Players that fly with the help of Riptide.
 */
public final class SpinAttackRenderer extends ModelBase {

	public static final SpinAttackRenderer INSTANCE = new SpinAttackRenderer();

	private static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/trident_riptide.png");
	private static final int SPEED = -75;
	private static final int LAYERS = 2;

	private final ModelRenderer[] boxes = new ModelRenderer[LAYERS];

	private SpinAttackRenderer() {
		textureWidth = 64;
		textureHeight = 64;
		for (int i = 0; i < LAYERS; i++) {
			boxes[i] = new ModelRenderer(this, 0, 0);
			boxes[i].addBox(-8, -19.2F + 9.6F * (i + 1), -8, 16, 32, 16);
		}
	}

	/**
	 * Lays the player down, with the head to where it looks.
	 */
	public static void rotate(EntityPlayer player, float partialTicks) {
		if (EtFuturumPlayer.get(player).isSpinAttacking()) {
			GL11.glRotatef(-90 - player.rotationPitch, 1, 0, 0);
			GL11.glRotatef((player.ticksExisted + partialTicks) * SPEED, 0, 1, 0);
		}
	}

	@SubscribeEvent
	public void onRender(RenderPlayerEvent.Specials.Post event) {
		if (!EtFuturumPlayer.get(event.entityPlayer).isSpinAttacking()) {
			return;
		}
		Minecraft.getMinecraft().getTextureManager().bindTexture(TEXTURE);
		boolean culling = GL11.glIsEnabled(GL11.GL_CULL_FACE);
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glColor4f(1, 1, 1, 1);
		float age = event.entityPlayer.ticksExisted + event.partialRenderTick;
		for (int i = 0; i < LAYERS; i++) {
			float scale = 0.75F * (i + 1);
			GL11.glPushMatrix();
			GL11.glRotatef(-age * (45 + (i + 1) * 5) % 360, 0, 1, 0);
			GL11.glScalef(scale, scale, scale);
			boxes[i].render(0.0625F);
			GL11.glPopMatrix();
		}
		if (culling) {
			GL11.glEnable(GL11.GL_CULL_FACE);
		}
	}
}
