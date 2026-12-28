package ganymedes01.etfuturum.client.offhand;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.client.hand.HandMirror;
import ganymedes01.etfuturum.client.renderer.entity.MobEquipmentRenderer;
import ganymedes01.etfuturum.client.skins.ClientSkinOptions;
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

	/**
	 * Both hands hold a map, so there is nothing to mirror.
	 */
	public static boolean isLeftHand(ItemRenderer itemRenderer) {
		if (itemRenderer == renderer) {
			return !ClientSkinOptions.isLeftHanded(Minecraft.getMinecraft().thePlayer);
		}
		return ClientSkinOptions.isLeftHanded(Minecraft.getMinecraft().thePlayer) && !isMap(((ItemRendererAccessor) itemRenderer).etfuturum$getItemToRender());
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
		if (isInFirstPerson || itemRenderer != mc.entityRenderer.itemRenderer) {
			draw.run();
			return;
		}
		if (!Offhand.isAvailable(player)) {
			isInFirstPerson = true;
			try {
				draw.run();
			} finally {
				HandMirror.setMirrored(false);
				isInFirstPerson = false;
			}
			return;
		}
		boolean isLeftHanded = ClientSkinOptions.isLeftHanded(player);
		ItemStack main = ((ItemRendererAccessor) itemRenderer).etfuturum$getItemToRender();
		ItemStack offhand = ((ItemRendererAccessor) getRenderer()).etfuturum$getItemToRender();
		isInFirstPerson = true;
		try {
			if (offhand == null || !isHidden(player, main, offhand, false)) {
				GL11.glPushMatrix();
				if (offhand != null && isMap(main)) {
					OffhandMapRenderer.render(itemRenderer, partialTicks, false, isLeftHanded);
				} else {
					drawHand(player, false, draw);
				}
				GL11.glPopMatrix();
				HandMirror.setMirrored(false);
			}
			if (offhand != null && !isHidden(player, main, offhand, true)) {
				GL11.glPushMatrix();
				if (isMap(offhand)) {
					OffhandMapRenderer.render(getRenderer(), partialTicks, true, !isLeftHanded);
				} else {
					Offhand.run(player, () -> drawHand(player, true, () -> getRenderer().renderItemInFirstPerson(partialTicks)));
				}
				GL11.glPopMatrix();
			}
		} finally {
			HandMirror.setMirrored(false);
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
	 * Draws the item into the other hand of the model.
	 */
	public static void renderInThirdPerson(RenderPlayer renderPlayer, EntityPlayer player) {
		ItemStack stack = Offhand.get(player);
		if (stack == null) {
			return;
		}
		ItemStack drawn = !ConfigFunctions.enableModernHeldItemPose && player.fishEntity != null && Offhand.isOnlyInOffhand(player, Items.fishing_rod) ? new ItemStack(Items.stick) : stack;
		GL11.glPushMatrix();
		if (ClientSkinOptions.isLeftHanded(player)) {
			renderPlayer.modelBipedMain.bipedRightArm.postRender(PIXEL);
		} else {
			renderPlayer.modelBipedMain.bipedLeftArm.postRender(PIXEL);
			HandMirror.mirror();
		}
		try {
			Offhand.run(player, () -> MobEquipmentRenderer.renderInHand(player, drawn));
		} finally {
			HandMirror.setMirrored(false);
			GL11.glPopMatrix();
		}
	}

	/**
	 * @see HandMirror#drawUnmirrored
	 */
	public static void drawUnmirrored(Runnable drawing) {
		HandMirror.drawUnmirrored(drawing);
	}
}
