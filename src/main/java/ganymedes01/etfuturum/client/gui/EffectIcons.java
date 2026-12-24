package ganymedes01.etfuturum.client.gui;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.client.OpenGLHelper;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.core.utils.Logger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.InventoryEffectRenderer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/**
 * Shows the effects of the player in the corner of the screen, the good ones above the bad ones.
 */
public final class EffectIcons {

	public static final EffectIcons INSTANCE = new EffectIcons();

	private static final ResourceLocation INVENTORY = new ResourceLocation("textures/gui/container/inventory.png");
	private static final ResourceLocation BACKGROUND = new ResourceLocation("textures/gui/effect_background.png");
	private static final ResourceLocation AMBIENT_BACKGROUND = new ResourceLocation("textures/gui/effect_background_ambient.png");
	private static final int BACKGROUND_SIZE = 24;
	private static final int ICON_SIZE = 18;
	private static final int ICON_OFFSET = 3;
	private static final int DISTANCE = 25;
	private static final int ROW_DISTANCE = 26;
	/** Below this time the icons blink. */
	private static final int ENDING_TIME = 200;
	/** Effects that last longer than this are in no order of time. */
	private static final int LONG_TIME = 32147;

	private static final Comparator<PotionEffect> ORDER = EffectIcons::compare;

	private static final Set<Potion> BROKEN = Collections.newSetFromMap(new IdentityHashMap<>());

	private EffectIcons() {
	}

	private static int compare(PotionEffect first, PotionEffect second) {
		int result = Boolean.compare(first.getIsAmbient(), second.getIsAmbient());
		//Counts everything that is long as the same, or else the order would not be consistent
		if (result == 0) {
			result = Integer.compare(Math.min(first.getDuration(), LONG_TIME), Math.min(second.getDuration(), LONG_TIME));
		}
		return result == 0 ? Integer.compare(getColor(first), getColor(second)) : result;
	}

	private static int getColor(PotionEffect effect) {
		return Potion.potionTypes[effect.getPotionID()].getLiquidColor();
	}

	private static boolean hasPotion(PotionEffect effect) {
		int id = effect.getPotionID();
		return id >= 0 && id < Potion.potionTypes.length && Potion.potionTypes[id] != null;
	}

	/**
	 * It is before the text of F3 is drawn, which goes over the icons.
	 */
	@SubscribeEvent
	public void onRenderText(RenderGameOverlayEvent.Text event) {
		Minecraft mc = Minecraft.getMinecraft();
		if (mc.thePlayer == null || mc.currentScreen instanceof InventoryEffectRenderer) {
			return;
		}
		List<PotionEffect> effects = new ArrayList<>();
		for (Object effect : mc.thePlayer.getActivePotionEffects()) {
			if (hasPotion((PotionEffect) effect)) {
				effects.add((PotionEffect) effect);
			}
		}
		if (effects.isEmpty()) {
			return;
		}
		Collections.sort(effects, ORDER.reversed());

		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glEnable(GL11.GL_ALPHA_TEST);
		OpenGLHelper.enableBlend();
		OpenGLHelper.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		int right = event.resolution.getScaledWidth() - ConfigFunctions.effectIconsX;
		int top = 1 + ConfigFunctions.effectIconsY;
		int good = 0;
		int bad = 0;
		for (PotionEffect effect : effects) {
			boolean isBad = Potion.potionTypes[effect.getPotionID()].isBadEffect();
			int x = right - DISTANCE * (isBad ? ++bad : ++good);
			draw(mc, effect, x, isBad ? top + ROW_DISTANCE : top);
		}
		GL11.glColor4f(1, 1, 1, 1);
		OpenGLHelper.disableBlend();
		GL11.glPopAttrib();
		mc.getTextureManager().bindTexture(Gui.icons);
	}

	private static void draw(Minecraft mc, PotionEffect effect, int x, int y) {
		GL11.glColor4f(1, 1, 1, 1);
		mc.getTextureManager().bindTexture(effect.getIsAmbient() ? AMBIENT_BACKGROUND : BACKGROUND);
		Gui.func_146110_a/*drawModalRectWithCustomSizedTexture*/(x, y, 0, 0, BACKGROUND_SIZE, BACKGROUND_SIZE, BACKGROUND_SIZE, BACKGROUND_SIZE);

		GL11.glColor4f(1, 1, 1, getAlpha(effect));
		Potion potion = Potion.potionTypes[effect.getPotionID()];
		if (potion.hasStatusIcon()) {
			mc.getTextureManager().bindTexture(INVENTORY);
			//Potions of other mods can bind their own texture when they are asked for the index
			int index = potion.getStatusIconIndex();
			//The method of the GUI draws at the depth of the hotbar, behind the background
			Gui.func_146110_a/*drawModalRectWithCustomSizedTexture*/(x + ICON_OFFSET, y + ICON_OFFSET, index % 8 * ICON_SIZE, 198 + index / 8 * ICON_SIZE, ICON_SIZE, ICON_SIZE, 256, 256);
		} else if (!BROKEN.contains(potion)) {
			try {
				//The icon is at 6, 7 in the inventory
				potion.renderInventoryEffect(x + ICON_OFFSET - 6, y + ICON_OFFSET - 7, effect, mc);
			} catch (RuntimeException e) {
				//Potions of other mods can expect that the inventory is open
				BROKEN.add(potion);
				Logger.error("The icon of " + potion.getName() + " can't be drawn outside of the inventory: " + e);
			}
		}
	}

	private static float getAlpha(PotionEffect effect) {
		int duration = effect.getDuration();
		if (effect.getIsAmbient() || duration >= ENDING_TIME) {
			return 1;
		}
		int seconds = 10 - duration / 20;
		return MathHelper.clamp_float(duration / 100F, 0, 0.5F) + MathHelper.cos(duration * (float) Math.PI / 5) * MathHelper.clamp_float(seconds / 40F, 0, 0.25F);
	}
}
