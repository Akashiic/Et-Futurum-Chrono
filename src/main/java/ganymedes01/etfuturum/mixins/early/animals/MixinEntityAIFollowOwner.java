package ganymedes01.etfuturum.mixins.early.animals;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import ganymedes01.etfuturum.entities.ModernMobs;
import ganymedes01.etfuturum.entities.OwnerTeleport;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIFollowOwner;
import net.minecraft.entity.passive.EntityTameable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityAIFollowOwner.class)
public class MixinEntityAIFollowOwner {

	@Unique
	private static final int etfuturum$PATH_INTERVAL = 10;

	@Shadow
	private EntityTameable thePet;
	@Shadow
	private EntityLivingBase theOwner;
	@Shadow
	private double field_75336_f;
	@Shadow
	private int field_75343_h;

	@ModifyReturnValue(method = {"shouldExecute", "continueExecuting"}, at = @At("RETURN"))
	private boolean stayWhenHeldBack(boolean follows) {
		return follows && (!ModernMobs.isKnown(thePet) || OwnerTeleport.canMoveTo(thePet, theOwner));
	}

	/**
	 * They only teleported if there was no way to the owner, and also onto cactuses or next to lava.
	 */
	@Inject(method = "updateTask", at = @At("HEAD"), cancellable = true)
	private void teleportWhenFarAway(CallbackInfo ci) {
		if (!ModernMobs.isKnown(thePet)) {
			return;
		}
		ci.cancel();
		boolean isFarAway = OwnerTeleport.isFarAway(thePet, theOwner);
		if (!isFarAway) {
			thePet.getLookHelper().setLookPositionWithEntity(theOwner, 10, thePet.getVerticalFaceSpeed());
		}
		if (--field_75343_h > 0) {
			return;
		}
		field_75343_h = etfuturum$PATH_INTERVAL;
		if (isFarAway) {
			OwnerTeleport.teleport(thePet, theOwner);
		} else {
			thePet.getNavigator().tryMoveToEntityLiving(theOwner, field_75336_f);
		}
	}
}
