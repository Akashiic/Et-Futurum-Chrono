package ganymedes01.etfuturum.mixins.early.entityphysics;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalDoubleRef;
import ganymedes01.etfuturum.entities.FluidPhysics;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Items rise slowly in water, and in lava if they don't burn, and float at its surface.
 */
@Mixin(EntityItem.class)
public abstract class MixinEntityItem extends Entity {

	@Unique
	private static final double ETFUTURUM$MAX_RISE = 0.06D;
	@Unique
	private static final double ETFUTURUM$MIN_DEPTH = 0.1D;

	private MixinEntityItem(World world) {
		super(world);
	}

	/** The gravity is taken back instead of changed, because other mods change it too. */
	@Inject(method = "onUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;onUpdate()V", shift = At.Shift.AFTER))
	private void etfuturum$beforeGravity(CallbackInfo ci, @Share("speed") LocalDoubleRef speed) {
		speed.set(motionY);
	}

	/** Right after gravity, because servers with Bukkit skip what comes next in vanilla on most ticks. */
	@Inject(method = "onUpdate", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/item/EntityItem;motionY:D", opcode = Opcodes.PUTFIELD, ordinal = 0, shift = At.Shift.AFTER), require = 0)
	private void etfuturum$rise(CallbackInfo ci, @Share("speed") LocalDoubleRef speed) {
		double drag;
		if (FluidPhysics.ownsWater() && FluidPhysics.getDepth(this, Material.water) > ETFUTURUM$MIN_DEPTH) {
			drag = 0.99D;
		} else if (FluidPhysics.getDepth(this, Material.lava) > ETFUTURUM$MIN_DEPTH) {
			drag = 0.95D;
		} else {
			return;
		}
		motionX *= drag;
		motionZ *= drag;
		motionY = speed.get() + (speed.get() < ETFUTURUM$MAX_RISE ? 5.0E-4D : 0);
	}

	@WrapOperation(method = "handleWaterMovement", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;handleMaterialAcceleration(Lnet/minecraft/util/AxisAlignedBB;Lnet/minecraft/block/material/Material;Lnet/minecraft/entity/Entity;)Z"))
	private boolean etfuturum$followCurrent(World world, AxisAlignedBB box, Material fluid, Entity entity, Operation<Boolean> original) {
		return FluidPhysics.ownsWater() ? FluidPhysics.push(entity, fluid) : original.call(world, box, fluid, entity);
	}

	/** They used to jump around in lava. */
	@ModifyExpressionValue(method = "onUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;getMaterial()Lnet/minecraft/block/material/Material;"), require = 0)
	private Material etfuturum$stayCalmInLava(Material material) {
		return material == Material.lava ? Material.air : material;
	}

	/** The current moves items twice as much as everything else. */
	@Inject(method = "onUpdate", at = @At("TAIL"))
	private void etfuturum$followCurrentAgain(CallbackInfo ci) {
		if (!isDead) {
			handleWaterMovement();
			FluidPhysics.push(this, Material.lava);
		}
	}
}
