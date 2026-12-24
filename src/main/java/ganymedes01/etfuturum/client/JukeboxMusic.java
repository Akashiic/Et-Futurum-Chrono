package ganymedes01.etfuturum.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.SoundCategory;
import net.minecraft.init.Blocks;
import net.minecraft.util.ChunkCoordinates;

import java.util.Map;

/**
 * Finds out where a record is playing. Only for the client.
 */
public class JukeboxMusic {

	private JukeboxMusic() {
	}

	@SuppressWarnings("unchecked")
	public static boolean isPlayingNear(double x, double y, double z, double range) {
		Minecraft mc = Minecraft.getMinecraft();
		Map<ChunkCoordinates, ISound> records = mc.renderGlobal.mapSoundPositions;
		for (Map.Entry<ChunkCoordinates, ISound> record : records.entrySet()) {
			ChunkCoordinates position = record.getKey();
			double distanceX = position.posX + 0.5D - x;
			double distanceY = position.posY + 0.5D - y;
			double distanceZ = position.posZ + 0.5D - z;
			if (distanceX * distanceX + distanceY * distanceY + distanceZ * distanceZ < range * range && mc.theWorld.getBlock(position.posX, position.posY, position.posZ) == Blocks.jukebox
					&& (isMuted(mc) || mc.getSoundHandler().isSoundPlaying(record.getValue()))) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Sounds that can't be heard are never played, so nobody knows when they end.
	 */
	private static boolean isMuted(Minecraft mc) {
		return mc.gameSettings.getSoundLevel(SoundCategory.MASTER) <= 0 || mc.gameSettings.getSoundLevel(SoundCategory.RECORDS) <= 0;
	}
}
