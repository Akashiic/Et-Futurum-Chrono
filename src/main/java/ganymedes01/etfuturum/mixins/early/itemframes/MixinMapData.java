package ganymedes01.etfuturum.mixins.early.itemframes;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.entities.ItemFrames;
import net.minecraft.world.storage.MapData;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MapData.class)
public class MixinMapData {

	/**
	 * Frames on floors and ceilings always point to the same side on maps.
	 */
	@ModifyExpressionValue(method = "updateVisiblePlayers", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/item/EntityItemFrame;hangingDirection:I", opcode = Opcodes.GETFIELD))
	private int getMapDirection(int direction) {
		return direction >= ItemFrames.UP ? 3 : direction;
	}
}
