package ganymedes01.etfuturum.mixins.early.portal;

import ganymedes01.etfuturum.world.portal.NetherPortals;
import net.minecraft.entity.Entity;
import net.minecraft.world.Teleporter;
import net.minecraft.world.WorldServer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * CraftBukkit servers have {@link MixinTeleporter_CraftBukkit} instead.
 */
@Mixin(Teleporter.class)
public class MixinTeleporter {

	@Shadow
	@Final
	private WorldServer worldServerInstance;

	@Inject(method = "placeInPortal", at = @At("HEAD"), cancellable = true)
	private void placeInModernPortal(Entity entity, double x, double y, double z, float yaw, CallbackInfo ci) {
		if (NetherPortals.isModern((Teleporter) (Object) this, worldServerInstance)) {
			NetherPortals.place(worldServerInstance, entity, x, y, z);
			ci.cancel();
		}
	}
}
