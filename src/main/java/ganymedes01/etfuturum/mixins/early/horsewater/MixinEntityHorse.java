package ganymedes01.etfuturum.mixins.early.horsewater;

import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityHorse.class)
public abstract class MixinEntityHorse extends EntityAnimal {

	protected MixinEntityHorse(World world) {
		super(world);
	}

	@Shadow
	public abstract int getHorseType();

	@Inject(method = "onLivingUpdate", at = @At("TAIL"))
	private void floatWithRider(CallbackInfo ci) {
		if (this.riddenByEntity == null || getHorseType() == 4
				|| !this.worldObj.isAnyLiquid(this.boundingBox.contract(0.001D, 0.001D, 0.001D))) {
			return;
		}

		this.motionY += ConfigEntities.enableModernMobSwimming && ModernMobs.isKnown(this) ? 0.04D : 0.03D;
	}
}
