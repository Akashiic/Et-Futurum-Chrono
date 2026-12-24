package ganymedes01.etfuturum.client.renderer.entity;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.client.model.ModelParrot;
import ganymedes01.etfuturum.entities.EntityParrot;
import ganymedes01.etfuturum.storage.EtFuturumPlayer;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.RenderPlayerEvent;
import org.lwjgl.opengl.GL11;

/**
 * Renders the parrots that sit on the shoulders of players.
 */
public class ShoulderParrotRenderer {

	private static final float SCALE = 0.0625F;

	private final ModelParrot model = new ModelParrot();

	@SubscribeEvent
	public void onRenderPlayer(RenderPlayerEvent.Specials.Post event) {
		EtFuturumPlayer data = EtFuturumPlayer.get(event.entityPlayer);
		for (int side = 0; side < EtFuturumPlayer.SHOULDERS; side++) {
			int variant = data.getShoulderVariant(side);
			if (variant != EtFuturumPlayer.NO_PARROT) {
				render(event.entityPlayer, event.partialRenderTick, EntityParrot.Variant.byId(variant), side == EtFuturumPlayer.LEFT_SHOULDER);
			}
		}
	}

	private void render(EntityPlayer player, float partialTicks, EntityParrot.Variant variant, boolean left) {
		float bodyYaw = interpolateAngle(player.prevRenderYawOffset, player.renderYawOffset, partialTicks);
		float headYaw = MathHelper.wrapAngleTo180_float(interpolateAngle(player.prevRotationYawHead, player.rotationYawHead, partialTicks) - bodyYaw);
		float headPitch = player.prevRotationPitch + (player.rotationPitch - player.prevRotationPitch) * partialTicks;
		float limbSwingAmount = Math.min(player.prevLimbSwingAmount + (player.limbSwingAmount - player.prevLimbSwingAmount) * partialTicks, 1);
		float limbSwing = player.limbSwing - player.limbSwingAmount * (1 - partialTicks);
		GL11.glPushMatrix();
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glTranslatef(left ? 0.4F : -0.4F, player.isSneaking() ? -1.3F : -1.5F, 0);
		Minecraft.getMinecraft().getTextureManager().bindTexture(ParrotRenderer.getTexture(variant));
		model.renderOnShoulder(limbSwing, limbSwingAmount, headYaw, headPitch, SCALE);
		GL11.glPopMatrix();
	}

	private static float interpolateAngle(float previous, float current, float partialTicks) {
		return previous + MathHelper.wrapAngleTo180_float(current - previous) * partialTicks;
	}
}
