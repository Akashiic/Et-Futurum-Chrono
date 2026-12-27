package ganymedes01.etfuturum.client.renderer.item;

import ganymedes01.etfuturum.client.model.ModelShield;
import ganymedes01.etfuturum.client.offhand.OffhandRenderer;
import ganymedes01.etfuturum.client.renderer.ModelGlint;
import ganymedes01.etfuturum.client.renderer.tileentity.TileEntityBannerRenderer;
import ganymedes01.etfuturum.items.ItemShield;
import ganymedes01.etfuturum.tileentities.TileEntityBanner;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

public class ItemShieldRenderer implements IItemRenderer {

	private static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/shield/shield_base_nopattern.png");
	private static final ResourceLocation BANNER_BASE = new ResourceLocation("textures/entity/shield/shield_base.png");
	private static final ModelShield MODEL = new ModelShield();

	private final TileEntityBanner banner = new TileEntityBanner();

	@Override
	public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
		return type != ItemRenderType.FIRST_PERSON_MAP;
	}

	@Override
	public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
		return type == ItemRenderType.ENTITY && (helper == ItemRendererHelper.ENTITY_BOBBING || helper == ItemRendererHelper.ENTITY_ROTATION);
	}

	@Override
	public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
		GL11.glPushMatrix();
		switch (type) {
			case EQUIPPED_FIRST_PERSON -> {
				HandTransforms.undoForgeTransform();
				HandTransforms.moveToFirstPersonHand();
				if (isRaised(stack, data)) {
					HandTransforms.display(0, 180, -5, -15, 3.25F, -11, 1.25F);
				} else {
					HandTransforms.display(0, 180, 5, -10, 1.75F, -10, 1.25F);
				}
			}
			case EQUIPPED -> {
				HandTransforms.undoForgeTransform();
				HandTransforms.moveToHand();
				if (isRaised(stack, data)) {
					HandTransforms.display(45, 155, 0, -3.49F, 11, -2, 1);
				} else {
					HandTransforms.display(0, 90, 0, 10, 6, -4, 1);
				}
			}
			case INVENTORY -> {
				GL11.glTranslatef(8, 8, 8);
				GL11.glScalef(16, -16, 16);
				HandTransforms.display(15, -25, -5, 2, 3, 0, 0.65F);
			}
			default -> {
				GL11.glScalef(2, 2, 2);
				if (RenderItem.renderInFrame) {
					GL11.glTranslatef(0, 0.09F, 0);
					GL11.glScalef(0.5F, 0.5F, 0.5F);
					//Frames look the other way in modern versions
					GL11.glRotatef(180, 0, 1, 0);
					HandTransforms.display(0, 180, 0, -4.5F, 4.5F, -5, 0.55F);
				} else {
					HandTransforms.display(0, 0, 0, 2, 4, 2, 0.25F);
				}
			}
		}
		GL11.glScalef(1, -1, -1);
		if (type == ItemRenderType.INVENTORY) {
			GL11.glEnable(GL11.GL_LIGHTING);
			GL11.glEnable(GL11.GL_DEPTH_TEST);
		}
		OffhandRenderer.drawUnmirrored(() -> renderModel(stack));
		if (type == ItemRenderType.INVENTORY) {
			GL11.glDisable(GL11.GL_LIGHTING);
		}
		GL11.glPopMatrix();
	}

	private static boolean isRaised(ItemStack stack, Object[] data) {
		return data[1] instanceof EntityPlayer player && player.getItemInUse() == stack;
	}

	private void renderModel(ItemStack stack) {
		ResourceLocation texture = null;
		if (ItemShield.hasBanner(stack)) {
			banner.setItemValues(stack);
			texture = TileEntityBannerRenderer.getTexture(banner, "shield_", BANNER_BASE, "textures/entity/shield/");
		}
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture == null ? TEXTURE : texture);
		boolean rescale = GL11.glIsEnabled(GL12.GL_RESCALE_NORMAL);
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		GL11.glColor4f(1, 1, 1, 1);
		MODEL.render();
		if (stack.isItemEnchanted()) {
			ModelGlint.render(MODEL::render);
		}
		if (!rescale) {
			GL11.glDisable(GL12.GL_RESCALE_NORMAL);
		}
	}
}
