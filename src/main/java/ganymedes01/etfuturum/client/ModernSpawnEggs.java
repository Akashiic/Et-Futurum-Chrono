package ganymedes01.etfuturum.client;

import com.google.common.collect.ImmutableMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.entity.EntityList;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.IOUtils;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Icons of the spawn eggs. In newer versions each mob has its own egg texture, instead of all of them sharing one that is tinted. The
 * eggs of mobs which are not here (such as the ones of other mods) keep the old look.
 */
public final class ModernSpawnEggs {

	private static final String TEXTURE_SUFFIX = "_spawn_egg";

	/** Name of each mob in {@link EntityList}, and in the texture of its egg. */
	private static final Map<String, String> TEXTURES = ImmutableMap.<String, String>builder()
			.put("Bat", "bat")
			.put("Blaze", "blaze")
			.put("CaveSpider", "cave_spider")
			.put("Chicken", "chicken")
			.put("Cow", "cow")
			.put("Creeper", "creeper")
			.put("Enderman", "enderman")
			.put("EntityHorse", "horse")
			.put("Ghast", "ghast")
			.put("LavaSlime", "magma_cube")
			.put("MushroomCow", "mooshroom")
			.put("Ozelot", "ocelot")
			.put("Pig", "pig")
			.put("PigZombie", "zombified_piglin")
			.put("Sheep", "sheep")
			.put("Silverfish", "silverfish")
			.put("Skeleton", "skeleton")
			.put("Slime", "slime")
			.put("Spider", "spider")
			.put("Squid", "squid")
			.put("Villager", "villager")
			.put("Witch", "witch")
			.put("Wolf", "wolf")
			.put("Zombie", "zombie")
			.put("etfuturum.bee", "bee")
			.put("etfuturum.endermite", "endermite")
			.put("etfuturum.fox", "fox")
			.put("etfuturum.husk", "husk")
			.put("etfuturum.vindicator", "vindicator")
			.put("etfuturum.pillager", "pillager")
			.put("etfuturum.ravager", "ravager")
			.put("etfuturum.phantom", "phantom")
			.put("etfuturum.warden", "warden")
			.put("etfuturum.breeze", "breeze")
			.put("etfuturum.bogged", "bogged")
			.put("etfuturum.parched", "parched")
			.put("etfuturum.drowned", "drowned")
			.put("etfuturum.frostbite", "frostbite")
			.put("etfuturum.sulfur_cube", "sulfur_cube")
			.put("etfuturum.guardian", "guardian")
			.put("etfuturum.elder_guardian", "elder_guardian")
			.put("etfuturum.goat", "goat")
			.put("etfuturum.panda", "panda")
			.put("etfuturum.parrot", "parrot")
			.put("etfuturum.cat", "cat")
			.put("etfuturum.llama", "llama")
			.put("etfuturum.camel", "camel")
			.put("etfuturum.camel_husk", "camel_husk")
			.put("etfuturum.trader_llama", "trader_llama")
			.put("etfuturum.wandering_trader", "wandering_trader")
			.put("etfuturum.polar_bear", "polar_bear")
			.put("etfuturum.rabbit", "rabbit")
			.put("etfuturum.shulker", "shulker")
			.put("etfuturum.allay", "allay")
			.put("etfuturum.copper_golem", "copper_golem")
			.put("etfuturum.armadillo", "armadillo")
			.put("etfuturum.sniffer", "sniffer")
			.put("etfuturum.happy_ghast", "happy_ghast")
			.put("etfuturum.creaking", "creaking")
			.put("etfuturum.stray", "stray")
			.put("etfuturum.strider", "strider")
			.put("etfuturum.hoglin", "hoglin")
			.put("etfuturum.zoglin", "zoglin")
			.put("etfuturum.piglin", "piglin")
			.put("etfuturum.piglin_brute", "piglin_brute")
			.put("etfuturum.frog", "frog")
			.put("etfuturum.tadpole", "tadpole")
			.put("etfuturum.cod", "cod")
			.put("etfuturum.salmon", "salmon")
			.put("etfuturum.tropical_fish", "tropical_fish")
			.put("etfuturum.pufferfish", "pufferfish")
			.put("etfuturum.glow_squid", "glow_squid")
			.put("etfuturum.dolphin", "dolphin")
			.put("etfuturum.nautilus", "nautilus")
			.put("etfuturum.zombie_nautilus", "zombie_nautilus")
			.put("etfuturum.axolotl", "axolotl")
			.put("etfuturum.turtle", "turtle")
			.put("etfuturum.vex", "vex")
			.put("etfuturum.evoker", "evoker")
			.put("etfuturum.villager_zombie", "zombie_villager")
			.build();

	private static final Map<String, IIcon> ICONS = new HashMap<>();

	private ModernSpawnEggs() {
	}

	public static void registerIcons(IIconRegister register) {
		ICONS.clear();
		IResourceManager resources = Minecraft.getMinecraft().getResourceManager();
		if (isOldEggReplaced(resources)) {
			return;
		}
		for (Map.Entry<String, String> entry : TEXTURES.entrySet()) {
			String texture = entry.getValue() + TEXTURE_SUFFIX;
			//They are missing when the newer textures could not be downloaded
			if (exists(resources, texture)) {
				ICONS.put(entry.getKey(), register.registerIcon(texture));
			}
		}
	}

	/**
	 * @return The name that the mob of an egg with this damage value has in newer versions, or null if it is not one of them
	 */
	public static String getMob(int damage) {
		return TEXTURES.get(EntityList.getStringFromID(damage));
	}

	/**
	 * Returns the icon of the egg with this damage value, or null if it has to look like in 1.7.10.
	 */
	public static IIcon getIcon(int damage) {
		return ICONS.isEmpty() ? null : ICONS.get(EntityList.getStringFromID(damage));
	}

	/**
	 * Resource packs made for 1.7.10 only have the shared texture. If one of them changes it, its eggs are kept.
	 */
	private static boolean isOldEggReplaced(IResourceManager resources) {
		ResourceLocation oldEgg = new ResourceLocation("textures/items/spawn_egg.png");
		try (InputStream used = resources.getResource(oldEgg).getInputStream(); InputStream vanilla = ModernBlockTexturesResourcePack.openVanilla(oldEgg)) {
			return !IOUtils.contentEquals(used, vanilla);
		} catch (IOException e) {
			return false;
		}
	}

	private static boolean exists(IResourceManager resources, String texture) {
		try {
			resources.getResource(new ResourceLocation("textures/items/" + texture + ".png")).getInputStream().close();
			return true;
		} catch (IOException e) {
			return false;
		}
	}
}
