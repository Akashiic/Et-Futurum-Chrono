package ganymedes01.etfuturum.client.gui.recipebook;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.gui.modern.GuiSprites;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.recipebook.BookRecipe;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;

/**
 * Tells the player about new recipes in the corner of the screen.
 */
public final class RecipeToast {

	public static final RecipeToast INSTANCE = new RecipeToast();

	private static final int WIDTH = 160;
	private static final int HEIGHT = 32;
	private static final long SLIDE_TIME = 600L;
	private static final long DISPLAY_TIME = 5000L;
	private static final long ACHIEVEMENT_TIMEOUT = 200L;

	private final List<BookRecipe> recipes = new ArrayList<>();
	private long startTime;
	/** New recipes make it stay for longer. */
	private long lastChange;
	private boolean isLeaving;

	private RecipeToast() {
	}

	void show(List<BookRecipe> unlocked) {
		long time = Minecraft.getSystemTime();
		if (recipes.isEmpty() || isLeaving) {
			recipes.clear();
			startTime = time;
			isLeaving = false;
			playSound("in");
		}
		recipes.addAll(unlocked);
		lastChange = Math.max(time, startTime + SLIDE_TIME);
	}

	private static void playSound(String name) {
		Minecraft.getMinecraft().thePlayer.playSound(Reference.MCAssetVer + ":ui.toast." + name, 1F, 1F);
	}

	@SubscribeEvent
	public void onRenderTick(TickEvent.RenderTickEvent event) {
		if (event.phase != TickEvent.Phase.END || recipes.isEmpty()) {
			return;
		}
		Minecraft mc = Minecraft.getMinecraft();
		long time = Minecraft.getSystemTime();
		long leaving = time - lastChange - DISPLAY_TIME;
		if (mc.thePlayer == null || leaving > SLIDE_TIME) {
			recipes.clear();
			return;
		}
		if (leaving > 0 && !isLeaving) {
			isLeaving = true;
			playSound("out");
		}
		float hidden = leaving > 0 ? (float) leaving / SLIDE_TIME : 1F - Math.min((float) (time - startTime) / SLIDE_TIME, 1F);
		ScaledResolution resolution = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
		mc.entityRenderer.setupOverlayRendering();
		GL11.glPushMatrix();
		//In front of the open screen and its items
		GL11.glTranslatef(resolution.getScaledWidth() - WIDTH * (1F - hidden * hidden), time - ModernGuis.achievementTime < ACHIEVEMENT_TIMEOUT ? HEIGHT : 0F, 500F);
		draw(mc, time);
		GL11.glPopMatrix();
	}

	private void draw(Minecraft mc, long time) {
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		GuiSprites.draw("toast/recipe", 0, 0, WIDTH, HEIGHT);
		mc.fontRenderer.drawString(I18n.format("recipe.toast.title"), 30, 7, 0xFF500050);
		mc.fontRenderer.drawString(I18n.format("recipe.toast.description"), 30, 18, 0xFF000000);
		double timeForEach = Math.max(1D, (double) DISPLAY_TIME / recipes.size());
		BookRecipe recipe = recipes.get((int) ((time - startTime) / timeForEach % recipes.size()));
		GL11.glPushMatrix();
		GL11.glScalef(0.6F, 0.6F, 1F);
		BookItems.draw(getStation(recipe), 3, 3);
		GL11.glPopMatrix();
		BookItems.draw(recipe.output, 8, 8);
	}

	private static ItemStack getStation(BookRecipe recipe) {
		switch (recipe.type) {
			case FURNACE:
				return new ItemStack(Blocks.furnace);
			case BLAST_FURNACE:
				return ModBlocks.BLAST_FURNACE.newItemStack();
			case SMOKER:
				return ModBlocks.SMOKER.newItemStack();
			default:
				return new ItemStack(Blocks.crafting_table);
		}
	}
}
