package ganymedes01.etfuturum.mixins.early.animals;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.entities.FallRules;
import ganymedes01.etfuturum.entities.HorseBreeding;
import ganymedes01.etfuturum.entities.ModernMobs;
import ganymedes01.etfuturum.entities.ai.EntityAITemptWith;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.AnimalChest;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(EntityHorse.class)
public abstract class MixinEntityHorse extends EntityAnimal {

	@Unique
	private static final double etfuturum$TEMPT_SPEED = 1.25D;
	@Unique
	private static final int etfuturum$WHEAT_GROWTH = 20;
	@Unique
	private static final int etfuturum$DONKEY = 1;
	@Unique
	private static final int etfuturum$MULE = 2;
	@Unique
	private static final int etfuturum$ZOMBIE = 3;
	@Unique
	private static final int etfuturum$SKELETON = 4;
	@Unique
	private static final int etfuturum$SADDLE_SLOT = 0;
	@Unique
	private static final int etfuturum$ARMOR_SLOT = 1;
	@Unique
	private static final float etfuturum$SAFE_FALL = 6;
	@Unique
	private static final float etfuturum$FALL_DAMAGE = 0.5F;
	/** Out of the weights of both in newer versions. */
	@Unique
	private static final int etfuturum$PLAINS_DONKEY_CHANCE = 6;
	@Unique
	private static final int etfuturum$SAVANNA_DONKEY_CHANCE = 2;
	/** The rare variants of biomes have their number and this one. */
	@Unique
	private static final int etfuturum$MUTATED = 128;
	@Unique
	private static final float etfuturum$FOAL_CHANCE = 0.05F;
	@Unique
	private static final float etfuturum$BABY_DONKEY_CHANCE = 0.2F;

	@Shadow
	@Final
	private static IAttribute horseJumpStrength;
	@Shadow
	public AnimalChest horseChest;

	protected MixinEntityHorse(World world) {
		super(world);
	}

	@Shadow
	public abstract int getHorseType();

	@Shadow
	public abstract boolean func_110256_cu/*isUndead*/();

	@Shadow
	public abstract boolean isTame();

	@Shadow
	public abstract boolean isAdultHorse();

	@Shadow
	public abstract boolean isRearing();

	@Shadow
	public abstract boolean func_110259_cr/*canWearArmor*/();

	@Unique
	private boolean etfuturum$isModern() {
		return (Class<?>) getClass() == EntityHorse.class;
	}

	@Inject(method = "<init>", at = @At("RETURN"))
	private void addTempting(World world, CallbackInfo ci) {
		if (etfuturum$isModern()) {
			tasks.addTask(3, new EntityAITemptWith(this, etfuturum$TEMPT_SPEED, stack -> !func_110256_cu/*isUndead*/() && (stack.getItem() == Items.golden_carrot || stack.getItem() == Items.golden_apple)));
		}
	}

	/**
	 * They only walked up whole blocks with a rider.
	 */
	@ModifyConstant(method = "moveEntityWithHeading", constant = @Constant(floatValue = 0.5F, ordinal = 2))
	private float stepHigher(float height) {
		return etfuturum$isModern() ? 1 : height;
	}

	/**
	 * Bread isn't food for horses anymore.
	 */
	@ModifyExpressionValue(method = "interact", at = @At(value = "FIELD", target = "Lnet/minecraft/init/Items;bread:Lnet/minecraft/item/Item;"))
	private Item refuseBread(Item bread) {
		return etfuturum$isModern() ? null : bread;
	}

	/**
	 * Carrots are like apples.
	 */
	@ModifyExpressionValue(method = "interact", at = @At(value = "FIELD", target = "Lnet/minecraft/init/Items;apple:Lnet/minecraft/item/Item;"))
	private Item eatCarrots(Item apple, @Local(argsOnly = true) EntityPlayer player) {
		ItemStack held = player.getHeldItem();
		return etfuturum$isModern() && held != null && held.getItem() == Items.carrot ? Items.carrot : apple;
	}

	@ModifyConstant(method = "interact", constant = @Constant(intValue = 60, ordinal = 0), slice = @Slice(from = @At(value = "FIELD", target = "Lnet/minecraft/init/Items;wheat:Lnet/minecraft/item/Item;")))
	private int growLess(int growth) {
		return etfuturum$isModern() ? etfuturum$WHEAT_GROWTH : growth;
	}

	/**
	 * Those that are already in love don't take more golden food.
	 */
	@ModifyExpressionValue(method = "interact", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/passive/EntityHorse;getGrowingAge()I"))
	private int isReady(int age) {
		return etfuturum$isModern() && isInLove() ? 1 : age;
	}

	@Inject(method = "createChild", at = @At("RETURN"))
	private void inherit(EntityAgeable mate, CallbackInfoReturnable<EntityAgeable> cir) {
		if (etfuturum$isModern() && mate instanceof EntityHorse && cir.getReturnValue() instanceof EntityHorse foal) {
			foal.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(HorseBreeding.getValue(this, mate, SharedMonsterAttributes.maxHealth, 15, 30, rand));
			foal.getEntityAttribute(horseJumpStrength).setBaseValue(HorseBreeding.getValue(this, mate, horseJumpStrength, 0.4D, 1, rand));
			foal.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(HorseBreeding.getValue(this, mate, SharedMonsterAttributes.movementSpeed, 0.1125D, 0.3375D, rand));
		}
	}

	/**
	 * Skeleton horses carry their rider through water.
	 */
	@Override
	public boolean shouldDismountInWater(Entity rider) {
		return super.shouldDismountInWater(rider) && !(etfuturum$isModern() && getHorseType() == etfuturum$SKELETON);
	}

	/**
	 * Skeleton horses don't swim.
	 */
	@Override
	public void setJumping(boolean jumps) {
		super.setJumping(jumps && !(isInWater() && etfuturum$isModern() && getHorseType() == etfuturum$SKELETON));
	}

	/**
	 * Saddles and armor go on it, instead of opening its inventory.
	 */
	@Inject(method = "interact", at = @At("HEAD"), cancellable = true)
	private void equip(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
		ItemStack held = player.inventory.getCurrentItem();
		if (held == null || !etfuturum$isModern() || riddenByEntity != null || player.isSneaking() && isAdultHorse() || !isEntityAlive()) {
			return;
		}
		boolean isArmor = func_110259_cr/*canWearArmor*/() && EntityHorse.func_146085_a/*isHorseArmor*/(held.getItem());
		boolean isSaddle = held.getItem() == Items.saddle;
		if (!isArmor && !isSaddle || !isTame() && !(isSaddle && getHorseType() == etfuturum$SKELETON)) {
			return;
		}
		boolean hasSaddle = horseChest.getStackInSlot(etfuturum$SADDLE_SLOT) != null;
		//Foals wear saddles, but no armor
		if (!isAdultHorse() && (isArmor || hasSaddle || getHorseType() == etfuturum$DONKEY || getHorseType() == etfuturum$MULE)) {
			cir.setReturnValue(false);
			return;
		}
		if (!worldObj.isRemote) {
			int slot = isArmor ? etfuturum$ARMOR_SLOT : etfuturum$SADDLE_SLOT;
			if (horseChest.getStackInSlot(slot) != null) {
				player.rotationYaw = rotationYaw;
				player.rotationPitch = rotationPitch;
				player.mountEntity(this);
			} else {
				ItemStack equipment = held.copy();
				equipment.stackSize = 1;
				horseChest.setInventorySlotContents(slot, equipment);
				if (!player.capabilities.isCreativeMode && --held.stackSize <= 0) {
					player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
				}
			}
		}
		cir.setReturnValue(true);
	}

	/**
	 * Nobody gets on it with food in the hand.
	 */
	@Inject(method = "interact", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/passive/EntityHorse;func_110237_h(Lnet/minecraft/entity/player/EntityPlayer;)V"), cancellable = true)
	private void refuseFood(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
		ItemStack held = player.inventory.getCurrentItem();
		if (held != null && etfuturum$isModern() && getHorseType() <= etfuturum$MULE && etfuturum$isFood(held.getItem())) {
			cir.setReturnValue(false);
		}
	}

	@Unique
	private static boolean etfuturum$isFood(Item item) {
		return item == Items.wheat || item == Items.sugar || item == Items.apple || item == Items.carrot || item == Items.golden_carrot || item == Items.golden_apple
				|| item == Item.getItemFromBlock(Blocks.hay_block);
	}

	@ModifyReturnValue(method = "func_110259_cr", at = @At("RETURN"))
	private boolean armorZombies(boolean canWearArmor) {
		return canWearArmor || ConfigEntities.enableZombieHorses && etfuturum$isModern() && getHorseType() == etfuturum$ZOMBIE;
	}

	@Inject(method = "makeHorseRearWithSound", at = @At("HEAD"), cancellable = true)
	private void rearOnce(CallbackInfo ci) {
		if (etfuturum$isModern() && isRearing()) {
			ci.cancel();
		}
	}

	/**
	 * It made no sound without moving forward.
	 */
	@Inject(method = "moveEntityWithHeading", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/passive/EntityHorse;setHorseJumping(Z)V", ordinal = 0))
	private void jumpLoudly(float strafe, float forward, CallbackInfo ci) {
		if (forward <= 0 && etfuturum$isModern()) {
			playSound("mob.horse.jump", 0.4F, 1);
		}
	}

	@ModifyConstant(method = "onInventoryChanged", constant = @Constant(floatValue = 0.5F))
	private float equipLoudly(float volume) {
		return ModernMobs.isKnown(this) ? 1 : volume;
	}

	/**
	 * Foals searched a way to the closest horse in every tick, and only follow their parents like other animals now.
	 */
	@ModifyExpressionValue(method = "onLivingUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/passive/EntityHorse;func_110205_ce()Z"))
	private boolean wanderFreely(boolean isBred) {
		return isBred && !ModernMobs.isKnown(this);
	}

	@WrapOperation(method = "fall", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/MathHelper;ceiling_float_int(F)I"), require = 0)
	private int roundFallDamage(float damage, Operation<Integer> original, float distance) {
		return ModernMobs.isKnown(this) ? FallRules.getDamage(this, (distance - etfuturum$SAFE_FALL) * etfuturum$FALL_DAMAGE) : original.call(damage);
	}

	/**
	 * They are groups of their own in newer versions.
	 */
	@ModifyExpressionValue(method = "onSpawnWithEgg", at = @At(value = "INVOKE", target = "Ljava/util/Random;nextInt(I)I", ordinal = 1))
	private int spawnDonkeys(int original) {
		if (!etfuturum$isModern() || !ConfigEntities.enableModernSpawnLists) {
			return original;
		}
		if (!addedToChunk) {
			return 1; //They have an egg of their own
		}
		int biome = worldObj.getBiomeGenForCoords(MathHelper.floor_double(posX), MathHelper.floor_double(posZ)).biomeID & ~etfuturum$MUTATED;
		if (biome == BiomeGenBase.plains.biomeID) {
			return rand.nextInt(etfuturum$PLAINS_DONKEY_CHANCE);
		}
		return biome == BiomeGenBase.savanna.biomeID || biome == BiomeGenBase.savannaPlateau.biomeID ? rand.nextInt(etfuturum$SAVANNA_DONKEY_CHANCE) : original;
	}

	/**
	 * It falls as far as the horse, but without its strong legs.
	 */
	@WrapOperation(method = "fall", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z"))
	private boolean hurtRider(Entity rider, DamageSource source, float damage, Operation<Boolean> original, float distance) {
		if (!ModernMobs.isKnown(this) || !(rider instanceof EntityLivingBase)) {
			return original.call(rider, source, damage);
		}
		return original.call(rider, source, (float) FallRules.getRiderDamage((EntityLivingBase) rider, distance));
	}

	/**
	 * The first one of a group is never a foal.
	 */
	@ModifyExpressionValue(method = "onSpawnWithEgg", at = @At(value = "INVOKE", target = "Ljava/util/Random;nextInt(I)I", ordinal = 4))
	private int spawnFoals(int original, IEntityLivingData group) {
		if (!etfuturum$isModern()) {
			return original;
		}
		return group instanceof EntityHorse.GroupData && addedToChunk && rand.nextFloat() <= (getHorseType() == 0 ? etfuturum$FOAL_CHANCE : etfuturum$BABY_DONKEY_CHANCE) ? 0 : 1;
	}
}
