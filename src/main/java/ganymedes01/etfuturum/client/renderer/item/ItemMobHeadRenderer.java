package ganymedes01.etfuturum.client.renderer.item;

import ganymedes01.etfuturum.client.renderer.tileentity.TileEntityMobHeadRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

/**
 * The heads that are blocks, in the hand, in a slot and as a helmet.
 */
public class ItemMobHeadRenderer extends ItemDisplayRenderer {

	private static final Display DRAGON_SLOT = new Display(30, 45, 0, -2, 2, 0, 0.6F);
	private static final Display DRAGON_THIRD_PERSON = new Display(0, 180, 0, 0, -1, 2, 0.5F);
	private static final Display DRAGON_SHELF = new Display(0, 0, 0, 0, 2, 0, 1.25F);
	private static final int HELMET_SLOT = 4;
	private static final float HELMET_SCALE = 1.9F;

	private final TileEntityMobHeadRenderer renderer;
	private final boolean isDragon;

	public ItemMobHeadRenderer(TileEntityMobHeadRenderer renderer, boolean isDragon) {
		super(isDragon ? DRAGON_SLOT : ItemSkullRenderer.SLOT, ItemSkullRenderer.GROUND, ItemSkullRenderer.FRAME,
				isDragon ? DRAGON_THIRD_PERSON : ItemSkullRenderer.THIRD_PERSON, ItemSkullRenderer.FIRST_PERSON);
		this.renderer = renderer;
		this.isDragon = isDragon;
	}

	/**
	 * Without it, it wouldn't get onto the head of a player.
	 */
	@Override
	public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
		return type == ItemRenderType.EQUIPPED || super.shouldUseRenderHelper(type, stack, helper);
	}

	@Override
	protected Display getShelfDisplay() {
		return isDragon ? DRAGON_SHELF : ItemSkullRenderer.SHELF;
	}

	@Override
	protected void moveToHand() {
		HandTransforms.moveBlockToHand();
	}

	private static boolean isHelmet(ItemRenderType type, ItemStack stack, Object... data) {
		return type == ItemRenderType.EQUIPPED && data.length > 1 && data[1] instanceof EntityLivingBase entity && entity.getEquipmentInSlot(HELMET_SLOT) == stack && entity.getHeldItem() != stack;
	}

	@Override
	public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
		if (!isHelmet(type, stack, data)) {
			super.renderItem(type, stack, data);
			return;
		}
		GL11.glPushMatrix();
		GL11.glTranslatef(0.5F, 0.5F, 0.5F);
		GL11.glScalef(HELMET_SCALE, HELMET_SCALE, HELMET_SCALE);
		GL11.glRotatef(-90, 0, 1, 0);
		GL11.glTranslatef(0, -0.21F, 0);
		renderer.renderHead(isDragon, 0);
		GL11.glPopMatrix();
	}

	@Override
	protected void renderModel(ItemStack stack) {
		GL11.glTranslatef(0.5F, 0, 0.5F);
		GL11.glRotatef(180, 0, 1, 0);
		renderer.renderHead(isDragon, 0);
	}
}
