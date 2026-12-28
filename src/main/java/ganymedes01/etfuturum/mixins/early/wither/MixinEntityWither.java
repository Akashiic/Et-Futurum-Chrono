package ganymedes01.etfuturum.mixins.early.wither;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.entities.EntityArmourStand;
import ganymedes01.etfuturum.entities.EntityWindCharge;
import ganymedes01.etfuturum.entities.INoGravityEntity;
import ganymedes01.etfuturum.entities.ai.AirMovement;
import ganymedes01.etfuturum.entities.ai.AquaticPathNavigator;
import ganymedes01.etfuturum.entities.ai.EntityAIFlyAround;
import ganymedes01.etfuturum.entities.ai.FlyMoveHelper;
import ganymedes01.etfuturum.entities.attributes.EtFuturumEntityAttributes;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.ai.EntityAIWander;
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
public abstract class MixinEntityWither extends EntityMob implements INoGravityEntity {

	@Unique
	private static final int STAR_AGE = -6000;
	@Unique
	private static final double FLYING_SPEED = 0.6000000238418579D;

	@Unique
	private boolean etfuturum$noGravity;
	@Unique
	private float etfuturum$moveVertical;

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
	private void useModernTasks(World world, CallbackInfo ci) {
		if (!etfuturum$isModern()) {
			return;
		}
		for (Object entry : targetTasks.taskEntries.toArray()) {
			if (((EntityAITasks.EntityAITaskEntry) entry).action instanceof EntityAINearestAttackableTarget task) {
				targetTasks.removeTask(task);
			}
		}
		targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityLivingBase.class, 0, false, false, etfuturum$getTargets()));
		for (Object entry : tasks.taskEntries.toArray()) {
			EntityAIBase task = ((EntityAITasks.EntityAITaskEntry) entry).action;
			if (task instanceof EntityAISwimming || task instanceof EntityAIWander) {
				tasks.removeTask(task);
			}
		}
		tasks.addTask(5, new EntityAIFlyAround(this));
		moveHelper = new FlyMoveHelper(this, 10, false);
		navigator = new AquaticPathNavigator(this, world, AquaticPathNavigator.Movement.FLY);
	}

	@Inject(method = "applyEntityAttributes", at = @At("TAIL"))
	private void addFlyingSpeed(CallbackInfo ci) {
		if (etfuturum$isModern()) {
			getAttributeMap().registerAttribute(EtFuturumEntityAttributes.flyingSpeed).setBaseValue(FLYING_SPEED);
		}
	}

	@Override
	public void setMoveVertical(float vertical) {
		etfuturum$moveVertical = vertical;
	}

	@Override
	public void setNoGravity(boolean value) {
		etfuturum$noGravity = value;
	}

	@Override
	public boolean hasNoGravity() {
		return etfuturum$noGravity;
	}

	/** It flies to where it wants to be, and only falls while it does nothing. */
	@Override
	public void moveEntityWithHeading(float strafe, float forward) {
		if (!etfuturum$isModern() || worldObj.isRemote || !etfuturum$noGravity || isInWater() || handleLavaMovement()) {
			super.moveEntityWithHeading(strafe, forward);
		} else {
			AirMovement.fly(this, strafe, etfuturum$moveVertical, forward);
		}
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
