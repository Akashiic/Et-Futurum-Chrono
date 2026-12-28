package ganymedes01.etfuturum.client;

import ganymedes01.etfuturum.entities.ItemFrames;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;

import java.util.Random;

/**
 * Finds the texture of a compass that points to a place, relative to who looks at it.
 */
public final class CompassNeedle {

	public static final int FRAMES = 32;
	private static final Random RANDOM = new Random();
	private static final Wobble PLAYER = new Wobble();
	private static final Wobble SPIN = new Wobble();

	private CompassNeedle() {
	}

	/**
	 * @param target   In the dimension of the player, or null for a needle that spins
	 */
	public static int getFrame(ItemStack stack, ChunkCoordinates target) {
		Minecraft mc = Minecraft.getMinecraft();
		if (mc.theWorld == null || mc.renderViewEntity == null) {
			return FRAMES / 2;
		}
		long time = mc.theWorld.getTotalWorldTime();
		if (target == null) {
			SPIN.update(time, RANDOM.nextFloat());
			return toFrame(SPIN.rotation);
		}
		EntityItemFrame itemFrame = stack.getItemFrame();
		Entity viewer = itemFrame == null ? mc.renderViewEntity : itemFrame;
		float angle = (float) (Math.atan2(target.posZ + 0.5D - viewer.posZ, target.posX + 0.5D - viewer.posX) / (Math.PI * 2));
		if (itemFrame != null) {
			return toFrame(0.75F - ItemFrames.getVisualRotation(itemFrame) / 360F + angle);
		}
		PLAYER.update(time, 0.75F - viewer.rotationYaw / 360F);
		return toFrame(PLAYER.rotation + angle);
	}

	private static float wrap(float rotation) {
		return rotation - MathHelper.floor_float(rotation);
	}

	/**
	 * The needle points up in the texture of half a turn.
	 */
	private static int toFrame(float rotation) {
		return (Math.round(wrap(rotation) * FRAMES) + FRAMES / 2) % FRAMES;
	}

	private static class Wobble {

		private float rotation;
		private float speed;
		private long lastTick;

		private void update(long time, float target) {
			if (time != lastTick) {
				lastTick = time;
				speed = (speed + (wrap(target - rotation + 0.5F) - 0.5F) * 0.1F) * 0.8F;
				rotation = wrap(rotation + speed);
			}
		}
	}
}
