package ganymedes01.etfuturum.client.sound;

import com.google.common.collect.ImmutableMap;
import ganymedes01.etfuturum.client.gui.toast.NowPlayingToast;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

/**
 * Knows which piece of music is playing.
 */
public final class CurrentMusic {

	private static final String FOLDER = "sounds/";
	/** The files of 1.7.10 have the same music as others of newer versions, but not the same names. */
	private static final Map<String, String> NAMES = ImmutableMap.<String, String>builder()
			.put("music.game.calm1", "music.game.minecraft")
			.put("music.game.calm2", "music.game.clark")
			.put("music.game.calm3", "music.game.sweden")
			.put("music.game.hal1", "music.game.subwoofer_lullaby")
			.put("music.game.hal2", "music.game.living_mice")
			.put("music.game.hal3", "music.game.haggstrom")
			.put("music.game.hal4", "music.game.danny")
			.put("music.game.nuance1", "music.game.key")
			.put("music.game.nuance2", "music.game.oxygene")
			.put("music.game.piano1", "music.game.dry_hands")
			.put("music.game.piano2", "music.game.wet_hands")
			.put("music.game.piano3", "music.game.mice_on_venus")
			.put("music.game.creative.creative1", "music.game.creative.biome_fest")
			.put("music.game.creative.creative2", "music.game.creative.blind_spots")
			.put("music.game.creative.creative3", "music.game.creative.haunt_muskie")
			.put("music.game.creative.creative4", "music.game.creative.aria_math")
			.put("music.game.creative.creative5", "music.game.creative.dreiton")
			.put("music.game.creative.creative6", "music.game.creative.taswell")
			.put("music.game.nether.nether1", "music.game.nether.concrete_halls")
			.put("music.game.nether.nether2", "music.game.nether.dead_voxel")
			.put("music.game.nether.nether3", "music.game.nether.warmth")
			.put("music.game.nether.nether4", "music.game.nether.ballad_of_the_cats")
			.put("music.game.end.credits", "music.game.end.alpha")
			.put("music.game.end.end", "music.game.end.the_end")
			.put("music.menu.menu1", "music.menu.mutation")
			.put("music.menu.menu2", "music.menu.moog_city_2")
			.put("music.menu.menu3", "music.menu.beginning_2")
			.put("music.menu.menu4", "music.menu.floating_trees")
			.build();

	private static ISound music;
	private static String name;

	private CurrentMusic() {
	}

	/**
	 * @param file Of any sound that has just started
	 */
	public static void onSoundStarted(ISound sound, ResourceLocation file) {
		String path = file.getResourcePath();
		if (path.startsWith(FOLDER + "music/")) {
			String key = StringUtils.removeEnd(path.substring(FOLDER.length()), ".ogg").replace('/', '.');
			music = sound;
			name = NAMES.getOrDefault(key, key);
			NowPlayingToast.show();
		}
	}

	/**
	 * @return What translates to its name, or null if there is no music
	 */
	public static String getName() {
		return music != null && Minecraft.getMinecraft().getSoundHandler().isSoundPlaying(music) ? name : null;
	}
}
