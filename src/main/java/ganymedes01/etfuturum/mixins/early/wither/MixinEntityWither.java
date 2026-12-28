package ganymedes01.etfuturum.mixins.early.wither;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.entities.EntityArmourStand;
import ganymedes01.etfuturum.entities.EntityWindCharge;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * Its middle head also attacks players that didn't hit it, and all of them ignore armor stands.
 */
@Mixin(EntityWither.class)
public abstract class MixinEntityWither extends EntityMob {

	@Unique
	private static final int STAR_AGE = -6000;

	@Shadow
	@Final
	private static IEntitySelector attackEntitySelector;

	protected MixinEntityWither(World world) {
		super(world);
	}

	@Shadow
	public abstract boolean isArmored();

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

	@Inject(method = "attackEntityFrom", at = @At("HEAD"), cancellable = true)
	private void ignoreWindCharges(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
		if (isArmored() && source.getSourceOfDamage() instanceof EntityWindCharge) {
			cir.setReturnValue(false);
		}
	}

	/** The star stays for twice as long. */
	@WrapOperation(method = "dropFewItems", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/boss/EntityWither;dropItem(Lnet/minecraft/item/Item;I)Lnet/minecraft/entity/item/EntityItem;"))
	private EntityItem dropLastingStar(EntityWither wither, Item item, int count, Operation<EntityItem> original) {
		EntityItem drop = original.call(wither, item, count);
		if (drop != null && etfuturum$isModern()) {
			drop.age = STAR_AGE;
		}
		return drop;
	}
}
