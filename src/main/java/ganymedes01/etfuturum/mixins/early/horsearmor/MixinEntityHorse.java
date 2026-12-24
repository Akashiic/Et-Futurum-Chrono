package ganymedes01.etfuturum.mixins.early.horsearmor;

import ganymedes01.etfuturum.items.ItemHorseArmor;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

/**
 * Horses wear leather, copper and netherite. The color of leather is synced with the kind of armor.
 */
@Mixin(EntityHorse.class)
public abstract class MixinEntityHorse extends EntityAnimal {

	@Unique
	private static final UUID etfuturum$ARMOR_MODIFIER = UUID.fromString("9d3c1f3c-52a1-4c0c-9a42-6f1f1d1f0f57");

	protected MixinEntityHorse(World world) {
		super(world);
	}

	@Shadow
	public abstract boolean isTame();

	@Shadow
	public abstract void makeHorseRearWithSound();

	@Shadow
	public abstract void openGUI(EntityPlayer player);

	@Shadow
	public abstract int func_110241_cb();

	@Inject(method = "func_146085_a", at = @At("HEAD"), cancellable = true)
	private static void acceptNewArmor(Item item, CallbackInfoReturnable<Boolean> cir) {
		if (item instanceof ItemHorseArmor) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "getHorseArmorIndex", at = @At("HEAD"), cancellable = true)
	private void getNewArmorIndex(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
		if (stack != null && stack.getItem() instanceof ItemHorseArmor) {
			cir.setReturnValue(ItemHorseArmor.getSyncedValue(stack));
		}
	}

	@Inject(method = "func_110241_cb", at = @At("RETURN"), cancellable = true)
	private void hideColor(CallbackInfoReturnable<Integer> cir) {
		int index = cir.getReturnValueI() & 0xFF;
		if (ItemHorseArmor.Type.fromIndex(index) != null) {
			cir.setReturnValue(index);
		}
	}

	@Inject(method = "getTotalArmorValue", at = @At("HEAD"), cancellable = true)
	private void getNewArmorValue(CallbackInfoReturnable<Integer> cir) {
		ItemHorseArmor.Type type = ItemHorseArmor.Type.fromIndex(func_110241_cb());
		if (type != null) {
			cir.setReturnValue(type.protection);
		}
	}

	@Inject(method = "func_146086_d", at = @At("TAIL"))
	private void resistKnockback(ItemStack stack, CallbackInfo ci) {
		IAttributeInstance attribute = getEntityAttribute(SharedMonsterAttributes.knockbackResistance);
		AttributeModifier old = attribute.getModifier(etfuturum$ARMOR_MODIFIER);
		if (old != null) {
			attribute.removeModifier(old);
		}
		if (stack != null && stack.getItem() instanceof ItemHorseArmor) {
			double resistance = ((ItemHorseArmor) stack.getItem()).getType().knockbackResistance;
			if (resistance > 0) {
				attribute.applyModifier(new AttributeModifier(etfuturum$ARMOR_MODIFIER, "Horse armor", resistance, 0));
			}
		}
	}

	@Inject(method = "interact", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/passive/EntityHorse;func_110259_cr()Z", ordinal = 0), cancellable = true)
	private void openForNewArmor(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
		EntityHorse horse = (EntityHorse) (Object) this;
		if (horse.func_110259_cr() && player.inventory.getCurrentItem().getItem() instanceof ItemHorseArmor) {
			if (isTame()) {
				openGUI(player);
			} else {
				makeHorseRearWithSound();
			}
			cir.setReturnValue(true);
		}
	}
}
