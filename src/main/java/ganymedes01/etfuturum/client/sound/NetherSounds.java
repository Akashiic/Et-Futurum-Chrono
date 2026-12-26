package ganymedes01.etfuturum.client.sound;

import ganymedes01.etfuturum.client.NetherAmbience;
import ganymedes01.etfuturum.compat.CompatDynamicSurroundings;
import ganymedes01.etfuturum.core.utils.RandomXoshiro256StarStar;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

/**
 * What the biomes of the Nether sound like: a loop, short sounds now and then, and scary ones after a while in the dark.
 */
public class NetherSounds {

	private static final double ADDITION_CHANCE = 0.0111D;
	private static final int MOOD_TICKS = 6000;
	private static final int MOOD_RANGE = 8;
	private static final double MOOD_OFFSET = 2;
	private static final double EYE_HEIGHT = 1.62D;
	/**
	 * How often to look for loops that were stopped, for example by reloading the sounds or turning the volume down.
	 */
	private static final int CHECK_TICKS = 100;

	private final Random rand = new RandomXoshiro256StarStar();
	private final Map<NetherAmbience, AmbienceLoop> loops = new EnumMap<>(NetherAmbience.class);
	private World world;
	private NetherAmbience current;
	private float moodiness;
	private int ticks;

	public void tick(Minecraft mc, World newWorld, EntityPlayer player) {
		if (newWorld != world) {
			//Vanilla stops all sounds then
			reset();
			world = newWorld;
		}
		int x = MathHelper.floor_double(player.posX);
		int z = MathHelper.floor_double(player.posZ);
		if (world.getChunkFromBlockCoords(x, z).isEmpty()) {
			return; //Its biome is not known yet
		}
		NetherAmbience ambience = NetherAmbience.of(world.getBiomeGenForCoords(x, z));
		if (ticks++ % CHECK_TICKS == 0) {
			CompatDynamicSurroundings.silenceNether();
			loops.values().removeIf(loop -> !mc.getSoundHandler().isSoundPlaying(loop));
		}
		tickLoops(mc.getSoundHandler(), ambience);
		if (rand.nextDouble() < ADDITION_CHANCE) {
			mc.getSoundHandler().playSound(new AmbienceAdditionSound(getSound(ambience, "additions").toString()));
		}
		tickMood(mc.getSoundHandler(), ambience, player);
	}

	public void reset() {
		loops.values().forEach(AmbienceLoop::fadeOut);
		loops.clear();
		world = null;
		current = null;
		moodiness = 0;
		ticks = 0;
	}

	private static ResourceLocation getSound(NetherAmbience ambience, String type) {
		return new ResourceLocation(Reference.MCAssetVer + ":ambient." + ambience.name + "." + type);
	}

	private void tickLoops(SoundHandler sounds, NetherAmbience ambience) {
		loops.values().removeIf(AmbienceLoop::isDonePlaying);
		boolean check = ticks % CHECK_TICKS == 1;
		if (ambience == current && !check) {
			return;
		}
		current = ambience;
		loops.values().forEach(AmbienceLoop::fadeOut);
		AmbienceLoop loop = loops.get(ambience);
		if (loop == null) {
			ResourceLocation name = getSound(ambience, "loop");
			if (sounds.getSound(name) == null) {
				return; //It could not be downloaded
			}
			loop = new AmbienceLoop(name);
			loops.put(ambience, loop);
			sounds.playSound(loop);
		}
		loop.fadeIn();
	}

	/**
	 * Looks at a random block nearby each tick. The more of them are dark, the sooner the next sound comes from the direction of one.
	 */
	private void tickMood(SoundHandler sounds, NetherAmbience ambience, EntityPlayer player) {
		double eyeY = player.boundingBox.minY + EYE_HEIGHT;
		int x = MathHelper.floor_double(player.posX) + rand.nextInt(MOOD_RANGE * 2 + 1) - MOOD_RANGE;
		int y = MathHelper.floor_double(eyeY) + rand.nextInt(MOOD_RANGE * 2 + 1) - MOOD_RANGE;
		int z = MathHelper.floor_double(player.posZ) + rand.nextInt(MOOD_RANGE * 2 + 1) - MOOD_RANGE;
		moodiness = Math.max(moodiness - (float) (world.getSavedLightValue(EnumSkyBlock.Block, x, y, z) - 1) / MOOD_TICKS, 0);
		if (moodiness < 1) {
			return;
		}
		moodiness = 0;
		double directionX = x + 0.5D - player.posX;
		double directionY = y + 0.5D - eyeY;
		double directionZ = z + 0.5D - player.posZ;
		double distance = Math.sqrt(directionX * directionX + directionY * directionY + directionZ * directionZ);
		double scale = distance == 0 ? 0 : (distance + MOOD_OFFSET) / distance;
		sounds.playSound(new PositionedSoundRecord(getSound(ambience, "mood"), 1, 1,
				(float) (player.posX + directionX * scale), (float) (eyeY + directionY * scale), (float) (player.posZ + directionZ * scale)));
	}
}
