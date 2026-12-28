package ganymedes01.etfuturum.client.skins;

import com.mojang.authlib.GameProfile;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * How players without a skin look in newer versions: one of nine persons, with slim or wide arms.
 */
@SideOnly(Side.CLIENT)
public final class DefaultSkins {

	static final String[] NAMES = {"alex", "ari", "efe", "kai", "makena", "noor", "steve", "sunny", "zuri"};
	private static final UUID NOBODY = new UUID(0, 0);
	private static final ResourceLocation[] FULL = new ResourceLocation[NAMES.length * 2];
	private static final ResourceLocation[] CLASSIC = new ResourceLocation[NAMES.length];

	static {
		//See mob_textures.txt
		for (int i = 0; i < FULL.length; i++) {
			FULL[i] = getFull(i < NAMES.length, NAMES[i % NAMES.length]);
		}
		for (int i = 0; i < CLASSIC.length; i++) {
			CLASSIC[i] = new ResourceLocation("textures/entity/player_" + NAMES[i] + ".png");
		}
	}

	private DefaultSkins() {
	}

	private static int getIndex(@Nullable UUID player) {
		return Math.floorMod((player == null ? NOBODY : player).hashCode(), FULL.length);
	}

	public static boolean isSlim(@Nullable UUID player) {
		return getIndex(player) < NAMES.length;
	}

	/**
	 * @return The texture with all layers, for {@link ganymedes01.etfuturum.client.model.ModelPlayer}
	 */
	public static ResourceLocation getFull(@Nullable UUID player) {
		return FULL[getIndex(player)];
	}

	static ResourceLocation getFull(boolean slim, String name) {
		return new ResourceLocation("textures/entity/mannequin_" + (slim ? "slim_" : "wide_") + name + ".png");
	}

	/**
	 * @return The part of the texture that the model of 1.7.10 uses. It has no slim arms, so the person has wide ones.
	 */
	public static ResourceLocation getClassic(@Nullable UUID player) {
		return CLASSIC[getIndex(player) % NAMES.length];
	}

	/**
	 * @return The id, or the one that a player with this name has without the servers of Mojang
	 */
	@Nullable
	public static UUID getId(@Nullable UUID id, @Nullable String name) {
		return id != null || name == null ? id : UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8));
	}

	@Nullable
	public static UUID getId(GameProfile profile) {
		return getId(profile.getId(), profile.getName());
	}
}
