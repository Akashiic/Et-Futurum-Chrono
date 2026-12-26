package ganymedes01.etfuturum.mixins.early.portal;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import ganymedes01.etfuturum.world.portal.NetherPortals;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(EntityPlayerMP.class)
public class MixinEntityPlayerMP {

	@WrapMethod(method = "travelToDimension")
	private void rememberTravel(int dimension, Operation<Void> original) {
		NetherPortals.travel((Entity) (Object) this, dimension, () -> original.call(dimension));
	}
}
