package ganymedes01.etfuturum.client;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.client.particle.CustomParticles;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;

/**
 * The particles around those who were saved by a totem, and the totem that the player then sees.
 */
public final class TotemAnimation {

	public static final TotemAnimation INSTANCE = new TotemAnimation();

	private static final int PARTICLE_TIME = 30;
	private static final int PARTICLES = 16;
	private static final int ITEM_TIME = 40;
	private static final float ITEM_THICKNESS = 0.0625F;
	/** In front of everything else that is on the screen. */
	private static final float DEPTH = 400;

	private final Random rand = new Random();
	private final Map<Entity, Integer> emitters = new HashMap<>();
	private World world;
	private int itemTicks;
	private float offsetX;
	private float offsetY;

	private TotemAnimation() {
	}

	public void start(Entity entity) {
		entity.worldObj.playSound(entity.posX, entity.posY, entity.posZ, Reference.MCAssetVer + ":item.totem.use", 1, 1, false);
		emitters.put(entity, PARTICLE_TIME);
		if (entity == Minecraft.getMinecraft().thePlayer) {
			itemTicks = ITEM_TIME;
			offsetX = rand.nextFloat() * 2 - 1;
			offsetY = rand.nextFloat() * 2 - 1;
		}
	}

	@SubscribeEvent
	public void onTick(TickEvent.ClientTickEvent event) {
		Minecraft mc = Minecraft.getMinecraft();
		if (event.phase != TickEvent.Phase.END || mc.isGamePaused()) {
			return;
		}
		if (mc.theWorld != world) {
			world = mc.theWorld;
			emitters.keySet().removeIf(entity -> entity.worldObj != world);
		}
		if (world == null) {
			itemTicks = 0;
			return;
		}
		if (itemTicks > 0) {
			itemTicks--;
		}
		for (Iterator<Map.Entry<Entity, Integer>> iterator = emitters.entrySet().iterator(); iterator.hasNext(); ) {
			Map.Entry<Entity, Integer> emitter = iterator.next();
			spawnParticles(emitter.getKey());
			int time = emitter.getValue() - 1;
			if (time <= 0 || emitter.getKey().isDead) {
				iterator.remove();
			} else {
				emitter.setValue(time);
			}
		}
	}

	private void spawnParticles(Entity entity) {
		for (int i = 0; i < PARTICLES; i++) {
			double x = rand.nextFloat() * 2 - 1;
			double y = rand.nextFloat() * 2 - 1;
			double z = rand.nextFloat() * 2 - 1;
			if (x * x + y * y + z * z <= 1) {
				CustomParticles.spawnTotemParticle(world, entity.posX + entity.width * x / 4, entity.boundingBox.minY + entity.height * (0.5D + y / 4),
						entity.posZ + entity.width * z / 4, x, y + 0.2D, z);
			}
		}
	}

	@SubscribeEvent
	public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
		if (event.type != RenderGameOverlayEvent.ElementType.ALL || itemTicks <= 0) {
			return;
		}
		float progress = (ITEM_TIME - itemTicks + event.partialTicks) / ITEM_TIME;
		float square = progress * progress;
		float cube = progress * square;
		float turn = (10.25F * cube * square - 24.95F * square * square + 25.5F * cube - 13.8F * square + 4 * progress) * (float) Math.PI;
		float drift = MathHelper.abs(MathHelper.sin(turn * 2));
		float size = 50 + 175 * MathHelper.sin(turn);
		float swing = 6 * MathHelper.cos(progress * 8);

		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_LIGHTING_BIT);
		GL11.glPushMatrix();
		GL11.glEnable(GL11.GL_DEPTH_TEST);
		GL11.glDepthMask(true);
		GL11.glEnable(GL11.GL_ALPHA_TEST);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		RenderHelper.enableGUIStandardItemLighting();
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glTranslatef(event.resolution.getScaledWidth() * (0.5F + offsetX * drift / 4), event.resolution.getScaledHeight() * (0.5F + offsetY * drift / 4), DEPTH);
		GL11.glScalef(size, -size, size);
		GL11.glRotatef(900 * MathHelper.abs(MathHelper.sin(turn)), 0, 1, 0);
		GL11.glRotatef(swing, 1, 0, 0);
		GL11.glRotatef(swing, 0, 0, 1);
		GL11.glTranslatef(-0.5F, -0.5F, ITEM_THICKNESS / 2);
		Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.locationItemsTexture);
		IIcon icon = ModItems.TOTEM_OF_UNDYING.get().getIconFromDamage(0);
		ItemRenderer.renderItemIn2D(Tessellator.instance, icon.getMaxU(), icon.getMinV(), icon.getMinU(), icon.getMaxV(), icon.getIconWidth(), icon.getIconHeight(), ITEM_THICKNESS);
		RenderHelper.disableStandardItemLighting();
		GL11.glPopMatrix();
		GL11.glPopAttrib();
	}
}
