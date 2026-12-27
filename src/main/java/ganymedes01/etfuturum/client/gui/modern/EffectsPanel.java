package ganymedes01.etfuturum.client.gui.modern;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * The effects of the player, at the right side of the inventory. Where they don't fit, only their icons are shown.
 */
public final class EffectsPanel {

	private static final ResourceLocation INVENTORY = new ResourceLocation("textures/gui/container/inventory.png");
	private static final int DISTANCE = 2;
	private static final int SIZE = 32;
	private static final int ICON_SIZE = 18;
	private static final int PADDING = 7;
	private static final int WIDTH_FOR_TEXT = 120;
	private static final int ROW = 33;
	private static final int MAX_LOOSE_ROWS = 5;
	private static final int SPACE_FOR_ROWS = 132;

	/** Longer effects are not in the order of their durations, which would change all the time */
	private static final int MAX_SORTED_DURATION = 32147;
	private static final Comparator<PotionEffect> BY_COLOR = Comparator.comparing(PotionEffect::getIsAmbient).thenComparingInt(EffectsPanel::getColor);
	private static final Comparator<PotionEffect> BY_DURATION = Comparator.comparing(PotionEffect::getIsAmbient).thenComparingInt(PotionEffect::getDuration)
			.thenComparingInt(EffectsPanel::getColor);

	private static GuiScreen drawnOn;
	private static int drawnX;
	private static int drawnY;
	private static int drawnWidth;
	private static int drawnHeight;
	private static List<String> tooltip;

	private EffectsPanel() {
	}

	private static List<PotionEffect> getEffects(Minecraft mc) {
		List<PotionEffect> effects = new ArrayList<>();
		for (Object object : mc.thePlayer.getActivePotionEffects()) {
			PotionEffect effect = (PotionEffect) object;
			int id = effect.getPotionID();
			if (id >= 0 && id < Potion.potionTypes.length && Potion.potionTypes[id] != null) {
				effects.add(effect);
			}
		}
		effects.sort(EffectsPanel::compare);
		return effects;
	}

	private static int compare(PotionEffect first, PotionEffect second) {
		boolean areLong = first.getDuration() > MAX_SORTED_DURATION && second.getDuration() > MAX_SORTED_DURATION;
		boolean areAmbient = first.getIsAmbient() && second.getIsAmbient();
		return (areLong || areAmbient ? BY_COLOR : BY_DURATION).compare(first, second);
	}

	private static int getColor(PotionEffect effect) {
		return Potion.potionTypes[effect.getPotionID()].getLiquidColor();
	}

	private static String getDuration(PotionEffect effect) {
		if (effect.getIsPotionDurationMax()) {
			return Potion.getDurationString(effect);
		}
		int seconds = effect.getDuration() / 20;
		int minutes = seconds / 60;
		int hours = minutes / 60;
		String duration = String.format(Locale.ROOT, "%02d:%02d", minutes % 60, seconds % 60);
		return hours > 0 ? String.format(Locale.ROOT, "%02d:", hours) + duration : duration;
	}

	private static int getRowDistance(int amount) {
		return amount > MAX_LOOSE_ROWS ? SPACE_FOR_ROWS / (amount - 1) : ROW;
	}

	private static int getMaxWidth(int available) {
		return available >= WIDTH_FOR_TEXT ? available - PADDING : SIZE;
	}

	/**
	 * Whether this part of the screen was taken by the effects when they were last drawn.
	 */
	public static boolean intersects(GuiScreen screen, int x, int y, int width, int height) {
		return screen == drawnOn && drawnWidth > 0 && x < drawnX + drawnWidth && x + width > drawnX - DISTANCE && y < drawnY + drawnHeight && y + height > drawnY;
	}

	private static int getWidth(FontRenderer font, String name, String duration, int maxWidth) {
		return Math.min(maxWidth, SIZE + Math.max(font.getStringWidth(name), font.getStringWidth(duration)) + PADDING);
	}

	private static String getName(PotionEffect effect) {
		String name = I18n.format(Potion.potionTypes[effect.getPotionID()].getName());
		if (effect.getAmplifier() < 1 || effect.getAmplifier() > 9) {
			return name;
		}
		return name + " " + I18n.format("enchantment.level." + (effect.getAmplifier() + 1));
	}

	/**
	 * @return The text of the effect that the mouse was over when they were last drawn, if it was not all visible.
	 */
	public static List<String> getTooltip(GuiScreen screen) {
		return screen == drawnOn ? tooltip : null;
	}

	public static void draw(Minecraft mc, int inventoryRight, int top, int screenWidth, int mouseX, int mouseY) {
		int x = inventoryRight + DISTANCE;
		int available = screenWidth - x;
		List<PotionEffect> effects = available < SIZE ? new ArrayList<>() : getEffects(mc);
		int rowDistance = getRowDistance(effects.size());
		tooltip = null;
		drawnOn = mc.currentScreen;
		drawnX = x;
		drawnY = top;
		drawnWidth = 0;
		drawnHeight = effects.isEmpty() ? 0 : (effects.size() - 1) * rowDistance + SIZE;
		GL11.glDisable(GL11.GL_LIGHTING);
		for (int i = 0; i < effects.size(); i++) {
			PotionEffect effect = effects.get(i);
			Potion potion = Potion.potionTypes[effect.getPotionID()];
			int y = top + i * rowDistance;
			String name = getName(effect);
			String duration = getDuration(effect);
			int width = getWidth(mc.fontRenderer, name, duration, getMaxWidth(available));
			drawnWidth = Math.max(drawnWidth, width);
			GL11.glColor4f(1F, 1F, 1F, 1F);
			GuiSprites.drawNineSlice(effect.getIsAmbient() ? "container/inventory/effect_background_ambient" : "container/inventory/effect_background",
					x, y, width, SIZE, SIZE, SIZE, 4);
			if (potion.hasStatusIcon()) {
				int icon = potion.getStatusIconIndex();
				GuiSprites.drawPart(INVENTORY, x + PADDING, y + PADDING, ICON_SIZE, ICON_SIZE, icon % 8 * ICON_SIZE, 198 + icon / 8 * ICON_SIZE,
						ICON_SIZE, ICON_SIZE, 256, 256);
			}
			potion.renderInventoryEffect(x + 1, y, effect, mc);
			int textWidth = width - SIZE - PADDING;
			boolean isCut = mc.fontRenderer.getStringWidth(name) > textWidth;
			if (textWidth > 0 && potion.shouldRenderInvText(effect)) {
				mc.fontRenderer.drawStringWithShadow(isCut ? cut(mc.fontRenderer, name, textWidth) : name, x + SIZE, y + PADDING, 0xFFFFFF);
				mc.fontRenderer.drawStringWithShadow(duration, x + SIZE, y + PADDING + 9, 0x808080);
			}
			if (isCut && mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY < y + rowDistance) {
				tooltip = Arrays.asList(name, duration);
			}
		}
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glColor4f(1F, 1F, 1F, 1F);
	}

	private static String cut(FontRenderer font, String text, int width) {
		return font.trimStringToWidth(text, width - font.getStringWidth("...")) + "...";
	}
}
