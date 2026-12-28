package ganymedes01.etfuturum.mixins.early.wolves;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import ganymedes01.etfuturum.entities.DyeMixing;
import ganymedes01.etfuturum.entities.EntityArmourStand;
import ganymedes01.etfuturum.entities.INeutralMob;
import ganymedes01.etfuturum.entities.MobDyes;
import ganymedes01.etfuturum.entities.ModernMobs;
import ganymedes01.etfuturum.entities.ai.NeutralAnger;
import ganymedes01.etfuturum.entities.ai.WolfTasks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemSoup;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityWolf.class)
public abstract class MixinEntityWolf extends EntityTameable implements INeutralMob {

	@Unique
	private static final double etfuturum$TAMED_HEALTH = 40;
	@Unique
	private static final int etfuturum$DAMAGE = 4;
	@Unique
	private static final float etfuturum$WHINE_HEALTH = 20;
	@Unique
	private static final int etfuturum$HEALING = 2;
	@Unique
	private static final int etfuturum$COLORS = 15;

	@Unique
	private NeutralAnger etfuturum$anger;

	protected MixinEntityWolf(World world) {
		super(world);
	}

	@Shadow
	public abstract boolean isAngry();

	@Shadow
	public abstract void setAngry(boolean angry);

	@Shadow
	public abstract int getCollarColor();

	@Shadow
	public abstract void setCollarColor(int color);

	@Override
	public NeutralAnger etfuturum$getAnger() {
		return etfuturum$anger;
	}

	@Inject(method = "<init>", at = @At("RETURN"))
	private void changeTasks(World world, CallbackInfo ci) {
		if (ModernMobs.isKnown(this)) {
			etfuturum$anger = new NeutralAnger(this);
			WolfTasks.addTo((EntityWolf) (Object) this, etfuturum$anger);
		}
	}

	@Inject(method = "setTamed", at = @At("RETURN"))
	private void makeStronger(boolean tamed, CallbackInfo ci) {
		if (tamed && ModernMobs.isKnown(this)) {
			getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(etfuturum$TAMED_HEALTH);
		}
	}

	@Inject(method = "onLivingUpdate", at = @At("RETURN"))
	private void updateAnger(CallbackInfo ci) {
		if (etfuturum$anger != null && !worldObj.isRemote) {
			etfuturum$anger.update();
			if (isAngry() != etfuturum$anger.isAngry()) {
				setAngry(!isAngry());
			}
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
		}
	}

	/**
	 * They took only half of the damage from other mobs.
	 */
	@ModifyExpressionValue(method = "attackEntityFrom", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/DamageSource;getEntity()Lnet/minecraft/entity/Entity;"))
	private Entity takeFullDamage(Entity attacker) {
		return ModernMobs.isKnown(this) ? null : attacker;
	}

	@ModifyConstant(method = "attackEntityAsMob", constant = @Constant(intValue = 2))
	private int hitHarder(int damage) {
		return ModernMobs.isKnown(this) ? etfuturum$DAMAGE : damage;
	}

	@ModifyConstant(method = "getLivingSound", constant = @Constant(floatValue = 10.0F))
	private float whineSooner(float health) {
		return ModernMobs.isKnown(this) ? etfuturum$WHINE_HEALTH : health;
	}

	/**
	 * Is the health of those that were just tamed, too.
	 */
	@ModifyConstant(method = "interact", constant = @Constant(floatValue = 20.0F))
	private float healFully(float health) {
		return ModernMobs.isKnown(this) ? getMaxHealth() : health;
	}

	@WrapMethod(method = "interact")
	private boolean giveBowlBack(EntityPlayer player, Operation<Boolean> original) {
		ItemStack held = player.getHeldItem();
		boolean used = original.call(player);
		if (held != null && held.stackSize <= 0 && held.getItem() instanceof ItemSoup && player.getHeldItem() == null && ModernMobs.isKnown(this)) {
			player.inventory.setInventorySlotContents(player.inventory.currentItem, new ItemStack(Items.bowl));
		}
		return used;
	}

	@Inject(method = "interact", at = @At("HEAD"), cancellable = true)
	private void feed(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
		ItemStack held = player.getHeldItem();
		if (held == null || !ModernMobs.isKnown(this)) {
			return;
		}
		if (held.getItem() instanceof ItemSoup && isBreedingItem(held) && getGrowingAge() == 0 && !isInLove() && (!isTamed() || getHealth() >= getMaxHealth())) {
			etfuturum$consume(player, held);
			func_146082_f/*setInLove*/(player);
			cir.setReturnValue(true);
			return;
		}
		if (!isTamed()) {
			return;
		}
		if (held.getItem() == Items.dye || MobDyes.getColor(held) >= 0) {
			etfuturum$dyeCollar(player, held, cir);
			return;
		}
		if (!isBreedingItem(held) || !(held.getItem() instanceof ItemFood food) || getHealth() >= getMaxHealth()) {
			return;
		}
		heal(food.func_150905_g/*getHealAmount*/(held) * etfuturum$HEALING);
		playSound("random.eat", 1.0F, 1.0F + (rand.nextFloat() - rand.nextFloat()) * 0.2F);
		etfuturum$consume(player, held);
		cir.setReturnValue(true);
	}

	@Unique
	private void etfuturum$dyeCollar(EntityPlayer player, ItemStack dye, CallbackInfoReturnable<Boolean> cir) {
		int color = func_152114_e/*isOwner*/(player) ? MobDyes.getColor(dye) : -1;
		if (color >= 0 && color != getCollarColor()) {
			if (!worldObj.isRemote) {
				setCollarColor(color);
				MobDyes.playSound(this);
				etfuturum$consume(player, dye);
			}
			cir.setReturnValue(true);
		} else {
			etfuturum$sit(player);
			cir.setReturnValue(func_152114_e/*isOwner*/(player) || super.interact(player));
		}
	}

	@Unique
	private void etfuturum$sit(EntityPlayer player) {
		if (func_152114_e/*isOwner*/(player) && !worldObj.isRemote) {
			aiSit.setSitting(!isSitting());
			isJumping = false;
			setPathToEntity(null);
			setTarget(null);
			setAttackTarget(null);
		}
	}

	@Unique
	private static void etfuturum$consume(EntityPlayer player, ItemStack stack) {
		if (!player.capabilities.isCreativeMode && --stack.stackSize <= 0) {
			player.inventory.setInventorySlotContents(player.inventory.currentItem, stack.getItem() instanceof ItemSoup ? new ItemStack(Items.bowl) : null);
		}
	}

	/**
	 * Nothing else happens with the item in the hand when it sits down or stands up.
	 */
	@ModifyReturnValue(method = "interact", at = @At("RETURN"))
	private boolean answerOwner(boolean used, EntityPlayer player) {
		if (used || !isTamed() || !func_152114_e/*isOwner*/(player) || !ModernMobs.isKnown(this)) {
			return used;
		}
		ItemStack held = player.getHeldItem();
		if (held != null) {
			//Other mods have items for mobs
			held.interactWithEntity(player, this);
		}
		return true;
	}

	@ModifyReturnValue(method = "isBreedingItem", at = @At("RETURN"))
	private boolean eatMore(boolean isFood, ItemStack stack) {
		if (isFood || stack == null || !ModernMobs.isKnown(this)) {
			return isFood;
		}
		Item item = stack.getItem();
		return item == Items.fish || item == Items.cooked_fished || Item.itemRegistry.getNameForObject(item).endsWith(":rabbit_stew");
	}

	/**
	 * @param owner Who wants it to attack
	 */
	@ModifyReturnValue(method = "func_142018_a"/*shouldAttackEntity*/, at = @At("RETURN"))
	private boolean leaveOthersAlone(boolean attacks, EntityLivingBase target, EntityLivingBase owner) {
		if (!attacks || !ModernMobs.isKnown(this)) {
			return attacks;
		}
		return !(target instanceof EntityArmourStand) && (target instanceof EntityWolf || !(target instanceof EntityTameable pet && pet.isTamed()));
	}

	@Inject(method = "createChild(Lnet/minecraft/entity/EntityAgeable;)Lnet/minecraft/entity/passive/EntityWolf;", at = @At("RETURN"))
	private void mixCollars(EntityAgeable mate, CallbackInfoReturnable<EntityWolf> cir) {
		EntityWolf child = cir.getReturnValue();
		if (child != null && child.isTamed() && mate instanceof EntityWolf other && ModernMobs.isKnown(this)) {
			child.setHealth(child.getMaxHealth());
			child.setCollarColor(etfuturum$COLORS - DyeMixing.mix(worldObj, etfuturum$COLORS - getCollarColor(), etfuturum$COLORS - other.getCollarColor()));
		}
	}

	@Override
	public boolean allowLeashing() {
		return super.allowLeashing() && !(ModernMobs.isKnown(this) && isAngry());
	}
}
