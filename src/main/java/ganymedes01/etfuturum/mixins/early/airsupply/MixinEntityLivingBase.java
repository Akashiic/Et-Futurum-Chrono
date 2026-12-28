package ganymedes01.etfuturum.mixins.early.airsupply;

import ganymedes01.etfuturum.entities.AirSupply;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Air comes back bit by bit, also under water for who can breathe there.
 */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase extends Entity {

	private MixinEntityLivingBase(World world) {
		super(world);
	}

	@Shadow
	public abstract boolean canBreatheUnderwater();

	@Shadow
	public abstract boolean isPotionActive(Potion potion);

	@ModifyArg(method = "onEntityUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;setAir(I)V", ordinal = 2))
	private int etfuturum$refillSlowly(int air) {
		return isEntityAlive() && air == AirSupply.FULL ? AirSupply.getRefilled(getAir()) : air;
	}

	@Inject(method = "onEntityUpdate", at = @At("TAIL"))
	private void etfuturum$refillUnderWater(CallbackInfo ci) {
		if (getAir() < AirSupply.FULL && isEntityAlive() && etfuturum$canBreathe() && isInsideOfMaterial(Material.water)) {
			setAir(AirSupply.getRefilled(getAir()));
		}
	}

	@Unique
	private boolean etfuturum$canBreathe() {
		return canBreatheUnderwater() || isPotionActive(Potion.waterBreathing)
				|| (Entity) this instanceof EntityPlayer player && player.capabilities.disableDamage;
	}
}
