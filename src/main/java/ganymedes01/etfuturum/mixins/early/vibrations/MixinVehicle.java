package ganymedes01.etfuturum.mixins.early.vibrations;

import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Living entities have an event for this.
 */
@Mixin({EntityBoat.class, EntityMinecart.class, EntityItem.class})
public abstract class MixinVehicle extends Entity {

	public MixinVehicle(World world) {
		super(world);
	}

	@Inject(method = "attackEntityFrom", at = {
			@At(value = "INVOKE", target = "Lnet/minecraft/entity/item/EntityBoat;setBeenAttacked()V"),
			@At(value = "INVOKE", target = "Lnet/minecraft/entity/item/EntityMinecart;setBeenAttacked()V"),
			@At(value = "INVOKE", target = "Lnet/minecraft/entity/item/EntityItem;setBeenAttacked()V")
	})
	private void emitDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
		VibrationManager.emit(worldObj, VibrationEvent.ENTITY_DAMAGE, posX, boundingBox.minY, posZ, source.getEntity(), null);
	}
}
