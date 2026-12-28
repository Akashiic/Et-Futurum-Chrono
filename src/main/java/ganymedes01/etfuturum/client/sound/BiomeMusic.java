package ganymedes01.etfuturum.client.sound;

import ganymedes01.etfuturum.client.options.ModernOption;
import ganymedes01.etfuturum.client.DragonFightStatus;
import ganymedes01.etfuturum.client.EndAmbience;
import ganymedes01.etfuturum.client.NetherAmbience;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.world.overworld.biome.OverworldBiome;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.MusicTicker.MusicType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Picks the music that plays in the world from where the player is.
 */
public class BiomeMusic {

	private static final int MIN_DELAY = 12000;
	private static final int MAX_DELAY = 24000;
	private static final int FREQUENT_DELAY = 12000;
	private static final int CONSTANT_DELAY = 100;

	private static final ResourceLocation UNDERWATER = overworld("music.under_water");
	/**
	 * Part of the name of a biome, in lower case and without spaces, and the end of the name of its event. The first one that fits is used.
	 */
	private static final Map<String, String> EVENTS_BY_NAME = new LinkedHashMap<>();
	private static final Map<BiomeGenBase, ResourceLocation> CACHE = new HashMap<>();

	static {
		EVENTS_BY_NAME.put("lushcave", "lush_caves");
		EVENTS_BY_NAME.put("dripstonecave", "dripstone_caves");
		EVENTS_BY_NAME.put("deepdark", "deep_dark");
		EVENTS_BY_NAME.put("sulfurcave", "sulfur_caves");
		EVENTS_BY_NAME.put("icecave", "sulfur_caves");
		EVENTS_BY_NAME.put("cherrygrove", "cherry_grove");
		EVENTS_BY_NAME.put("snowyslopes", "snowy_slopes");
		EVENTS_BY_NAME.put("jaggedpeaks", "jagged_peaks");
		EVENTS_BY_NAME.put("frozenpeaks", "frozen_peaks");
		EVENTS_BY_NAME.put("stonypeaks", "stony_peaks");
		EVENTS_BY_NAME.put("bamboojungle", "bamboo_jungle");
		EVENTS_BY_NAME.put("sparsejungle", "sparse_jungle");
		EVENTS_BY_NAME.put("jungleedge", "sparse_jungle");
		EVENTS_BY_NAME.put("jungle", "jungle");
		EVENTS_BY_NAME.put("flowerforest", "flower_forest");
		EVENTS_BY_NAME.put("mesa", "badlands");
		EVENTS_BY_NAME.put("badlands", "badlands");
		EVENTS_BY_NAME.put("megataiga", "old_growth_taiga");
		EVENTS_BY_NAME.put("megaspruce", "old_growth_taiga");
		EVENTS_BY_NAME.put("oldgrowthpine", "old_growth_taiga");
		EVENTS_BY_NAME.put("oldgrowthspruce", "old_growth_taiga");
		EVENTS_BY_NAME.put("mangrove", "swamp");
		EVENTS_BY_NAME.put("swamp", "swamp");
		EVENTS_BY_NAME.put("meadow", "meadow");
		EVENTS_BY_NAME.put("grove", "grove");
		EVENTS_BY_NAME.put("desert", "desert");
		EVENTS_BY_NAME.put("forest", "forest");
	}

	private static ResourceLocation overworld(String event) {
		return new ResourceLocation(Reference.MOD_ID, event);
	}

	/**
	 * Vanilla plays the music of the fight whenever there is the bar of any boss in the End.
	 */
	public static MusicType getType(MusicType type) {
		EntityPlayer player = Minecraft.getMinecraft().thePlayer;
		if (type != MusicType.END && type != MusicType.END_BOSS || player == null || !EndAmbience.isEnd(player.worldObj)) {
			return type;
		}
		return DragonFightStatus.INSTANCE.isActive() ? MusicType.END_BOSS : MusicType.END;
	}

	/**
	 * @return the event if it is always the same one, otherwise that of vanilla. It is what has to be playing, or else the current track stops.
	 */
	public static ResourceLocation getFixedMusic(MusicType type) {
		String event = switch (type) {
			case END -> "music.end";
			case END_BOSS -> "music.dragon";
			case CREDITS -> "music.credits";
			default -> null;
		};
		if (event != null) {
			ResourceLocation music = new ResourceLocation(Reference.MCAssetVer, event);
			if (Minecraft.getMinecraft().getSoundHandler().getSound(music) != null) { //Null if it could not be downloaded
				return music;
			}
		}
		return type.getMusicTickerLocation();
	}

	/**
	 * @return the event to play when the time for new music comes
	 */
	public static ResourceLocation getMusic(MusicType type) {
		EntityPlayer player = Minecraft.getMinecraft().thePlayer;
		if (player == null || !isWorldMusic(type)) {
			return getFixedMusic(type);
		}
		BiomeGenBase biome = player.worldObj.getBiomeGenForCoords(MathHelper.floor_double(player.posX), MathHelper.floor_double(player.posZ));
		if (type == MusicType.NETHER) {
			return getNetherMusic(biome);
		}
		if (player.isInsideOfMaterial(Material.water) && isOceanOrRiver(biome)) {
			return UNDERWATER;
		}
		if (type == MusicType.CREATIVE) {
			return type.getMusicTickerLocation();
		}
		return CACHE.computeIfAbsent(biome, BiomeMusic::getOverworldMusic);
	}

	/**
	 * @return if the player is in a biome that has no music at all
	 */
	public static boolean isPlayerInSilence() {
		EntityPlayer player = Minecraft.getMinecraft().thePlayer;
		return player != null && player.worldObj.getBiomeGenForCoords(MathHelper.floor_double(player.posX), MathHelper.floor_double(player.posZ)) instanceof OverworldBiome biome
				&& biome.name.equals("pale_garden");
	}

	private static ResourceLocation getOverworldMusic(BiomeGenBase biome) {
		String name = String.valueOf(biome.biomeName).toLowerCase(Locale.ROOT).replaceAll("[^a-z]", "");
		for (Map.Entry<String, String> entry : EVENTS_BY_NAME.entrySet()) {
			if (name.contains(entry.getKey())) {
				return overworld("music.overworld." + entry.getValue());
			}
		}
		return MusicType.GAME.getMusicTickerLocation();
	}

	public static ResourceLocation getNetherMusic(BiomeGenBase biome) {
		return new ResourceLocation(Reference.MCAssetVer + ":music.nether." + NetherAmbience.of(biome).name);
	}

	private static boolean isOceanOrRiver(BiomeGenBase biome) {
		return BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.OCEAN) || BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.RIVER);
	}

	/**
	 * Going to another biome lets the current track finish.
	 */
	public static boolean canKeepPlaying(MusicType type, ISound current) {
		return isWorldMusic(type) && isWorldTrack(current);
	}

	/**
	 * @return if it is one of the tracks that depend on where the player is
	 */
	public static boolean isWorldTrack(ISound current) {
		ResourceLocation playing = current.getPositionedSoundLocation();
		return playing.equals(MusicType.GAME.getMusicTickerLocation()) || playing.equals(MusicType.CREATIVE.getMusicTickerLocation())
				|| playing.equals(UNDERWATER) || playing.getResourcePath().startsWith("music.overworld.") || playing.getResourcePath().startsWith("music.nether.");
	}

	/**
	 * Vanilla never plays the credits if there was other music before.
	 */
	public static int getMinDelay(MusicType type, int original) {
		return type == MusicType.CREDITS ? 0 : limitDelay(isWorldMusic(type) ? MIN_DELAY : original);
	}

	public static int getMaxDelay(MusicType type, int original) {
		return type == MusicType.CREDITS ? 0 : limitDelay(isWorldMusic(type) ? MAX_DELAY : original);
	}

	/**
	 * How long the wait for new music can be, depending on how often the player wants it.
	 */
	public static int limitDelay(int delay) {
		return switch (ModernOption.MUSIC_FREQUENCY.get()) {
			case 1 -> Math.min(delay, FREQUENT_DELAY);
			case 2 -> CONSTANT_DELAY;
			default -> delay;
		};
	}

	/**
	 * @return if the music depends on where the player is
	 */
	public static boolean isWorldMusic(MusicType type) {
		return type == MusicType.GAME || type == MusicType.CREATIVE || type == MusicType.NETHER;
	}
}
