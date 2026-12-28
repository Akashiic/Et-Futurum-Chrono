package ganymedes01.etfuturum.client.renderer.item;

import net.minecraft.item.ItemStack;

import java.util.function.Consumer;

/**
 * The items of the blocks that are drawn by the renderer of their tile entity.
 */
public class BlockEntityItemRenderer extends ItemDisplayRenderer {

	private static final Display BOX_SLOT = new Display(30, 45, 0, 0, 0, 0, 0.625F);
	private static final Display BOX_GROUND = new Display(0, 0, 0, 0, 3, 0, 0.25F);
	private static final Display BOX_FRAME = new Display(0, 180, 0, 0, 0, 0, 0.5F);
	private static final Display BOX_THIRD_PERSON = new Display(75, 315, 0, 0, 2.5F, 0, 0.375F);
	private static final Display BOX_FIRST_PERSON = new Display(0, 315, 0, 0, 0, 0, 0.4F);

	private static final float CONDUIT_FLOOR = 5 / 16F;
	private static final float POT_TOP = 20 / 16F;
	private static final float BANNER_TOP = 44 / 24F;

	private final Consumer<ItemStack> model;
	private final float floor;
	private final Display shelf;
	private final boolean isLitFromFront;

	private BlockEntityItemRenderer(Consumer<ItemStack> model, float floor, float top, boolean isLitFromFront, Display slot, Display ground, Display frame, Display thirdPerson, Display firstPerson) {
		super(slot, ground, frame, thirdPerson, firstPerson);
		this.model = model;
		this.floor = floor;
		shelf = new Display(0, 0, 0, 0, 8 - (floor + top) * 8, 0, 1);
		this.isLitFromFront = isLitFromFront;
	}

	/**
	 * For chests that look to the south, and shulker boxes.
	 *
	 * @param model Draws it in the space of a block, from 0 to 1
	 * @param top   How high it is there
	 */
	public static BlockEntityItemRenderer box(Consumer<ItemStack> model, float top) {
		return new BlockEntityItemRenderer(model, 0, top, false, BOX_SLOT, BOX_GROUND, BOX_FRAME, BOX_THIRD_PERSON, BOX_FIRST_PERSON);
	}

	public static BlockEntityItemRenderer conduit(Consumer<ItemStack> model) {
		return new BlockEntityItemRenderer(model, CONDUIT_FLOOR, 1 - CONDUIT_FLOOR, false, new Display(30, 45, 0, 0, 0, 0, 1), new Display(0, 0, 0, 0, 3, 0, 0.5F), new Display(0, 180, 0, 0, 0, 0, 1),
				new Display(75, 315, 0, 0, 2.5F, 0, 0.5F), new Display(0, 315, 0, 0, 0, 0, 0.8F));
	}

	public static BlockEntityItemRenderer decoratedPot(Consumer<ItemStack> model) {
		return new BlockEntityItemRenderer(model, 0, POT_TOP, true, new Display(30, 45, 0, 0, 0, 0, 0.6F), new Display(0, 0, 0, 0, 1, 0, 0.25F), new Display(0, 180, 0, 0, 0, 0, 0.5F),
				new Display(0, 90, 0, 0, 2, 0.5F, 0.375F), new Display(0, 90, 0, 0, 0, 0, 0.375F));
	}

	public static BlockEntityItemRenderer banner(Consumer<ItemStack> model) {
		return new BlockEntityItemRenderer(model, 0, BANNER_TOP, true, new Display(30, 20, 0, 0, -3.25F, 0, 0.5325F), new Display(0, 0, 0, 0, 1, 0, 0.25F), new Display(0, 180, 0, 0, 0, 0, 0.5F),
				new Display(0, 90, 0, 0, 2, 0.5F, 0.375F), new Display(0, 90, 0, 0, 0, 0, 0.375F));
	}

	@Override
	public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
		return type == ItemRenderType.EQUIPPED || super.shouldUseRenderHelper(type, stack, helper);
	}

	@Override
	protected void moveToHand() {
		HandTransforms.moveBlockToHand();
	}

	@Override
	protected Display getShelfDisplay() {
		return shelf;
	}

	@Override
	protected float getModelFloor() {
		return floor;
	}

	@Override
	public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
		boolean moveLights = isLitFromFront && type == ItemRenderType.INVENTORY;
		if (moveLights) {
			ItemLight.FRONT.moveLights();
		}
		super.renderItem(type, stack, data);
		if (moveLights) {
			ItemLight.BLOCK.moveLights();
		}
	}

	@Override
	protected void renderModel(ItemStack stack) {
		model.accept(stack);
	}
}
