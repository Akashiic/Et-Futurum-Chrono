package ganymedes01.etfuturum.mixins.early.leads;

import ganymedes01.etfuturum.entities.EntityNewBoat;
import ganymedes01.etfuturum.leash.Leashes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLeashKnot;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EntityTrackerEntry;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S1BPacketEntityAttach;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * A client forgets a lead when it doesn't know yet what holds it, so it is told again as soon as it does.
 */
@Mixin(EntityTrackerEntry.class)
public class MixinEntityTrackerEntry {

	@Shadow
	public Entity myEntity;

	@Inject(method = "tryStartWachingThis", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;ridingEntity:Lnet/minecraft/entity/Entity;", ordinal = 0))
	private void sendLeads(EntityPlayerMP player, CallbackInfo ci) {
		if (!(myEntity instanceof EntityLeashKnot || myEntity instanceof EntityLivingBase || myEntity instanceof EntityNewBoat)) {
			return;
		}
		double distance = Leashes.MAX_DISTANCE;
		List<EntityLiving> mobs = myEntity.worldObj.getEntitiesWithinAABB(EntityLiving.class, myEntity.boundingBox.expand(distance, distance, distance));
		for (EntityLiving mob : mobs) {
			if (mob.getLeashedToEntity() == myEntity) {
				player.playerNetServerHandler.sendPacket(new S1BPacketEntityAttach(1, mob, myEntity));
			}
		}
	}
}
