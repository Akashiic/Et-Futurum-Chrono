package ganymedes01.etfuturum.mixins.early.irongolems;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;
import ganymedes01.etfuturum.entities.INeutralMob;
import ganymedes01.etfuturum.entities.ModernMobs;
import ganymedes01.etfuturum.entities.ai.NeutralAnger;
import ganymedes01.etfuturum.entities.ai.NeutralTasks;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityGolem;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityIronGolem.class)
public abstract class MixinEntityIronGolem extends EntityGolem implements INeutralMob {

	@Unique
	private static final double etfuturum$DAMAGE = 15;
	@Unique
	private static final int etfuturum$MONSTER_CHANCE = 2;
	@Unique
	private static final float etfuturum$REPAIR = 25;
	@Unique
	private static final double etfuturum$THROW = 0.4D;

	@Shadow
	private int attackTimer;

	@Unique
	private NeutralAnger etfuturum$anger;

	protected MixinEntityIronGolem(World world) {
		super(world);
	}

	@Override
	public NeutralAnger etfuturum$getAnger() {
		return etfuturum$anger;
	}

	@Inject(method = "<init>", at = @At("RETURN"))
	private void changeTasks(World world, CallbackInfo ci) {
		if (!ModernMobs.isKnown(this)) {
			return;
		}
		stepHeight = 1;
		etfuturum$anger = new NeutralAnger(this);
		for (Object entry : targetTasks.taskEntries.toArray()) {
			if (((EntityAITasks.EntityAITaskEntry) entry).action instanceof EntityAINearestAttackableTarget task) {
				targetTasks.removeTask(task);
			}
		}
		targetTasks.addTask(3, new NeutralTasks.AttackAngryAt(this, etfuturum$anger));
		targetTasks.addTask(3, new EntityAINearestAttackableTarget(this, EntityLiving.class, etfuturum$MONSTER_CHANCE, false, false, IMob.mobSelector));
		targetTasks.addTask(4, new NeutralTasks.BlameEveryone(this, etfuturum$anger, 0));
	}

	@Inject(method = "applyEntityAttributes", at = @At("RETURN"))
	private void changeAttributes(CallbackInfo ci) {
		if (ModernMobs.isKnown(this)) {
			getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(1);
			getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(etfuturum$DAMAGE);
		}
	}

	@Inject(method = "writeEntityToNBT", at = @At("RETURN"))
	private void saveAnger(NBTTagCompound nbt, CallbackInfo ci) {
		if (etfuturum$anger != null) {
			etfuturum$anger.writeToNBT(nbt);
		}
	}

	@Inject(method = "readEntityFromNBT", at = @At("RETURN"))
	private void loadAnger(NBTTagCompound nbt, CallbackInfo ci) {
		if (etfuturum$anger != null) {
			etfuturum$anger.readFromNBT(nbt);
			ModernMobs.updateSavedAttribute(this, SharedMonsterAttributes.knockbackResistance, 0, 1);
		}
	}

	@Inject(method = "updateAITick", at = @At("RETURN"))
	private void updateAnger(CallbackInfo ci) {
		if (etfuturum$anger != null) {
			etfuturum$anger.update();
			if (ConfigMechanics.enableVillagerRoutine) {
				// The area around the doors would keep them from fighting what is farther away
				detachHome();
			}
		}
	}

	/**
	 * They leave creepers alone, also those that they touch.
	 */
	@WrapOperation(method = "collideWithEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/monster/EntityIronGolem;setAttackTarget(Lnet/minecraft/entity/EntityLivingBase;)V"))
	private void ignoreCreepers(EntityIronGolem golem, EntityLivingBase target, Operation<Void> original) {
		if (!(target instanceof EntityCreeper) || etfuturum$anger == null) {
			original.call(golem, target);
		}
	}

	/**
	 * The damage goes by the attribute, and what resists knockback isn't thrown up.
	 */
	@Inject(method = "attackEntityAsMob", at = @At("HEAD"), cancellable = true)
	private void useAttributes(Entity target, CallbackInfoReturnable<Boolean> cir) {
		if (etfuturum$anger == null) {
			return;
		}
		attackTimer = 10;
		worldObj.setEntityState(this, (byte) 4);
		float damage = (float) getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue();
		if ((int) damage > 0) {
			damage = damage / 2 + rand.nextInt((int) damage);
		}
		boolean hurt = target.attackEntityFrom(DamageSource.causeMobDamage(this), damage);
		if (hurt) {
			double resistance = target instanceof EntityLivingBase living ? living.getEntityAttribute(SharedMonsterAttributes.knockbackResistance).getAttributeValue() : 0;
			target.motionY += etfuturum$THROW * Math.max(0, 1 - resistance);
		}
		playSound("mob.irongolem.throw", 1, 1);
		cir.setReturnValue(hurt);
	}

	@Override
	protected boolean interact(EntityPlayer player) {
		ItemStack stack = player.inventory.getCurrentItem();
		if (etfuturum$anger == null || stack == null || stack.getItem() != Items.iron_ingot || getHealth() >= getMaxHealth()) {
			return super.interact(player);
		}
		player.swingItem();
		if (!worldObj.isRemote) {
			heal(etfuturum$REPAIR);
			playSound(Reference.MCAssetVer + ":entity.iron_golem.repair", 1, 1 + (rand.nextFloat() - rand.nextFloat()) * 0.2F);
			if (!player.capabilities.isCreativeMode) {
				stack.stackSize--;
			}
		}
		return true;
	}
}
