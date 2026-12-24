package ganymedes01.etfuturum.client.sound;

import ganymedes01.etfuturum.entities.EntityAbstractNautilus;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

/**
 * What a player hears under water on a nautilus, louder when it is faster.
 */
public class NautilusRidingSound extends MovingSound {

	/** Sounds that start without any volume are never played. */
	private static final float MIN_VOLUME = 0.001F;
	private static final double LOUDNESS = 5;

	private final EntityAbstractNautilus nautilus;

	public NautilusRidingSound(EntityAbstractNautilus nautilus, String sound) {
		super(new ResourceLocation(sound));
		this.nautilus = nautilus;
		repeat = true;
		follow();
	}

	private void follow() {
		double x = nautilus.posX - nautilus.prevPosX;
		double y = nautilus.posY - nautilus.prevPosY;
		double z = nautilus.posZ - nautilus.prevPosZ;
		double speed = Math.sqrt(x * x + y * y + z * z);
		boolean isAudible = speed >= 0.01D && Minecraft.getMinecraft().thePlayer.isInsideOfMaterial(Material.water);
		volume = isAudible ? (float) Math.min(speed * LOUDNESS, 1) : MIN_VOLUME;
		xPosF = (float) nautilus.posX;
		yPosF = (float) nautilus.posY;
		zPosF = (float) nautilus.posZ;
	}

	@Override
	public void update() {
		Entity player = Minecraft.getMinecraft().thePlayer;
		if (nautilus.isDead || player == null || player.ridingEntity != nautilus) {
			donePlaying = true;
		} else {
			follow();
		}
	}
}
