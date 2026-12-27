package ganymedes01.etfuturum.mixins.early.maps.client;

import ganymedes01.etfuturum.ducks.IExplorationMap;
import ganymedes01.etfuturum.world.map.MapMark;
import ganymedes01.etfuturum.world.map.MapTarget;
import net.minecraft.world.storage.MapData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Reads what the server sends for exploration maps.
 */
@Mixin(MapData.class)
public abstract class MixinMapData {

	@Inject(method = "updateMPMapData", at = @At("HEAD"), cancellable = true)
	private void readMarks(byte[] data, CallbackInfo ci) {
		if (data[0] != MapMark.DATA_KIND) {
			return;
		}
		List<MapMark> marks = ((IExplorationMap) this).etfuturum$getMarks();
		marks.clear();
		for (int i = 1; i + MapMark.BYTES <= data.length; i += MapMark.BYTES) {
			MapTarget target = MapTarget.byId(data[i]);
			if (target != null) {
				marks.add(new MapMark(target, data[i + 1], data[i + 2], data[i + 3]));
			}
		}
		ci.cancel();
	}
}
