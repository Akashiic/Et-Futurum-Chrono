package ganymedes01.etfuturum.client.skins;

import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.entity.player.EntityPlayer;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Knows which skins are for the model with slim arms.
 */
public class PlayerModelManager {

	private static final Set<String> SLIM_SKINS = Collections.synchronizedSet(new HashSet<>());

	/**
	 * @param path The path of the resource location of the skin
	 */
	static void addSkin(String path, MinecraftProfileTexture texture) {
		if ("slim".equals(texture.getMetadata("model"))) {
			SLIM_SKINS.add(path);
		}
	}

	public static boolean isPlayerModelAlex(EntityPlayer player) {
		if (!(player instanceof AbstractClientPlayer))
			return false;

		AbstractClientPlayer clientPlayer = (AbstractClientPlayer) player;
		if (!clientPlayer.func_152123_o/*hasSkin*/())
			return ConfigFunctions.enableModernDefaultSkins && DefaultSkins.isSlim(player.getUniqueID());
		return SLIM_SKINS.contains(clientPlayer.getLocationSkin().getResourcePath());
	}
}
