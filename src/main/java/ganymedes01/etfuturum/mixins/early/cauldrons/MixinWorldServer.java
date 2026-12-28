package ganymedes01.etfuturum.mixins.early.cauldrons;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.core.utils.CauldronInteractions;
import net.minecraft.world.WorldServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(WorldServer.class)
public class MixinWorldServer {

	@WrapOperation(method = "func_147456_g", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/WorldServer;func_147478_e(IIIZ)Z"), require = 0)
	private boolean fillCauldrons(WorldServer world, int x, int y, int z, boolean checkLight, Operation<Boolean> original) {
		CauldronInteractions.fillWithSnow(world, x, y - 1, z);
		return original.call(world, x, y, z, checkLight);
	}
}
