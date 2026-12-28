package ganymedes01.etfuturum.mixins.early.zombies;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.entities.EntityDrowned;
import ganymedes01.etfuturum.entities.ModernMobs;
import ganymedes01.etfuturum.entities.ai.EntityAIBreakCustomDoor;
import ganymedes01.etfuturum.entities.ai.ZombieTasks;
import ganymedes01.etfuturum.world.RegionalDifficulty;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.item.Item;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityZombie.class)
public abstract class MixinEntityZombie extends EntityMob {

	@Unique
	private static final double etfuturum$FOLLOW_RANGE = 35;
	@Unique
	private static final double etfuturum$OLD_FOLLOW_RANGE = 40;
	@Unique
	private static final double etfuturum$REINFORCEMENT_DISTANCE = 7;

	@Unique
	private EntityAIBase etfuturum$breakDoors;

	protected MixinEntityZombie(World world) {
		super(world);
	}

	@Unique
	private boolean etfuturum$isModern() {
		return ModernMobs.isKnown(this) && !((Object) this instanceof EntityPigZombie);
	}

	@Inject(method = "<init>", at = @At("RETURN"))
	private void changeTasks(World world, CallbackInfo ci) {
		if (etfuturum$isModern()) {
			ZombieTasks.set((EntityZombie) (Object) this);
		}
	}

	@Inject(method = "applyEntityAttributes", at = @At("RETURN"))
	private void changeAttributes(CallbackInfo ci) {
		if (etfuturum$isModern()) {
			getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(etfuturum$FOLLOW_RANGE);
		}
	}

	@Inject(method = "readEntityFromNBT", at = @At("RETURN"))
	private void updateAttributes(NBTTagCompound nbt, CallbackInfo ci) {
		if (etfuturum$isModern()) {
			ModernMobs.updateSavedAttribute(this, SharedMonsterAttributes.followRange, etfuturum$OLD_FOLLOW_RANGE, etfuturum$FOLLOW_RANGE);
		}
	}

	/**
	 * They only knock on doors in hard difficulty, where they can break them, and those that can't break them don't walk to them.
	 */
	@WrapOperation(method = "func_146070_a", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/ai/EntityAITasks;addTask(ILnet/minecraft/entity/ai/EntityAIBase;)V"))
	private void breakAllDoors(EntityAITasks tasks, int priority, EntityAIBase task, Operation<Void> original) {
		if (!etfuturum$isModern()) {
			original.call(tasks, priority, task);
			return;
		}
		if (etfuturum$breakDoors == null) {
			etfuturum$breakDoors = new EntityAIBreakCustomDoor(this) {
				@Override
				public boolean shouldExecute() {
					return worldObj.difficultySetting == EnumDifficulty.HARD && super.shouldExecute();
				}
			};
		}
		original.call(tasks, priority, etfuturum$breakDoors);
		getNavigator().setBreakDoors(true);
	}

	@WrapOperation(method = "func_146070_a", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/ai/EntityAITasks;removeTask(Lnet/minecraft/entity/ai/EntityAIBase;)V"))
	private void stopBreakingDoors(EntityAITasks tasks, EntityAIBase task, Operation<Void> original) {
		if (etfuturum$isModern()) {
			original.call(tasks, etfuturum$breakDoors);
			getNavigator().setBreakDoors(false);
		} else {
			original.call(tasks, task);
		}
	}

	@ModifyExpressionValue(method = "onLivingUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/monster/EntityZombie;isChild()Z"))
	private boolean burnBabies(boolean isChild) {
		return isChild && !etfuturum$isModern();
	}

	/**
	 * Water, rain and powder snow protect them.
	 */
	@ModifyExpressionValue(method = "onLivingUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;canBlockSeeTheSky(III)Z"))
	private boolean stayWet(boolean seesSky) {
		return seesSky && !(etfuturum$isModern() && isWet());
	}

	@WrapOperation(method = "attackEntityFrom", at = @At(value = "NEW", target = "(Lnet/minecraft/world/World;)Lnet/minecraft/entity/monster/EntityZombie;"))
	private EntityZombie callOwnKind(World world, Operation<EntityZombie> original) {
		return etfuturum$isModern() ? ZombieTasks.createReinforcement((EntityZombie) (Object) this) : original.call(world);
	}

	@WrapOperation(method = "attackEntityFrom", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;doesBlockHaveSolidTopSurface(Lnet/minecraft/world/IBlockAccess;III)Z"))
	private boolean callDrownedInWater(IBlockAccess world, int x, int y, int z, Operation<Boolean> original) {
		if (!etfuturum$isModern()) {
			return original.call(world, x, y, z);
		}
		return worldObj.getGameRules().getGameRuleBooleanValue("doMobSpawning")
				&& ((Object) this instanceof EntityDrowned ? world.getBlock(x, y + 1, z).getMaterial() == Material.water : original.call(world, x, y, z));
	}

	@WrapOperation(method = "attackEntityFrom", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;isAnyLiquid(Lnet/minecraft/util/AxisAlignedBB;)Z"))
	private boolean letDrownedBeInWater(World world, AxisAlignedBB box, Operation<Boolean> original) {
		return !((Object) this instanceof EntityDrowned) && original.call(world, box);
	}

	/**
	 * Those who are called can only appear where they could also spawn.
	 */
	@WrapOperation(method = "attackEntityFrom", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;checkNoEntityCollision(Lnet/minecraft/util/AxisAlignedBB;)Z"))
	private boolean stayAwayFromPlayers(World world, AxisAlignedBB box, Operation<Boolean> original, @Local EntityZombie reinforcement) {
		return original.call(world, box) && (!etfuturum$isModern()
				|| world.getClosestPlayer(reinforcement.posX, reinforcement.posY, reinforcement.posZ, etfuturum$REINFORCEMENT_DISTANCE) == null && ZombieTasks.canAppear(reinforcement));
	}

	/**
	 * What burning zombies set on fire depends on the place too.
	 */
	@Inject(method = "attackEntityAsMob", at = @At("HEAD"), cancellable = true)
	private void useLocalDifficulty(Entity target, CallbackInfoReturnable<Boolean> cir) {
		if (!etfuturum$isModern()) {
			return;
		}
		boolean hurt = super.attackEntityAsMob(target);
		if (hurt && getHeldItem() == null && isBurning()) {
			float difficulty = RegionalDifficulty.get(worldObj, MathHelper.floor_double(posX), MathHelper.floor_double(posZ));
			if (rand.nextFloat() < difficulty * 0.3F) {
				target.setFire(2 * (int) difficulty);
			}
		}
		cir.setReturnValue(hurt);
	}

	/**
	 * Swords are half as likely as before. Some of them become spears.
	 */
	@ModifyExpressionValue(method = "addRandomArmor", at = @At(value = "INVOKE", target = "Ljava/util/Random;nextInt(I)I"))
	private int giveMoreShovels(int choice) {
		return etfuturum$isModern() && !ZombieTasks.canHaveSpear() && choice == 0 && rand.nextBoolean() ? 1 : choice;
	}

	/**
	 * The leaders have more health than others from the start.
	 */
	@Inject(method = "onSpawnWithEgg", at = @At("RETURN"))
	private void healLeader(IEntityLivingData data, CallbackInfoReturnable<IEntityLivingData> cir) {
		if (etfuturum$isModern()) {
			setHealth(getMaxHealth());
		}
	}

	@ModifyExpressionValue(method = "dropRareDrop", at = @At(value = "FIELD", target = "Lnet/minecraft/init/Items;potato:Lnet/minecraft/item/Item;"))
	private Item bakePotato(Item potato) {
		return isBurning() && etfuturum$isModern() ? Items.baked_potato : potato;
	}

	@Override
	protected void dropFewItems(boolean hitByPlayer, int looting) {
		super.dropFewItems(hitByPlayer, looting);
		if (getClass() == (Class<?>) EntityZombie.class && ZombieTasks.isOnZombieHorse(this)) {
			int count = rand.nextInt(2) + rand.nextInt(looting + 1);
			if (count > 0) {
				entityDropItem(new ItemStack(Blocks.red_mushroom, count), 0);
			}
		}
	}
}
