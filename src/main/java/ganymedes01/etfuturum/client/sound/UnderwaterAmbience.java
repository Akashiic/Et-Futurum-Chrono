package ganymedes01.etfuturum.client.sound;

import ganymedes01.etfuturum.configuration.configs.ConfigSounds;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

/**
 * What the player hears while their head is underwater.
 */
public class UnderwaterAmbience {

	private static final String AMBIENT = Reference.MCAssetVer + ":ambient.underwater.";
	private static final float ULTRA_RARE_CHANCE = 0.0001F;
	private static final float RARE_CHANCE = 0.001F;
	private static final float ADDITION_CHANCE = 0.01F;

	/**
	 * How many bubbles the air bar has, and how much air it stands for.
	 */
	private static final int BUBBLES = 10;
	private static final int MAX_AIR = 300;

	private EntityPlayer lastPlayer;
	private boolean wasUnderwater;
	private int lastBubbles;
	private LoopingSound loop;
	private LoopingSound minecartLoop;

	public void tick(Minecraft mc, EntityPlayer player) {
		boolean underwater = player.isInsideOfMaterial(Material.water);
		if (player != lastPlayer) {
			//Neither going in nor out of the water when joining a world in it
			lastPlayer = player;
			wasUnderwater = underwater;
			lastBubbles = BUBBLES;
			loop = null;
			minecartLoop = null;
		}

		if (ConfigSounds.underwaterAmbience) {
			tickAmbience(mc, player, underwater);
		}
		if (ConfigSounds.interfaceSounds) {
			tickBubbles(player, underwater);
		}
		wasUnderwater = underwater;
	}

	private void tickAmbience(Minecraft mc, EntityPlayer player, boolean underwater) {
		if (underwater != wasUnderwater) {
			play(mc, underwater ? "enter" : "exit");
		}
		if (!underwater) {
			return;
		}
		if (loop == null || loop.isDonePlaying()) {
			loop = new Loop(player);
			mc.getSoundHandler().playSound(loop);
		}
		if (player.ridingEntity instanceof EntityMinecart minecart && (minecartLoop == null || minecartLoop.isDonePlaying())) {
			minecartLoop = new MinecartLoop(player, minecart);
			mc.getSoundHandler().playSound(minecartLoop);
		}

		float chance = player.worldObj.rand.nextFloat();
		if (chance < ULTRA_RARE_CHANCE) {
			play(mc, "loop.additions.ultra_rare");
		} else if (chance < RARE_CHANCE) {
			play(mc, "loop.additions.rare");
		} else if (chance < ADDITION_CHANCE) {
			play(mc, "loop.additions");
		}
	}

	private static void play(Minecraft mc, String sound) {
		mc.getSoundHandler().playSound(new AmbienceAdditionSound(AMBIENT + sound));
	}

	/**
	 * Each bubble of the air bar pops louder and higher than the one before it.
	 */
	private void tickBubbles(EntityPlayer player, boolean underwater) {
		int bubbles = underwater ? MathHelper.clamp_int(MathHelper.ceiling_double_int((player.getAir() - 2) * (double) BUBBLES / MAX_AIR), 0, BUBBLES) : BUBBLES;
		if (bubbles < lastBubbles && !player.capabilities.disableDamage) {
			int popped = BUBBLES - bubbles;
			float volume = 0.5F + 0.1F * Math.max(0, popped - 2);
			float pitch = 1.0F + 0.1F * Math.max(0, popped - 4);
			player.worldObj.playSound(player.posX, player.posY, player.posZ, Reference.MCAssetVer + ":ui.hud.bubble_pop", volume, pitch, false);
		}
		lastBubbles = bubbles;
	}

	private abstract static class LoopingSound extends MovingSound {

		protected final EntityPlayer player;

		private LoopingSound(EntityPlayer player, String sound) {
			super(new ResourceLocation(sound));
			this.player = player;
			repeat = true;
			field_147666_i = ISound.AttenuationType.NONE; // attenuationType
			field_147665_h = 0; // repeatDelay
			volume = 0.01F; //Sounds that start at 0 don't play
		}

		protected boolean isUnderwater() {
			return !player.isDead && player == Minecraft.getMinecraft().thePlayer && player.isInsideOfMaterial(Material.water);
		}
	}

	private static class Loop extends LoopingSound {

		private static final int FADE_TICKS = 40;

		private int fade;

		private Loop(EntityPlayer player) {
			super(player, AMBIENT + "loop");
		}

		@Override
		public void update() {
			fade = isUnderwater() ? Math.min(fade + 1, FADE_TICKS) : fade - 2;
			if (fade < 0) {
				donePlaying = true;
				return;
			}
			volume = Math.max(0.01F, (float) fade / FADE_TICKS);
		}
	}

	/**
	 * Plays along with the usual sound of being in a minecart.
	 */
	private static class MinecartLoop extends LoopingSound {

		private static final float MAX_VOLUME = 0.75F;

		private final EntityMinecart minecart;

		private MinecartLoop(EntityPlayer player, EntityMinecart minecart) {
			super(player, Reference.MCAssetVer + ":entity.minecart.inside.underwater");
			this.minecart = minecart;
		}

		@Override
		public void update() {
			if (minecart.isDead || player.ridingEntity != minecart || !isUnderwater()) {
				donePlaying = true;
				return;
			}
			float speed = MathHelper.sqrt_double(minecart.motionX * minecart.motionX + minecart.motionZ * minecart.motionZ);
			volume = Math.max(0.01F, Math.min(speed, 1.0F) * MAX_VOLUME);
		}
	}
}
