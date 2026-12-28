package ganymedes01.etfuturum.mixins.early.mobequipment;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.core.utils.EquipmentSlots;
import ganymedes01.etfuturum.enchantment.Curse;
import ganymedes01.etfuturum.entities.MobEquipment;
import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.AchievementList;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import java.util.List;

@Mixin(EntityLiving.class)
public abstract class MixinEntityLiving extends EntityLivingBase {

	@Unique
	private static final float ALWAYS_DROPPED = 2;

	@Shadow
	protected float[] equipmentDropChances;

	@Shadow
	private boolean persistenceRequired;

	protected MixinEntityLiving(World world) {
		super(world);
	}

	@Unique
	private boolean etfuturum$isModern() {
		return ModernMobs.isKnown(this);
	}

	/* What they spawn with */

	@ModifyArg(method = "addRandomArmor", at = @At(value = "INVOKE", target = "Ljava/util/Random;nextInt(I)I", remap = false))
	private int addTier(int tiers) {
		return etfuturum$isModern() && MobEquipment.hasCopper() ? tiers + 1 : tiers;
	}

	@ModifyConstant(method = "addRandomArmor", constant = @Constant(floatValue = 0.095F))
	private float improveArmor(float chance) {
		return etfuturum$isModern() && MobEquipment.hasCopper() ? 0.1087F : chance;
	}

	@WrapOperation(method = "addRandomArmor", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLiving;getArmorItemForSlot(II)Lnet/minecraft/item/Item;"))
	private Item wearCopper(int slot, int tier, Operation<Item> original) {
		return etfuturum$isModern() && MobEquipment.hasCopper() ? MobEquipment.getArmor(slot, tier) : original.call(slot, tier);
	}

	/* What they drop */

	@ModifyExpressionValue(method = "dropEquipment", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLiving;getEquipmentInSlot(I)Lnet/minecraft/item/ItemStack;"))
	private ItemStack keepCursed(ItemStack stack) {
		return Curse.vanishes(stack) ? null : stack;
	}

	@WrapOperation(method = "dropEquipment", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;setItemDamage(I)V"))
	private void useDrop(ItemStack stack, int damage, Operation<Void> original) {
		original.call(stack, etfuturum$isModern() ? MobEquipment.getDropDamage(stack, rand) : damage);
	}

	/* What they take */

	@WrapOperation(method = "onLivingUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLiving;canPickUpLoot()Z"))
	private boolean takeBetterItems(EntityLiving mob, Operation<Boolean> original) {
		if (!original.call(mob)) {
			return false;
		}
		if (!etfuturum$isModern()) {
			return true;
		}
		if (isEntityAlive() && !dead && worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing")) {
			etfuturum$takeItems(mob);
		}
		return false;
	}

	@Unique
	@SuppressWarnings("unchecked")
	private void etfuturum$takeItems(EntityLiving mob) {
		for (EntityItem item : (List<EntityItem>) worldObj.getEntitiesWithinAABB(EntityItem.class, boundingBox.expand(1, 0, 1))) {
			if (item.isDead || item.delayBeforeCanPickup > 0 || item.getEntityItem() == null) {
				continue;
			}
			int slot = MobEquipment.getSlotFor(mob, item.getEntityItem());
			if (slot == EquipmentSlots.NONE) {
				continue;
			}
			ItemStack old = getEquipmentInSlot(slot);
			if (old != null && Math.max(rand.nextFloat() - 0.1F, 0) < equipmentDropChances[slot]) {
				entityDropItem(old, 0);
			}
			if (item.getEntityItem().getItem() == Items.diamond && item.func_145800_j/*getThrower*/() != null) {
				EntityPlayer thrower = worldObj.getPlayerEntityByName(item.func_145800_j/*getThrower*/());
				if (thrower != null) {
					thrower.triggerAchievement(AchievementList.field_150966_x/*diamondsToYou*/);
				}
			}
			setCurrentItemOrArmor(slot, MobEquipment.take(mob, item, slot));
			equipmentDropChances[slot] = ALWAYS_DROPPED;
			persistenceRequired = true;
		}
	}
}
