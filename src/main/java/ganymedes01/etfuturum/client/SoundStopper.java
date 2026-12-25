package ganymedes01.etfuturum.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.SoundEventAccessorComposite;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;

public class SoundStopper {

	private SoundStopper() {
	}

	/**
	 * @param category Empty for all
	 * @param name     Empty for all
	 */
	public static void stop(String category, String name) {
		SoundHandler handler = Minecraft.getMinecraft().getSoundHandler();
		ResourceLocation wanted = name.isEmpty() ? null : new ResourceLocation(name);
		for (Object playing : new ArrayList<Object>(handler.sndManager.playingSounds.values())) {
			ISound sound = (ISound) playing;
			ResourceLocation location = sound.getPositionedSoundLocation();
			SoundEventAccessorComposite accessor = handler.getSound(location);
			if ((wanted == null || wanted.equals(location)) && (category.isEmpty() || accessor != null && accessor.getSoundCategory().getCategoryName().equals(category))) {
				handler.stopSound(sound);
			}
		}
	}
}
