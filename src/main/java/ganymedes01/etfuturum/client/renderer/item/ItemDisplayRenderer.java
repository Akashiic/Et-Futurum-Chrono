package ganymedes01.etfuturum.client.renderer.item;

import ganymedes01.etfuturum.client.offhand.OffhandRenderer;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.util.Random;

/**
 * An item with a model that is placed as newer versions do it, with the display section of their model files.
 */
public abstract class ItemDisplayRenderer implements IItemRenderer {

	private static final int COPIES_SEED = 187;
	private static final float COPIES_SPREAD = 0.3F;

	private final Display slot;
	private final Display ground;
	private final Display frame;
	private final Display thirdPerson;
	private final Display firstPerson;

	protected ItemDisplayRenderer(Display slot, Display ground, Display frame, Display thirdPerson, Display firstPerson) {
		this.slot = slot;
		this.ground = ground;
		this.frame = frame;
		this.thirdPerson = thirdPerson;
		this.firstPerson = firstPerson;
	}

	/**
	 * Draws the model in the space of a block, from 0 to 1.
	 */
	protected abstract void renderModel(ItemStack stack);

	/**
	 * From where the renderer of the player or the mob has left it.
	 */
	protected void moveToHand() {
		HandTransforms.undoForgeTransform();
		HandTransforms.moveFlatItemToHand();
	}

	@Override
	public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
		return type != ItemRenderType.FIRST_PERSON_MAP;
	}

	@Override
	public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
		return helper == ItemRendererHelper.ENTITY_BOBBING || helper == ItemRendererHelper.ENTITY_ROTATION;
	}

	@Override
	public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
		GL11.glPushMatrix();
		switch (type) {
			case INVENTORY -> {
				HandTransforms.moveToSlot();
				GL11.glEnable(GL11.GL_LIGHTING);
				GL11.glEnable(GL11.GL_DEPTH_TEST);
				GL11.glEnable(GL11.GL_ALPHA_TEST);
				render(slot, stack);
				GL11.glDisable(GL11.GL_ALPHA_TEST);
				GL11.glDisable(GL11.GL_LIGHTING);
			}
			case EQUIPPED_FIRST_PERSON -> {
				HandTransforms.undoForgeTransform();
				HandTransforms.moveToFirstPersonHand();
				render(firstPerson, stack);
			}
			case EQUIPPED -> {
				moveToHand();
				render(thirdPerson, stack);
			}
			default -> {
				if (RenderItem.renderInFrame) {
					HandTransforms.moveToFrame();
					render(frame, stack);
				} else {
					HandTransforms.moveToGround(ground.getFloor());
					renderCopies(stack, data);
				}
			}
		}
		GL11.glPopMatrix();
	}

	private void renderCopies(ItemStack stack, Object[] data) {
		//The stack that is passed on has only one item
		int size = data.length > 1 && data[1] instanceof EntityItem item ? item.getEntityItem().stackSize : 1;
		int copies = size > 48 ? 5 : size > 32 ? 4 : size > 16 ? 3 : size > 1 ? 2 : 1;
		Random random = new Random(COPIES_SEED);
		render(ground, stack);
		for (int i = 1; i < copies; i++) {
			GL11.glPushMatrix();
			GL11.glTranslatef((random.nextFloat() - 0.5F) * COPIES_SPREAD, (random.nextFloat() - 0.5F) * COPIES_SPREAD, (random.nextFloat() - 0.5F) * COPIES_SPREAD);
			render(ground, stack);
			GL11.glPopMatrix();
		}
	}

	private void render(Display display, ItemStack stack) {
		GL11.glPushMatrix();
		display.apply();
		boolean rescale = GL11.glIsEnabled(GL12.GL_RESCALE_NORMAL);
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glTranslatef(0.5F, 0, 0);
		OffhandRenderer.drawUnmirrored(() -> {
			GL11.glTranslatef(-0.5F, 0, 0);
			renderModel(stack);
		});
		if (!rescale) {
			GL11.glDisable(GL12.GL_RESCALE_NORMAL);
		}
		GL11.glPopMatrix();
	}

	protected static final class Display {

		private final float rotationX;
		private final float rotationY;
		private final float rotationZ;
		private final float x;
		private final float y;
		private final float z;
		private final float scale;

		Display(float rotationX, float rotationY, float rotationZ, float x, float y, float z, float scale) {
			this.rotationX = rotationX;
			this.rotationY = rotationY;
			this.rotationZ = rotationZ;
			this.x = x;
			this.y = y;
			this.z = z;
			this.scale = scale;
		}

		private void apply() {
			HandTransforms.display(rotationX, rotationY, rotationZ, x, y, z, scale);
		}

		/**
		 * The height of the lower side of the block, when it isn't tilted.
		 */
		private float getFloor() {
			return y * 0.0625F - scale / 2;
		}
	}
}
