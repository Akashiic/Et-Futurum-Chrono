package ganymedes01.etfuturum.mixins.early.villagers;

import ganymedes01.etfuturum.world.ZombieSiege;
import net.minecraft.village.VillageSiege;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Sieges of this version never find a place for their zombies.
 */
@Mixin(VillageSiege.class)
public abstract class MixinVillageSiege {

	@Unique
	private final ZombieSiege etfuturum$siege = new ZombieSiege();

	@Shadow
	private World worldObj;

	@Inject(method = "tick", at = @At("HEAD"), cancellable = true)
	private void tickModernSiege(CallbackInfo ci) {
		etfuturum$siege.tick(worldObj);
		ci.cancel();
	}
}
