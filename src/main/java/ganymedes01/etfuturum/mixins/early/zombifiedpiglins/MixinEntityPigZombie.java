package ganymedes01.etfuturum.mixins.early.zombifiedpiglins;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ducks.IZombifiedPiglin;
import ganymedes01.etfuturum.entities.PiglinItems;
import ganymedes01.etfuturum.entities.ZombifiedPiglinMind;
import ganymedes01.etfuturum.entities.ai.HazardPathNavigator;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Only for zombie pigmen themselves, mobs of other mods that extend them keep what they do.
 */
@Mixin(EntityPigZombie.class)
public abstract class MixinEntityPigZombie extends EntityZombie implements IZombifiedPiglin {

	@Unique
	private static final int etfuturum$BABY = 12;
	@Unique
	private static final int etfuturum$AGGRESSIVE = 20;

	@Unique
	private ZombifiedPiglinMind etfuturum$mind;

	protected MixinEntityPigZombie(World world) {
		super(world);
	}

	@Unique
	private boolean etfuturum$isModern() {
		return (Class<?>) getClass() == EntityPigZombie.class;
	}

	@Override
	public ZombifiedPiglinMind etfuturum$getMind() {
		return etfuturum$mind;
	}

	@Override
	public boolean etfuturum$isAggressive() {
		return etfuturum$isModern() && dataWatcher.getWatchableObjectByte(etfuturum$AGGRESSIVE) != 0;
	}

	@Override
	public void etfuturum$setAggressive(boolean aggressive) {
		dataWatcher.updateObject(etfuturum$AGGRESSIVE, (byte) (aggressive ? 1 : 0));
	}

	@Override
	public void etfuturum$playAngrySound() {
		playSound(etfuturum$getSound("angry"), getSoundVolume() * 2, getSoundPitch() * 1.8F);
	}

	@Unique
	private static String etfuturum$getSound(String sound) {
		return Reference.MCAssetVer + ":entity.zombified_piglin." + sound;
	}

	@Inject(method = "<init>", at = @At("RETURN"))
	private void becomeModern(World world, CallbackInfo ci) {
		if (!etfuturum$isModern()) {
			return;
		}
		etfuturum$mind = new ZombifiedPiglinMind((EntityPigZombie) (Object) this);
		navigator = new HazardPathNavigator(this, world, HazardPathNavigator.Hazard.LAVA);
		navigator.setBreakDoors(true);
		etfuturum$mind.addTasks();
		func_146071_k/*setChildSize*/(isChild());
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		if (etfuturum$isModern()) {
			dataWatcher.addObject(etfuturum$AGGRESSIVE, (byte) 0);
		}
	}

	@Inject(method = "applyEntityAttributes", at = @At("RETURN"))
	private void setModernAttributes(CallbackInfo ci) {
		if (etfuturum$isModern()) {
			getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(ZombifiedPiglinMind.SPEED);
			getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(ZombifiedPiglinMind.FOLLOW_RANGE);
		}
	}

	@Inject(method = "isAIEnabled", at = @At("HEAD"), cancellable = true)
	private void useTasks(CallbackInfoReturnable<Boolean> cir) {
		if (etfuturum$isModern()) {
			cir.setReturnValue(true);
		}
	}

	/* Size */

	@Override
	public void func_146071_k/*setChildSize*/(boolean isBaby) {
		if (!etfuturum$isModern()) {
			super.func_146071_k/*setChildSize*/(isBaby);
			return;
		}
		if (isBaby) {
			setSize(0.49F, 0.98F);
		} else {
			setSize(0.6F, 1.95F);
		}
		func_146069_a/*multiplySize*/(1);
	}

	@Override
	public void func_145781_i/*onDataChange*/(int id) {
		super.func_145781_i/*onDataChange*/(id);
		if (id == etfuturum$BABY && worldObj != null && worldObj.isRemote && etfuturum$isModern()) {
			func_146071_k/*setChildSize*/(isChild());
		}
	}

	@Override
	public float getEyeHeight() {
		return etfuturum$isModern() ? isChild() ? 0.78F : 1.79F : super.getEyeHeight();
	}

	/* Anger */

	/**
	 * Other mods may still tell it whom to attack in the old way.
	 */
	@Inject(method = "onUpdate", at = @At("HEAD"))
	private void useOldTarget(CallbackInfo ci) {
		if (etfuturum$mind != null && entityToAttack != null && !worldObj.isRemote) {
			if (entityToAttack instanceof EntityLivingBase target && target.isEntityAlive()) {
				setAttackTarget(target);
			}
			entityToAttack = null;
		}
	}

	@Override
	protected void updateAITasks() {
		if (etfuturum$mind != null) {
			etfuturum$mind.update();
		}
		super.updateAITasks();
	}

	@Override
	public void setAttackTarget(EntityLivingBase target) {
		if (etfuturum$mind != null) {
			etfuturum$mind.onNewTarget(target);
		}
		super.setAttackTarget(target);
	}

	@Inject(method = "attackEntityFrom", at = @At("HEAD"), cancellable = true)
	private void onlyTellOthersThatSeeIt(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
		if (etfuturum$mind != null) {
			boolean wasHurt = super.attackEntityFrom(source, amount);
			//It has a task for that
			entityToAttack = null;
			cir.setReturnValue(wasHurt);
		}
	}

	@Override
	public boolean attackEntityAsMob(Entity target) {
		if (etfuturum$mind == null) {
			return super.attackEntityAsMob(target);
		}
		swingItem();
		return PiglinItems.hitWithWeapon(this, () -> etfuturum$attack(target));
	}

	@Unique
	private boolean etfuturum$attack(Entity target) {
		return super.attackEntityAsMob(target);
	}

	/* Saving */

	@Inject(method = "writeEntityToNBT", at = @At("RETURN"))
	private void writeMind(NBTTagCompound nbt, CallbackInfo ci) {
		if (etfuturum$mind != null) {
			etfuturum$mind.write(nbt);
		}
	}

	@Inject(method = "readEntityFromNBT", at = @At("RETURN"))
	private void readMind(NBTTagCompound nbt, CallbackInfo ci) {
		if (etfuturum$mind != null) {
			etfuturum$mind.read(nbt);
		}
	}

	/* Spawning */

	@Inject(method = "getCanSpawnHere", at = @At("RETURN"), cancellable = true)
	private void avoidNetherWart(CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValueZ() && etfuturum$mind != null && ModBlocks.NETHER_WART.isEnabled()
				&& worldObj.getBlock(MathHelper.floor_double(posX), MathHelper.floor_double(boundingBox.minY) - 1, MathHelper.floor_double(posZ)) == ModBlocks.NETHER_WART.get()) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "addRandomArmor", at = @At("HEAD"), cancellable = true)
	private void addModernWeapon(CallbackInfo ci) {
		if (etfuturum$mind != null) {
			setCurrentItemOrArmor(0, ZombifiedPiglinMind.getRandomWeapon(rand));
			ci.cancel();
		}
	}

	/* Drops */

	@Inject(method = "dropFewItems", at = @At("HEAD"), cancellable = true)
	private void dropModernItems(boolean hitByPlayer, int looting, CallbackInfo ci) {
		if (etfuturum$mind == null) {
			return;
		}
		dropItem(Items.rotten_flesh, rand.nextInt(2) + Math.round(rand.nextFloat() * looting));
		dropItem(Items.gold_nugget, rand.nextInt(2) + Math.round(rand.nextFloat() * looting));
		if (hitByPlayer && rand.nextFloat() < 0.025F + 0.01F * looting) {
			dropItem(Items.gold_ingot, 1);
		}
		ci.cancel();
	}

	@Inject(method = "dropRareDrop", at = @At("HEAD"), cancellable = true)
	private void dropNothingElse(int looting, CallbackInfo ci) {
		if (etfuturum$mind != null) {
			ci.cancel();
		}
	}

	/* Sounds */

	@Inject(method = "getLivingSound", at = @At("HEAD"), cancellable = true)
	private void getModernLivingSound(CallbackInfoReturnable<String> cir) {
		if (etfuturum$mind != null) {
			cir.setReturnValue(etfuturum$getSound(etfuturum$mind.isAngry() ? "angry" : "ambient"));
		}
	}

	@Inject(method = "getHurtSound", at = @At("HEAD"), cancellable = true)
	private void getModernHurtSound(CallbackInfoReturnable<String> cir) {
		if (etfuturum$mind != null) {
			cir.setReturnValue(etfuturum$getSound("hurt"));
		}
	}

	@Inject(method = "getDeathSound", at = @At("HEAD"), cancellable = true)
	private void getModernDeathSound(CallbackInfoReturnable<String> cir) {
		if (etfuturum$mind != null) {
			cir.setReturnValue(etfuturum$getSound("death"));
		}
	}
}
