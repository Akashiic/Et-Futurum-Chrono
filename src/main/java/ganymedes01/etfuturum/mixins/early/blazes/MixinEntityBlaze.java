package ganymedes01.etfuturum.mixins.early.blazes;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.entities.ai.EntityAIBlazeAttack;
import ganymedes01.etfuturum.entities.ai.EntityAIRetaliate;
import ganymedes01.etfuturum.entities.ai.EntityAITargetPlayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


/**
 * Blazes of other mods stay as they are.
 */
@Mixin(EntityBlaze.class)
public abstract class MixinEntityBlaze extends EntityMob {

	@Unique
	private static final double etfuturum$RANGE = 48;
	private static final double etfuturum$SPEED = 0.23D;
	/** The one that blazes were saved with before. Without tasks it has no use. */
	@Unique
	private static final double etfuturum$OLD_SPEED = 0.1D;
	@Unique
	private static final int etfuturum$HEIGHT_INTERVAL = 100;

	@Unique
	private int etfuturum$heightTime;
	@Unique
	private double etfuturum$heightOffset;

	public MixinEntityBlaze(World world) {
		super(world);
	}

	@Unique
	private boolean etfuturum$isModern() {
		return (Class<?>) getClass() == EntityBlaze.class;
	}

	@Inject(method = "<init>", at = @At("RETURN"))
	private void addTasks(World world, CallbackInfo ci) {
		if (!etfuturum$isModern()) {
			return;
		}
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(etfuturum$SPEED);
		getNavigator().setAvoidsWater(true);
		tasks.addTask(4, new EntityAIBlazeAttack((EntityBlaze) (Object) this, etfuturum$RANGE));
		tasks.addTask(5, new EntityAIMoveTowardsRestriction(this, 1));
		tasks.addTask(7, new EntityAIWander(this, 1));
		tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8));
		tasks.addTask(8, new EntityAILookIdle(this));
		targetTasks.addTask(1, new EntityAIRetaliate(this, etfuturum$RANGE, true));
		targetTasks.addTask(2, new EntityAITargetPlayer(this, etfuturum$RANGE));
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		IAttributeInstance speed = getEntityAttribute(SharedMonsterAttributes.movementSpeed);
		if (etfuturum$isModern() && Math.abs(speed.getBaseValue() - etfuturum$OLD_SPEED) < 0.001D) {
			speed.setBaseValue(etfuturum$SPEED);
		}
	}

	@Override
	public boolean isAIEnabled() {
		return etfuturum$isModern() || super.isAIEnabled();
	}

	/**
	 * Rising towards the target is done in updateAITick instead.
	 */
	@WrapOperation(method = "onLivingUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/monster/EntityBlaze;getEntityToAttack()Lnet/minecraft/entity/Entity;"))
	private Entity skipOldTarget(EntityBlaze blaze, Operation<Entity> original) {
		return etfuturum$isModern() ? null : original.call(blaze);
	}

	@Override
	protected void updateAITick() {
		super.updateAITick();
		if (!etfuturum$isModern()) {
			return;
		}
		if (--etfuturum$heightTime <= 0) {
			etfuturum$heightTime = etfuturum$HEIGHT_INTERVAL;
			etfuturum$heightOffset = 0.5D + 6.891D * (rand.nextDouble() - rand.nextDouble());
		}
		EntityLivingBase target = getAttackTarget();
		if (target != null && target.posY + target.getEyeHeight() > posY + getEyeHeight() + etfuturum$heightOffset) {
			motionY += (0.3D - motionY) * 0.3D;
			isAirBorne = true;
		}
	}

	/**
	 * They don't look for dark places.
	 */
	@Override
	public float getBlockPathWeight(int x, int y, int z) {
		return etfuturum$isModern() ? 0.5F : super.getBlockPathWeight(x, y, z);
	}
}
