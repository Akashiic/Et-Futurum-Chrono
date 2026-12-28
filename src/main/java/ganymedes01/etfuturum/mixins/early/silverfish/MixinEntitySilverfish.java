package ganymedes01.etfuturum.mixins.early.silverfish;

import ganymedes01.etfuturum.entities.ModernMobs;
import ganymedes01.etfuturum.entities.ai.SilverfishTasks;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntitySilverfish;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntitySilverfish.class)
public abstract class MixinEntitySilverfish extends EntityMob {

	@Unique
	private static final double etfuturum$SPEED = 0.25D;
	/** Without tasks it had another meaning. */
	@Unique
	private static final double etfuturum$OLD_SPEED = 0.6D;
	@Unique
	private static final float etfuturum$HOST_WEIGHT = 10;

	/** It is set when something hurts it. */
	@Shadow
	private int allySummonCooldown;

	protected MixinEntitySilverfish(World world) {
		super(world);
	}

	@Inject(method = "<init>", at = @At("RETURN"))
	private void addTasks(World world, CallbackInfo ci) {
		if (ModernMobs.isKnown(this)) {
			SilverfishTasks.addTo((EntitySilverfish) (Object) this);
		}
	}

	@Inject(method = "applyEntityAttributes", at = @At("RETURN"))
	private void slowDown(CallbackInfo ci) {
		if (ModernMobs.isKnown(this)) {
			getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(etfuturum$SPEED);
		}
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		if (ModernMobs.isKnown(this)) {
			ModernMobs.updateSavedAttribute(this, SharedMonsterAttributes.movementSpeed, etfuturum$OLD_SPEED, etfuturum$SPEED);
		}
	}

	@Override
	public boolean isAIEnabled() {
		return ModernMobs.isKnown(this) || super.isAIEnabled();
	}

	@Override
	protected void updateAITick() {
		super.updateAITick();
		if (allySummonCooldown > 0 && --allySummonCooldown == 0) {
			SilverfishTasks.wakeFriends((EntitySilverfish) (Object) this);
		}
	}

	@Inject(method = "getBlockPathWeight", at = @At("HEAD"), cancellable = true)
	private void preferHosts(int x, int y, int z, CallbackInfoReturnable<Float> cir) {
		if (ModernMobs.isKnown(this) && SilverfishTasks.canHideIn(worldObj.getBlock(x, y - 1, z))) {
			cir.setReturnValue(etfuturum$HOST_WEIGHT);
		}
	}
}
