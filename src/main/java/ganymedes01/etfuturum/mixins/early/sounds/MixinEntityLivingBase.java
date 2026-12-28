package ganymedes01.etfuturum.mixins.early.sounds;

import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.core.utils.EquipSounds;
import ganymedes01.etfuturum.core.utils.EquipmentSlots;
import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mobs and armor stands make the same sounds as players when they put armor on. Those of players are in ServerEventHandler.
 */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase extends Entity {

	public MixinEntityLivingBase(World world) {
		super(world);
	}

	@Inject(method = "onUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityTracker;func_151247_a(Lnet/minecraft/entity/Entity;Lnet/minecraft/network/Packet;)V"))
	private void playEquipSound(CallbackInfo ci, @Local(ordinal = 1) int slot, @Local(ordinal = 0) ItemStack last, @Local(ordinal = 1) ItemStack current) {
		if (slot == EquipmentSlots.HAND || current == null || ticksExisted <= 1 || !ModernMobs.isKnown(this)
				|| EquipmentSlots.getArmorSlot(current, (EntityLivingBase) (Object) this) != slot) {
			return;
		}
		String sound = EquipSounds.getSound(last, current);
		if (sound != null) {
			worldObj.playSoundAtEntity(this, sound, 1, 1);
		}
	}
}
