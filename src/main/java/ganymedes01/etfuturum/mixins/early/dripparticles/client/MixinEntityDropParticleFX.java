package ganymedes01.etfuturum.mixins.early.dripparticles.client;

import net.minecraft.block.material.Material;
import net.minecraft.client.particle.EntityDropParticleFX;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Drops of lava are almost black in vanilla, because the number for their light was not changed with the rest of the game.
 */
@Mixin(EntityDropParticleFX.class)
public abstract class MixinEntityDropParticleFX extends EntityFX {

	@Shadow
	private Material materialType;

	protected MixinEntityDropParticleFX(World world, double x, double y, double z) {
		super(world, x, y, z);
	}

	@Inject(method = "getBrightnessForRender", at = @At("HEAD"), cancellable = true)
	private void shineLikeLava(float partialTicks, CallbackInfoReturnable<Integer> cir) {
		if (materialType != Material.water) {
			cir.setReturnValue(super.getBrightnessForRender(partialTicks) & 0xFF0000 | 0xF0);
		}
	}
}
