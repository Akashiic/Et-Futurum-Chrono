package ganymedes01.etfuturum.mixins.early.sounds.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import java.io.InputStream;

/**
 * AssetDirector's resource pack keeps what it found out about the last file it was asked for in a field that all threads share. The sound engine
 * opens long sounds in a thread of its own: if the game asks for another file in the same moment, one gets the answer of the other. A sound is
 * missing then, and with a sound missing in the wrong moment the sound engine never ends, and the game waits for it forever.
 */
@Pseudo
@Mixin(targets = "makamys.mclib.ext.assetdirector.mc.MultiVersionDefaultResourcePack", remap = false)
public class MixinMultiVersionDefaultResourcePack {

	@WrapMethod(method = {"func_110590_a"/*getInputStream*/, "getInputStream"}, require = 1)
	private InputStream openOneAtATime(ResourceLocation location, Operation<InputStream> original) {
		synchronized (this) {
			return original.call(location);
		}
	}

	@WrapMethod(method = {"func_110589_b"/*resourceExists*/, "resourceExists"}, require = 1)
	private boolean lookOneAtATime(ResourceLocation location, Operation<Boolean> original) {
		synchronized (this) {
			return original.call(location);
		}
	}
}
