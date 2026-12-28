package ganymedes01.etfuturum.client.gui.credits;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import ganymedes01.etfuturum.client.ModernBlockTexturesResourcePack;
import ganymedes01.etfuturum.client.gui.modern.GuiSprites;
import ganymedes01.etfuturum.client.gui.modern.MenuBackground;
import ganymedes01.etfuturum.client.gui.modern.TitleLogo;
import ganymedes01.etfuturum.client.renderer.EndPortalEffect;
import ganymedes01.etfuturum.core.utils.Logger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiWinGame;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * The poem of the end and the credits after it, or only the credits. Other mods and the music of the game know it as the one of 1.7.10.
 */
public class GuiCreditsRoll extends GuiWinGame {

	private static final ResourceLocation POEM = new ResourceLocation("texts/end.txt");
	private static final ResourceLocation VIGNETTE = new ResourceLocation("textures/misc/vignette.png");
	private static final String HIDDEN_WORD = "" + EnumChatFormatting.WHITE + EnumChatFormatting.OBFUSCATED + EnumChatFormatting.GREEN + EnumChatFormatting.AQUA;
	private static final String HEADING_LINE = EnumChatFormatting.WHITE + "============";
	private static final String NAME_PREFIX = "           ";
	private static final long HIDDEN_WORDS_SEED = 8124371L;

	private static final int TEXT_WIDTH = 256;
	private static final int LINE_HEIGHT = 12;
	private static final int LOGO_SPACE = 100;
	private static final float POEM_SPEED = 0.5F;
	private static final float CREDITS_SPEED = 0.75F;
	private static final float FASTER = 5F;
	private static final float FASTER_WITH_CONTROL = 15F;
	private static final float MILLISECONDS_PER_TICK = 50F;

	private final GuiScreen parent;
	private final boolean hasPoem;
	private List<String> lines;
	private final Set<Integer> centeredLines = new HashSet<>();
	private float scroll;
	private long lastTime;

	/**
	 * After the End.
	 */
	public GuiCreditsRoll() {
		parent = null;
		hasPoem = true;
	}

	GuiCreditsRoll(GuiScreen parent) {
		this.parent = parent;
		hasPoem = false;
	}

	@Override
	public void initGui() {
		if (lines != null) {
			return;
		}
		lines = new ArrayList<>();
		lastTime = Minecraft.getSystemTime();
		try {
			if (hasPoem) {
				addPoem(mc.getResourceManager().getResource(POEM).getInputStream());
			}
			addCredits(ModernBlockTexturesResourcePack.openModernText("credits.json"));
			if (hasPoem) {
				addPoem(ModernBlockTexturesResourcePack.openModernText("postcredits.txt"));
			}
		} catch (IOException | JsonParseException | IllegalStateException e) {
			Logger.error("Could not load the credits: " + e);
		}
	}

	@SuppressWarnings("unchecked")
	private void addPoem(InputStream stream) throws IOException {
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
			Random random = new Random(HIDDEN_WORDS_SEED);
			String line;
			while ((line = reader.readLine()) != null) {
				line = line.replace("PLAYERNAME", mc.getSession().getUsername());
				int position;
				while ((position = line.indexOf(HIDDEN_WORD)) >= 0) {
					line = line.substring(0, position) + EnumChatFormatting.WHITE + EnumChatFormatting.OBFUSCATED
							+ "XXXXXXXX".substring(0, random.nextInt(4) + 3) + line.substring(position + HIDDEN_WORD.length());
				}
				lines.addAll(fontRendererObj.listFormattedStringToWidth(line, TEXT_WIDTH));
				lines.add("");
			}
		}
		for (int i = 0; i < 8; i++) {
			lines.add("");
		}
	}

	private void addCredits(InputStream stream) throws IOException {
		try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
			for (JsonElement sectionElement : new JsonParser().parse(reader).getAsJsonArray()) {
				JsonObject section = sectionElement.getAsJsonObject();
				addCentered(HEADING_LINE);
				addCentered(EnumChatFormatting.YELLOW + section.get("section").getAsString());
				addCentered(HEADING_LINE);
				addSpace();
				for (JsonElement disciplineElement : section.getAsJsonArray("disciplines")) {
					JsonObject discipline = disciplineElement.getAsJsonObject();
					String name = discipline.get("discipline").getAsString();
					if (!name.isEmpty()) {
						addCentered(EnumChatFormatting.YELLOW + name);
						addSpace();
					}
					for (JsonElement titleElement : discipline.getAsJsonArray("titles")) {
						JsonObject title = titleElement.getAsJsonObject();
						lines.add(EnumChatFormatting.GRAY + title.get("title").getAsString());
						for (JsonElement person : title.getAsJsonArray("names")) {
							lines.add(NAME_PREFIX + EnumChatFormatting.WHITE + person.getAsString());
						}
						addSpace();
					}
				}
			}
		}
	}

	private void addCentered(String line) {
		centeredLines.add(lines.size());
		lines.add(line);
	}

	private void addSpace() {
		lines.add("");
		lines.add("");
	}

	private void close() {
		if (hasPoem && mc.thePlayer != null) {
			mc.thePlayer.sendQueue.addToSendQueue(new C16PacketClientStatus(C16PacketClientStatus.EnumState.PERFORM_RESPAWN));
		}
		mc.displayGuiScreen(parent);
	}

	@Override
	public void updateScreen() {
		if (mc.isGamePaused()) {
			mc.mcMusicTicker.update();
			mc.getSoundHandler().update();
		}
		if (scroll > lines.size() * LINE_HEIGHT + height * 2 + 24) {
			close();
		}
	}

	@Override
	protected void keyTyped(char character, int key) {
		if (key == Keyboard.KEY_ESCAPE) {
			close();
		}
	}

	/**
	 * The space key makes it faster, even more with the control keys, and the up arrow makes it go back.
	 */
	private float getSpeed() {
		float speed = hasPoem ? POEM_SPEED : CREDITS_SPEED;
		if (Keyboard.isKeyDown(Keyboard.KEY_SPACE)) {
			int controls = (Keyboard.isKeyDown(Keyboard.KEY_LCONTROL) ? 1 : 0) + (Keyboard.isKeyDown(Keyboard.KEY_RCONTROL) ? 1 : 0);
			speed *= FASTER + controls * FASTER_WITH_CONTROL;
		}
		return Keyboard.isKeyDown(Keyboard.KEY_UP) ? -speed : speed;
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		long time = Minecraft.getSystemTime();
		scroll = Math.max(0F, scroll + (time - lastTime) / MILLISECONDS_PER_TICK * getSpeed());
		lastTime = time;
		if (hasPoem) {
			EndPortalEffect.drawScreen(width, height);
		} else {
			MenuBackground.drawScrolled(width, height, scroll * 0.5F);
		}
		drawVignette();

		int left = width / 2 - TEXT_WIDTH / 2;
		int logoTop = height + 50;
		GL11.glPushMatrix();
		GL11.glTranslatef(0F, -scroll, 0F);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		TitleLogo.draw(width, logoTop);
		int y = logoTop + LOGO_SPACE;
		for (int i = 0; i < lines.size(); i++) {
			if (i == lines.size() - 1) {
				//The last line stays in the middle of the screen
				float distance = y - scroll - (height / 2F - 6F);
				if (distance < 0F) {
					GL11.glTranslatef(0F, -distance, 0F);
				}
			}
			if (y - scroll + LINE_HEIGHT + 8 > 0F && y - scroll < height) {
				String line = lines.get(i);
				int x = centeredLines.contains(i) ? width / 2 - fontRendererObj.getStringWidth(line) / 2 : left;
				fontRendererObj.drawStringWithShadow(line, x, y, 0xFFFFFF);
			}
			y += LINE_HEIGHT;
		}
		GL11.glPopMatrix();
		GL11.glColor4f(1F, 1F, 1F, 1F);
	}

	private void drawVignette() {
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_ZERO, GL11.GL_ONE_MINUS_SRC_COLOR);
		GL11.glDisable(GL11.GL_ALPHA_TEST);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		GuiSprites.bind(VIGNETTE);
		func_152125_a/*drawScaledCustomSizeModalRect*/(0, 0, 0F, 0F, 1, 1, width, height, 1F, 1F);
		GL11.glEnable(GL11.GL_ALPHA_TEST);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
	}

	@Override
	public boolean doesGuiPauseGame() {
		return !hasPoem;
	}
}
