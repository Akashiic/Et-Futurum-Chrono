package ganymedes01.etfuturum.client.renderer.item;

import ganymedes01.etfuturum.client.model.ModelShield;
import ganymedes01.etfuturum.client.hand.HandMirror;
import ganymedes01.etfuturum.client.renderer.ModelGlint;
import ganymedes01.etfuturum.client.renderer.tileentity.TileEntityBannerRenderer;
import ganymedes01.etfuturum.items.ItemShield;
import ganymedes01.etfuturum.tileentities.TileEntityBanner;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class ItemShieldRenderer extends ItemDisplayRenderer {

	private static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/shield/shield_base_nopattern.png");
	private static final ResourceLocation BANNER_BASE = new ResourceLocation("textures/entity/shield/shield_base.png");
	private static final ModelShield MODEL = new ModelShield();

	private static final Display RAISED_THIRD_PERSON = new Display(45, 155, 0, -3.49F, 11, -2, 1);
	private static final Display RAISED_FIRST_PERSON = new Display(0, 180, -5, -15, 3.25F, -11, 1.25F);
	private static final Display LEFT_THIRD_PERSON = new Display(0, 90, 0, 10, 6, 12, 1);
	private static final Display LEFT_FIRST_PERSON = new Display(0, 180, 5, 10, 0, -10, 1.25F);
	private static final Display RAISED_LEFT_THIRD_PERSON = new Display(45, 155, 0, 11.51F, 7, 2.5F, 1);
	private static final Display RAISED_LEFT_FIRST_PERSON = new Display(0, 180, -5, 5, 5, -11, 1.25F);
	private static final Display SHELF = new Display(0, 0, 0, 11, 11.2F, 8.7F, 1.4F);
	private static final float FLOOR = -11 / 16F;

	private final TileEntityBanner banner = new TileEntityBanner();

	public ItemShieldRenderer() {
		super(new Display(15, -25, -5, 2, 3, 0, 0.65F), new Display(0, 0, 0, 2, 4, 2, 0.25F), new Display(0, 180, 0, -4.5F, 4.5F, -5, 0.55F),
				new Display(0, 90, 0, 10, 6, -4, 1), new Display(0, 180, 5, -10, 1.75F, -10, 1.25F));
	}

	@Override
	protected Display getShelfDisplay() {
		return SHELF;
	}

	@Override
	protected float getModelFloor() {
		return FLOOR;
	}

	@Override
	protected void moveToHand() {
		HandTransforms.undoForgeTransform();
		HandTransforms.moveToHand();
	}

	@Override
	protected Display getThirdPerson(ItemStack stack, Object... data) {
		if (HandMirror.isMirrored()) {
			return isRaised(stack, data) ? RAISED_LEFT_THIRD_PERSON : LEFT_THIRD_PERSON;
		}
		return isRaised(stack, data) ? RAISED_THIRD_PERSON : super.getThirdPerson(stack, data);
	}

	@Override
	protected Display getFirstPerson(ItemStack stack, Object... data) {
		if (HandMirror.isMirrored()) {
			return isRaised(stack, data) ? RAISED_LEFT_FIRST_PERSON : LEFT_FIRST_PERSON;
		}
		return isRaised(stack, data) ? RAISED_FIRST_PERSON : super.getFirstPerson(stack, data);
	}

	@Override
	public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
		if (type == ItemRenderType.INVENTORY) {
			ItemLight.FRONT.moveLights();
		}
		super.renderItem(type, stack, data);
		if (type == ItemRenderType.INVENTORY) {
			ItemLight.BLOCK.moveLights();
		}
	}

	private static boolean isRaised(ItemStack stack, Object[] data) {
		return data[1] instanceof EntityPlayer player && player.getItemInUse() == stack;
	}

	@Override
	protected void renderModel(ItemStack stack) {
		GL11.glScalef(1, -1, -1);
		ResourceLocation texture = null;
		if (ItemShield.hasBanner(stack)) {
			banner.setItemValues(stack);
			texture = TileEntityBannerRenderer.getTexture(banner, "shield_", BANNER_BASE, "textures/entity/shield/");
		}
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture == null ? TEXTURE : texture);
		MODEL.render();
		if (stack.isItemEnchanted()) {
			ModelGlint.render(MODEL::render);
		}
	}
}
