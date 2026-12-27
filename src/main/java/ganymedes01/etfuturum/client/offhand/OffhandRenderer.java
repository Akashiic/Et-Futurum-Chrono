package ganymedes01.etfuturum.client.offhand;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.renderer.entity.MobEquipmentRenderer;
import ganymedes01.etfuturum.items.ItemCrossbow;
import ganymedes01.etfuturum.mixins.early.offhand.client.EntityPlayerAccessor;
import ganymedes01.etfuturum.mixins.early.offhand.client.ItemRendererAccessor;
import ganymedes01.etfuturum.offhand.Offhand;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

/**
 * Draws what is in the off hand. That is done like for the main hand, but mirrored.
 */
@SideOnly(Side.CLIENT)
public final class OffhandRenderer {

	private static final float PIXEL = 0.0625F;

	private static ItemRenderer renderer;
	private static boolean isMirrored;
	private static boolean isInFirstPerson;

	private OffhandRenderer() {
	}

	private static ItemRenderer getRenderer() {
		if (renderer == null) {
			renderer = new ItemRenderer(Minecraft.getMinecraft());
		}
		return renderer;
	}

	/**
	 * @param mainRenderer The one of the game
	 * @return The one for the hand that is used now
	 */
	public static ItemRenderer getRenderer(ItemRenderer mainRenderer) {
		return Offhand.isSwapped(Minecraft.getMinecraft().thePlayer) ? getRenderer() : mainRenderer;
	}

	public static boolean isOffhand(ItemRenderer itemRenderer) {
		return itemRenderer == renderer;
	}

	/**
	 * @return If the hand in the first person view is drawn now
	 */
	public static boolean isInFirstPerson() {
		return isInFirstPerson;
	}

	/**
	 * To be called in every tick.
	 */
	public static void update() {
		EntityPlayer player = Minecraft.getMinecraft().thePlayer;
		if (player == null) {
			return;
		}
		ItemRenderer offhandRenderer = getRenderer();
		//The off hand doesn't go down when another slot is selected
		((ItemRendererAccessor) offhandRenderer).etfuturum$setEquippedItemSlot(player.inventory.currentItem);
		if (Offhand.isAvailable(player)) {
			Offhand.run(player, offhandRenderer::updateEquippedItem);
		} else {
			((ItemRendererAccessor) offhandRenderer).etfuturum$setItemToRender(null);
		}
	}

	/**
	 * @param draw Draws the hand of the given renderer
	 */
	public static void renderInFirstPerson(ItemRenderer itemRenderer, float partialTicks, Runnable draw) {
		Minecraft mc = Minecraft.getMinecraft();
		EntityPlayer player = mc.thePlayer;
		if (isInFirstPerson || itemRenderer != mc.entityRenderer.itemRenderer || !Offhand.isAvailable(player)) {
			draw.run();
			return;
		}
		ItemStack main = ((ItemRendererAccessor) itemRenderer).etfuturum$getItemToRender();
		ItemStack offhand = ((ItemRendererAccessor) getRenderer()).etfuturum$getItemToRender();
		isInFirstPerson = true;
		try {
			if (offhand == null || !isHidden(player, main, offhand, false)) {
				GL11.glPushMatrix();
				if (offhand != null && isMap(main)) {
					OffhandMapRenderer.render(itemRenderer, partialTicks, false);
				} else {
					drawHand(player, false, draw);
				}
				GL11.glPopMatrix();
			}
			if (offhand != null && !isHidden(player, main, offhand, true)) {
				GL11.glPushMatrix();
				if (isMap(offhand)) {
					OffhandMapRenderer.render(getRenderer(), partialTicks, true);
				} else {
					Offhand.run(player, () -> drawHand(player, true, () -> getRenderer().renderItemInFirstPerson(partialTicks)));
				}
				GL11.glPopMatrix();
			}
		} finally {
			stopMirroring();
			isInFirstPerson = false;
		}
	}

	/**
	 * The player must not look like using or swinging the item if it's the other hand that does so. Mods that move the hand ask for that too.
	 */
	private static void drawHand(EntityPlayer player, boolean offhand, Runnable draw) {
		EntityPlayerAccessor accessor = (EntityPlayerAccessor) player;
		int useCount = accessor.etfuturum$getItemInUseCount();
		float swing = player.swingProgress;
		float prevSwing = player.prevSwingProgress;
		if (Offhand.isUsing(player) != offhand) {
			accessor.etfuturum$setItemInUseCount(0);
		}
		if (Offhand.getState(player).isSwinging() != offhand) {
			player.swingProgress = player.prevSwingProgress = 0;
		}
		try {
			draw.run();
		} finally {
			accessor.etfuturum$setItemInUseCount(useCount);
			player.swingProgress = swing;
			player.prevSwingProgress = prevSwing;
		}
	}

	private static boolean isMap(ItemStack stack) {
		return stack != null && stack.getItem() instanceof ItemMap;
	}

	/**
	 * Only one hand is seen while a bow or a crossbow is drawn, as that takes both.
	 */
	private static boolean isHidden(EntityPlayer player, ItemStack main, ItemStack offhand, boolean offhandAsked) {
		if (player.isUsingItem()) {
			boolean usesOffhand = Offhand.isUsing(player);
			if (isBowLike(usesOffhand ? offhand : main)) {
				return usesOffhand != offhandAsked;
			}
			return offhandAsked && !usesOffhand && isChargedCrossbow(offhand);
		}
		return offhandAsked && isChargedCrossbow(main);
	}

	private static boolean isBowLike(ItemStack stack) {
		return stack != null && (stack.getItem() instanceof ItemBow || stack.getItem() instanceof ItemCrossbow);
	}

	static boolean isChargedCrossbow(ItemStack stack) {
		return stack != null && stack.getItem() instanceof ItemCrossbow && ItemCrossbow.isCharged(stack);
	}

	/**
	 * Everything that is drawn after this is a mirror image, until the matrix is restored.
	 */
	public static void mirror() {
		GL11.glScalef(-1, 1, 1);
		setMirrored(true);
	}

	static void stopMirroring() {
		setMirrored(false);
	}

	private static void setMirrored(boolean mirrored) {
		if (mirrored != isMirrored) {
			isMirrored = mirrored;
			GL11.glFrontFace(mirrored ? GL11.GL_CW : GL11.GL_CCW);
		}
	}

	/**
	 * Draws something that has its middle at x = 0 and would look wrong as a mirror image, like blocks.
	 */
	public static void drawUnmirrored(Runnable draw) {
		if (!isMirrored) {
			draw.run();
			return;
		}
		GL11.glPushMatrix();
		GL11.glScalef(-1, 1, 1);
		stopMirroring();
		try {
			draw.run();
		} finally {
			setMirrored(true);
			GL11.glPopMatrix();
		}
	}

	/**
	 * Draws the item into the left hand of the model.
	 */
	public static void renderInThirdPerson(RenderPlayer renderPlayer, EntityPlayer player) {
		ItemStack stack = Offhand.get(player);
		if (stack == null) {
			return;
		}
		ItemStack drawn = player.fishEntity != null && Offhand.isOnlyInOffhand(player, Items.fishing_rod) ? new ItemStack(Items.stick) : stack;
		GL11.glPushMatrix();
		renderPlayer.modelBipedMain.bipedLeftArm.postRender(PIXEL);
		mirror();
		try {
			Offhand.run(player, () -> MobEquipmentRenderer.renderInHand(player, drawn));
		} finally {
			stopMirroring();
			GL11.glPopMatrix();
		}
	}
}
