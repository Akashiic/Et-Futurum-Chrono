package ganymedes01.etfuturum.client.skins;

import ganymedes01.etfuturum.client.hand.HandMirror;
import ganymedes01.etfuturum.client.model.ModelPlayer;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class NewRenderPlayer extends RenderPlayer {

	private boolean cachedAlex;

	private static final ModelPlayer STEVE = new ModelPlayer(0.0F, false), ALEX = new ModelPlayer(0.0F, true);

	public NewRenderPlayer() {
		renderManager = RenderManager.instance;
		mainModel = modelBipedMain = STEVE;
	}

	private void setModel(EntityPlayer player) {
		if (cachedAlex != PlayerModelManager.isPlayerModelAlex(player)) {
			cachedAlex = PlayerModelManager.isPlayerModelAlex(player);
			mainModel = modelBipedMain = cachedAlex ? ALEX : STEVE;
		}
	}

	@Override
	protected int shouldRenderPass(AbstractClientPlayer player, int pass, float partialTickTime) {
		setModel(player);
		return super.shouldRenderPass(player, pass, partialTickTime);
	}

	@Override
	public void doRender(AbstractClientPlayer player, double x, double y, double z, float someFloat, float partialTickTime) {
		setModel(player);
		super.doRender(player, x, y, z, someFloat, partialTickTime);
	}

	@Override
	protected void renderEquippedItems(AbstractClientPlayer player, float partialTickTime) {
		setModel(player);
		super.renderEquippedItems(player, partialTickTime);
	}

	@Override
	protected ResourceLocation getEntityTexture(AbstractClientPlayer player) {
		if (!ConfigFunctions.enablePlayerSkinOverlay || player.getLocationSkin() == null)
			return super.getEntityTexture(player);
		if (!player.func_152123_o/*hasSkin*/())
			return ConfigFunctions.enableModernDefaultSkins ? DefaultSkins.getFull(player.getUniqueID()) : DefaultSkins.getFull(false, "steve");
		return new ResourceLocation(Reference.MOD_ID, player.getLocationSkin().getResourcePath());
	}

	/**
	 * Test if the entity name must be rendered
	 * <p>
	 * MCP name: {@code canRenderName}
	 */
	@Override
	protected boolean func_110813_b(EntityLivingBase entity) {
		boolean isGUiEnabled = Minecraft.isGuiEnabled();
		boolean isPlayer = entity != renderManager.livingPlayer;
		boolean isInvisible = !entity.isInvisibleToPlayer(Minecraft.getMinecraft().thePlayer);
		boolean isBeingRidden = entity.riddenByEntity == null;

		return isGUiEnabled && isPlayer && isInvisible && isBeingRidden;
	}

	@Override
	public void renderFirstPersonArm(EntityPlayer player) {
		setModel(player);
		ClientSkinOptions.hideLayers(modelBipedMain, player);
		Minecraft.getMinecraft().getTextureManager().bindTexture(getEntityTexture(player));

		if (HandMirror.isMirrored() && modelBipedMain instanceof ModelPlayer) {
			//The left arm has its own part of the skin
			HandMirror.drawUnmirrored(() -> renderLeftArm(player));
			return;
		}
		super.renderFirstPersonArm(player);

		// This call is not needed at all due to bipedRightArmwear being a Child of bipedRightArm, therefore moving and rendering with it automatically already.
		//((ModelPlayer) modelBipedMain).bipedRightArmwear.render(0.0625F);
	}

	private void renderLeftArm(EntityPlayer player) {
		GL11.glColor4f(1, 1, 1, 1);
		modelBipedMain.onGround = 0;
		modelBipedMain.setRotationAngles(0, 0, 0, 0, 0, 0.0625F, player);
		modelBipedMain.bipedLeftArm.render(0.0625F);
	}
}
