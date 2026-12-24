package ganymedes01.etfuturum.mixins.early.sounds;

import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The sounds of leads that are tied to a fence are in ServerEventHandler.
 */
@Mixin(EntityLiving.class)
public abstract class MixinEntityLiving extends EntityLivingBase {

	/**
	 * Leads break when what they hold is further away than this.
	 */
	@Unique
	private static final float etfuturum$MAX_LEASH_DISTANCE = 10.0F;

	private MixinEntityLiving(World world) {
		super(world);
	}

	@Shadow
	public abstract boolean getLeashed();

	@Shadow
	public abstract Entity getLeashedToEntity();

	@Inject(method = "setLeashedToEntity", at = @At("HEAD"))
	private void playTiedSound(Entity holder, boolean sendAttachNotification, CallbackInfo ci) {
		if (!worldObj.isRemote && sendAttachNotification && holder instanceof EntityPlayer) {
			playSound(Reference.MCAssetVer + ":item.lead.tied", 1.0F, 1.0F);
		}
	}

	@Inject(method = "clearLeashed", at = @At("HEAD"))
	private void playUntiedSound(boolean sendAttachNotification, boolean dropLead, CallbackInfo ci) {
		Entity holder = getLeashedToEntity();
		if (worldObj.isRemote || !sendAttachNotification || !getLeashed() || holder == null) {
			return;
		}
		if (getDistanceToEntity(holder) > etfuturum$MAX_LEASH_DISTANCE) {
			playSound(Reference.MCAssetVer + ":item.lead.break", 1.0F, 1.0F);
		} else if (holder instanceof EntityPlayer) {
			playSound(Reference.MCAssetVer + ":item.lead.untied", 1.0F, 1.0F);
		}
	}
}
