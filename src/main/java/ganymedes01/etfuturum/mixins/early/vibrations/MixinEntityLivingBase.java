package ganymedes01.etfuturum.mixins.early.vibrations;

import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.core.utils.EquipmentSlots;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase extends Entity {

	public MixinEntityLivingBase(World world) {
		super(world);
	}

	@Shadow
	public abstract ItemStack getEquipmentInSlot(int slot);

	/**
	 * Unlike players, mobs also make a vibration when the item in their hand changes.
	 */
	@Inject(method = "onUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityTracker;func_151247_a(Lnet/minecraft/entity/Entity;Lnet/minecraft/network/Packet;)V"))
	private void emitEquip(CallbackInfo ci, @Local(ordinal = 0) ItemStack last, @Local(ordinal = 1) ItemStack current) {
		if (ticksExisted <= 1 || (Entity) this instanceof EntityPlayer || last != null && current != null && last.getItem() == current.getItem()) {
			return;
		}
		boolean isArmor = current != null && EquipmentSlots.getArmorSlot(current, (EntityLivingBase) (Object) this) != EquipmentSlots.NONE;
		VibrationManager.emit(isArmor ? VibrationEvent.EQUIP : VibrationEvent.UNEQUIP, this);
	}
}
