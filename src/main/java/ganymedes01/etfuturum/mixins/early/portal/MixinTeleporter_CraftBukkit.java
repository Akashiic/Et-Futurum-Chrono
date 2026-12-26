package ganymedes01.etfuturum.mixins.early.portal;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import ganymedes01.etfuturum.compat.BukkitLocation;
import ganymedes01.etfuturum.world.portal.NetherPortals;
import net.minecraft.entity.Entity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.Teleporter;
import net.minecraft.world.WorldServer;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * CraftBukkit splits the teleporter up, and calls its parts from other places too.
 */
@Mixin(Teleporter.class)
public class MixinTeleporter_CraftBukkit {

	@Shadow
	@Final
	private WorldServer worldServerInstance;

	@WrapMethod(method = "placeInPortal")
	private void rememberTravel(Entity entity, double x, double y, double z, float yaw, Operation<Void> original) {
		boolean isStarted = NetherPortals.isModern((Teleporter) (Object) this, worldServerInstance) && NetherPortals.startTravel(entity, x, y, z);
		try {
			original.call(entity, x, y, z, yaw);
		} finally {
			if (isStarted) {
				NetherPortals.endTravel();
			}
		}
	}

	@Dynamic("Added by CraftBukkit")
	@Inject(method = "findPortal(DDDI)Lnet/minecraft/util/ChunkCoordinates;", at = @At("HEAD"), cancellable = true, remap = false)
	private void findModernPortal(double x, double y, double z, int radius, CallbackInfoReturnable<ChunkCoordinates> cir) {
		if (NetherPortals.isModern((Teleporter) (Object) this, worldServerInstance)) {
			cir.setReturnValue(NetherPortals.find(worldServerInstance, x, y, z, radius));
		}
	}

	@Dynamic("Added by CraftBukkit")
	@Inject(method = "createPortal(DDDI)Z", at = @At("HEAD"), cancellable = true, remap = false)
	private void createModernPortal(double x, double y, double z, int radius, CallbackInfoReturnable<Boolean> cir) {
		if (NetherPortals.isModern((Teleporter) (Object) this, worldServerInstance)) {
			NetherPortals.create(worldServerInstance, x, y, z, radius);
			cir.setReturnValue(true);
		}
	}

	/**
	 * Before plugins get to know where the entity comes out.
	 */
	@Dynamic("Added by CraftBukkit")
	@Inject(method = "adjustExit(Lnet/minecraft/entity/Entity;Lorg/bukkit/Location;Lorg/bukkit/util/Vector;)V", remap = false,
			at = @At(value = "NEW", target = "org/bukkit/event/entity/EntityPortalExitEvent"))
	private void keepPlaceInPortal(Entity entity, @Coerce Object position, @Coerce Object velocity, CallbackInfo ci) {
		if (NetherPortals.isModern((Teleporter) (Object) this, worldServerInstance)) {
			double[] target = NetherPortals.getTarget(worldServerInstance, entity);
			if (target != null) {
				BukkitLocation.set(position, target[0], target[1], target[2], (float) target[3]);
				BukkitLocation.setVelocity(velocity, target[4], entity.motionY, target[5]);
			}
		}
	}
}
