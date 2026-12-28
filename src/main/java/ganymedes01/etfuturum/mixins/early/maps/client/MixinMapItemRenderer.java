package ganymedes01.etfuturum.mixins.early.maps.client;

import ganymedes01.etfuturum.client.map.ExplorationMapRenderer;
import net.minecraft.client.gui.MapItemRenderer;
import net.minecraft.world.storage.MapData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MapItemRenderer.class)
public class MixinMapItemRenderer {

	@Inject(method = "func_148250_a", at = @At("RETURN"))
	private void drawMarks(MapData data, boolean withoutPlayers, CallbackInfo ci) {
		ExplorationMapRenderer.drawMarks(data, withoutPlayers);
	}
}
