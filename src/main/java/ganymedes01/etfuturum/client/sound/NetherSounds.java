package ganymedes01.etfuturum.client.sound;

import ganymedes01.etfuturum.client.NetherAmbience;
import ganymedes01.etfuturum.compat.CompatDynamicSurroundings;
import ganymedes01.etfuturum.core.utils.RandomXoshiro256StarStar;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

/**
 * What the biomes of the Nether sound like: a loop, short sounds now and then, and scary ones after a while in the dark.
 */
public class NetherSounds {

	private static final double ADDITION_CHANCE = 0.0111D;
	/**
	 * How often to look for loops that were stopped, for example by reloading the sounds or turning the volume down.
	 */
	private static final int CHECK_TICKS = 100;

	private final Random rand = new RandomXoshiro256StarStar();
	private final MoodSounds mood = new MoodSounds(false);
	private final Map<NetherAmbience, AmbienceLoop> loops = new EnumMap<>(NetherAmbience.class);
	private World world;
	private NetherAmbience current;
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
		mood.tick(mc.getSoundHandler(), world, player, getSound(ambience, "mood"));
	}

	public void reset() {
		loops.values().forEach(AmbienceLoop::fadeOut);
		loops.clear();
		world = null;
		current = null;
		mood.reset();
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
}
