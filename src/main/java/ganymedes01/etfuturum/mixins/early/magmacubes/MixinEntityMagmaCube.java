package ganymedes01.etfuturum.mixins.early.magmacubes;

import ganymedes01.etfuturum.entities.CubeSpawning;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * What only magma cubes do, see the mixin of slimes for the rest. Magma cubes of other mods stay as they are.
 */
@Mixin(EntityMagmaCube.class)
public abstract class MixinEntityMagmaCube extends EntitySlime {

	/** The old one is 0.6 for each size, for both width and height. */
	@Unique
	private static final float etfuturum$SCALE = 0.52F / 0.6F;

	public MixinEntityMagmaCube(World world) {
		super(world);
	}

	@Unique
	private boolean etfuturum$isModern() {
		return (Class<?>) getClass() == EntityMagmaCube.class;
	}

	@Override
	protected void setSize(float width, float height) {
		if (etfuturum$isModern()) {
			super.setSize(width * etfuturum$SCALE, height * etfuturum$SCALE);
		} else {
			super.setSize(width, height);
		}
	}

	@Inject(method = "getCanSpawnHere", at = @At("HEAD"), cancellable = true)
	private void checkRoom(CallbackInfoReturnable<Boolean> cir) {
		if (etfuturum$isModern()) {
			cir.setReturnValue(CubeSpawning.canSpawn(this));
		}
	}

	/**
	 * The normal check leaves out so much of the upper and lower end that nothing is left of small ones.
	 */
	@Inject(method = "handleLavaMovement", at = @At("HEAD"), cancellable = true)
	private void checkLava(CallbackInfoReturnable<Boolean> cir) {
		if (etfuturum$isModern()) {
			cir.setReturnValue(worldObj.isMaterialInBB(boundingBox.expand(-0.1D, -Math.min(0.4D, height / 3), -0.1D), Material.lava));
		}
	}
}
