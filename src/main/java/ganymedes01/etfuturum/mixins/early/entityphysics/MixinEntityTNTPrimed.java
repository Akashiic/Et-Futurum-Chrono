package ganymedes01.etfuturum.mixins.early.entityphysics;

import ganymedes01.etfuturum.entities.FluidPhysics;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityTNTPrimed.class)
public abstract class MixinEntityTNTPrimed extends Entity {

	private MixinEntityTNTPrimed(World world) {
		super(world);
	}

	@Inject(method = "onUpdate", at = @At("TAIL"))
	private void etfuturum$followCurrent(CallbackInfo ci) {
		if (!isDead) {
			handleWaterMovement();
			FluidPhysics.push(this, Material.lava);
		}
	}
}
