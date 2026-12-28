package ganymedes01.etfuturum.mixins.early.leads;

import ganymedes01.etfuturum.entities.EntityNewBoat;
import ganymedes01.etfuturum.leash.LeashEventHandler;
import ganymedes01.etfuturum.leash.Leashes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

/**
 * Leads between mobs and boats survive saving, also when one of them is loaded later.
 */
@Mixin(EntityLiving.class)
public abstract class MixinEntityLiving extends EntityLivingBase {

	@Shadow
	private boolean isLeashed;
	@Shadow
	private Entity leashedToEntity;
	@Shadow
	private NBTTagCompound field_110170_bx/*leashNBTTag*/;

	private MixinEntityLiving(World world) {
		super(world);
	}

	@Shadow
	public abstract void setLeashedToEntity(Entity holder, boolean sendAttachNotification);

	@Inject(method = "updateLeashedState", at = @At("HEAD"), cancellable = true)
	private void findHolder(CallbackInfo ci) {
		if (!isLeashed || field_110170_bx == null || !field_110170_bx.hasKey("UUIDMost")) {
			return;
		}
		Entity holder = Leashes.findHolder(this, new UUID(field_110170_bx.getLong("UUIDMost"), field_110170_bx.getLong("UUIDLeast")));
		if (holder != null) {
			field_110170_bx = null;
			setLeashedToEntity(holder, true);
		} else if (LeashEventHandler.isWaiting((EntityLiving) (Object) this)) {
			ci.cancel();
		}
	}

	/**
	 * The game doesn't tell the clients about the leads of mobs that have just been loaded.
	 */
	@Inject(method = "recreateLeash", at = @At("TAIL"))
	private void sendLead(CallbackInfo ci) {
		if (isLeashed && leashedToEntity != null) {
			setLeashedToEntity(leashedToEntity, true);
		}
	}

	@Inject(method = "writeEntityToNBT", at = @At("TAIL"))
	private void saveHolder(NBTTagCompound nbt, CallbackInfo ci) {
		if (isLeashed && leashedToEntity == null && field_110170_bx != null) {
			nbt.setTag("Leash", field_110170_bx);
		} else if (isLeashed && leashedToEntity instanceof EntityNewBoat) {
			NBTTagCompound tag = nbt.getCompoundTag("Leash");
			tag.setLong("UUIDMost", leashedToEntity.getUniqueID().getMostSignificantBits());
			tag.setLong("UUIDLeast", leashedToEntity.getUniqueID().getLeastSignificantBits());
			nbt.setTag("Leash", tag);
		}
	}
}
