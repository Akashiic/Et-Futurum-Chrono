package ganymedes01.etfuturum.client.offhand;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import ganymedes01.etfuturum.offhand.Offhand;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.inventory.Slot;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.TextureStitchEvent;
import org.lwjgl.opengl.GL11;

import java.util.List;

/**
 * The slot of the off hand in the screens of the inventory.
 */
@SideOnly(Side.CLIENT)
public final class OffhandGui {

	public static final OffhandGui INSTANCE = new OffhandGui();

	private static final ResourceLocation INVENTORY = new ResourceLocation("textures/gui/container/inventory.png");
	private static final int ITEM_ATLAS = 1;
	private static final int SLOT_SIZE = 18;
	/** Of the first slot below the armor in the texture. */
	private static final int SLOT_U = 7;
	private static final int SLOT_V = 83;
	private static final int MODERN_CREATIVE_X = 35;
	private static final int MODERN_CREATIVE_Y = 20;
	/** The texture of 1.7.10 has the player at the place of newer versions. */
	private static final int CREATIVE_X = 127;
	private static final int CREATIVE_Y = 20;

	private static IIcon emptySlotIcon;

	private OffhandGui() {
	}

	@SubscribeEvent
	public void registerIcons(TextureStitchEvent.Pre event) {
		if (event.map.getTextureType() == ITEM_ATLAS) {
			emptySlotIcon = event.map.registerIcon("empty_slot_shield");
		}
	}

	public static IIcon getEmptySlotIcon() {
		return emptySlotIcon;
	}

	/**
	 * @return If the textures of the screens already have this slot
	 */
	private static boolean hasModernTextures() {
		return ModernGuis.areActive();
	}

	/**
	 * Draws the background of the slot into the inventory.
	 */
	public static void drawSlot(Gui gui, int guiLeft, int guiTop, Slot slot) {
		Minecraft mc = Minecraft.getMinecraft();
		if (slot == null || hasModernTextures() || !Offhand.isAvailable(mc.thePlayer)) {
			return;
		}
		GL11.glColor4f(1, 1, 1, 1);
		mc.getTextureManager().bindTexture(INVENTORY);
		gui.drawTexturedModalRect(guiLeft + slot.xDisplayPosition - 1, guiTop + slot.yDisplayPosition - 1, SLOT_U, SLOT_V, SLOT_SIZE, SLOT_SIZE);
	}

	/**
	 * To be called when the inventory of the creative mode is opened, which moves all slots.
	 */
	public static void moveCreativeSlot(List<Slot> slots) {
		Slot slot = getSlot(slots);
		if (slot != null) {
			slot.xDisplayPosition = hasModernTextures() ? MODERN_CREATIVE_X : CREATIVE_X;
			slot.yDisplayPosition = hasModernTextures() ? MODERN_CREATIVE_Y : CREATIVE_Y;
		}
	}

	public static Slot getSlot(List<Slot> slots) {
		return slots.size() > Offhand.CONTAINER_SLOT ? slots.get(Offhand.CONTAINER_SLOT) : null;
	}
}
