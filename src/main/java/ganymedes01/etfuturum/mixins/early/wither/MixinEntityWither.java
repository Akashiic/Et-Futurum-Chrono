package ganymedes01.etfuturum.mixins.early.wither;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.entities.EntityArmourStand;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Its middle head also attacks players that didn't hit it, and all of them ignore armor stands.
 */
@Mixin(EntityWither.class)
public abstract class MixinEntityWither extends EntityMob {

	@Shadow
	@Final
	private static IEntitySelector attackEntitySelector;

	protected MixinEntityWither(World world) {
		super(world);
	}

	@Unique
	private boolean etfuturum$isModern() {
		return (Class<?>) getClass() == EntityWither.class;
	}

	@Unique
	private static IEntitySelector etfuturum$getTargets() {
		return entity -> attackEntitySelector.isEntityApplicable(entity) && !(entity instanceof EntityArmourStand);
	}

	@Inject(method = "<init>", at = @At("RETURN"))
	private void targetPlayers(World world, CallbackInfo ci) {
		if (!etfuturum$isModern()) {
			return;
		}
		for (Object entry : targetTasks.taskEntries.toArray()) {
			if (((EntityAITasks.EntityAITaskEntry) entry).action instanceof EntityAINearestAttackableTarget task) {
				targetTasks.removeTask(task);
			}
		}
		targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityLivingBase.class, 0, false, false, etfuturum$getTargets()));
	}

	@WrapOperation(method = "updateAITasks", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;selectEntitiesWithinAABB(Ljava/lang/Class;Lnet/minecraft/util/AxisAlignedBB;Lnet/minecraft/command/IEntitySelector;)Ljava/util/List;"))
	private List<?> ignoreArmorStands(World world, Class<?> type, AxisAlignedBB area, IEntitySelector selector, Operation<List<?>> original) {
		return original.call(world, type, area, etfuturum$isModern() ? etfuturum$getTargets() : selector);
	}
}
