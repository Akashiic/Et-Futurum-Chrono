package ganymedes01.etfuturum.client.gui;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.world.raid.Raid;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.event.world.WorldEvent;
import org.lwjgl.opengl.GL11;

import java.util.Map;
import java.util.TreeMap;

/**
 * Shows how far raids are, below the bar of a boss.
 */
public final class RaidBars {

	public static final RaidBars INSTANCE = new RaidBars();

	private static final ResourceLocation[] LAYERS = {
			new ResourceLocation("textures/gui/boss_bar/red_background.png"),
			new ResourceLocation("textures/gui/boss_bar/notched_10_background.png"),
			new ResourceLocation("textures/gui/boss_bar/red_progress.png"),
			new ResourceLocation("textures/gui/boss_bar/notched_10_progress.png")
	};
	private static final int WIDTH = 182;
	private static final int HEIGHT = 5;
	private static final int DISTANCE = 19;
	private static final int TOP = 12;
	private static final int TEXT_HEIGHT = 9;
	private static final float ANIMATION_TIME = 100;

	private final Map<Integer, Bar> bars = new TreeMap<>();

	private RaidBars() {
	}

	public void update(int id, Raid.Status status, float progress, int raiders) {
		if (status == Raid.Status.STOPPED) {
			bars.remove(id);
			return;
		}
		Bar bar = bars.computeIfAbsent(id, key -> new Bar(progress));
		bar.oldProgress = bar.getProgress();
		bar.progress = progress;
		bar.changedAt = Minecraft.getSystemTime();
		bar.title = switch (status) {
			case VICTORY -> I18n.format("etfuturum.raid.victory");
			case LOSS -> I18n.format("etfuturum.raid.defeat");
			default -> raiders > 0 ? I18n.format("etfuturum.raid") + " - " + I18n.format("etfuturum.raid.raiders_remaining", raiders) : I18n.format("etfuturum.raid");
		};
	}

	@SubscribeEvent
	public void onUnload(WorldEvent.Unload event) {
		if (event.world.isRemote) {
			bars.clear();
		}
	}

	@SubscribeEvent
	public void onRender(RenderGameOverlayEvent.Pre event) {
		if (event.type != RenderGameOverlayEvent.ElementType.CHAT || bars.isEmpty()) {
			return;
		}
		Minecraft minecraft = Minecraft.getMinecraft();
		int x = event.resolution.getScaledWidth() / 2 - WIDTH / 2;
		int y = BossStatus.bossName != null && BossStatus.statusBarTime > 0 ? TOP + DISTANCE : TOP;
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		for (Bar bar : bars.values()) {
			int filled = MathHelper.ceiling_float_int(bar.getProgress() * WIDTH);
			GL11.glColor4f(1, 1, 1, 1);
			for (int i = 0; i < LAYERS.length; i++) {
				int width = i < 2 ? WIDTH : filled;
				if (width > 0) {
					minecraft.getTextureManager().bindTexture(LAYERS[i]);
					Gui.func_146110_a/*drawModalRectWithCustomSizedTexture*/(x, y, 0, 0, width, HEIGHT, WIDTH, HEIGHT);
				}
			}
			minecraft.fontRenderer.drawStringWithShadow(bar.title, x + (WIDTH - minecraft.fontRenderer.getStringWidth(bar.title)) / 2, y - TEXT_HEIGHT, 0xFFFFFF);
			y += DISTANCE;
			if (y >= event.resolution.getScaledHeight() / 3) {
				break;
			}
		}
		GL11.glPopAttrib();
		GL11.glColor4f(1, 1, 1, 1);
	}

	private static final class Bar {

		private String title = "";
		private float oldProgress;
		private float progress;
		private long changedAt;

		private Bar(float progress) {
			this.progress = progress;
		}

		private float getProgress() {
			float time = MathHelper.clamp_float((Minecraft.getSystemTime() - changedAt) / ANIMATION_TIME, 0, 1);
			return oldProgress + (progress - oldProgress) * time;
		}
	}
}
