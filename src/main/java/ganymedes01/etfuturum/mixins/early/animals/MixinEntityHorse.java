package ganymedes01.etfuturum.mixins.early.animals;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.entities.HorseBreeding;
import ganymedes01.etfuturum.entities.ai.EntityAITemptWith;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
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
	private static final int etfuturum$SKELETON = 4;

	@Shadow
	@Final
	private static IAttribute horseJumpStrength;

	protected MixinEntityHorse(World world) {
		super(world);
	}

	@Shadow
	public abstract int getHorseType();

	@Shadow
	public abstract boolean func_110256_cu/*isUndead*/();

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
}
