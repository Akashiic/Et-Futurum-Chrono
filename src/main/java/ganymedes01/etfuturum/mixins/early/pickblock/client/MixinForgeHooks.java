package ganymedes01.etfuturum.mixins.early.pickblock.client;

import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.client.PickBlock;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Hodgepodge does a part of this at the same place, the first one that finds the item wins.
 */
@Mixin(value = ForgeHooks.class, remap = false)
public class MixinForgeHooks {

	/**
	 * Entities can only be picked in creative mode otherwise.
	 */
	@Inject(method = "onPickBlock", at = @At(value = "RETURN", ordinal = 1), cancellable = true)
	private static void pickEntity(MovingObjectPosition target, EntityPlayer player, World world, CallbackInfoReturnable<Boolean> cir) {
		if (target.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY && target.entityHit != null) {
			ItemStack picked = target.entityHit.getPickedResult(target);
			if (picked != null && PickBlock.pickOwn(player, picked)) {
				cir.setReturnValue(true);
			}
		}
	}

	@Inject(method = "onPickBlock", at = @At(value = "RETURN", ordinal = 4), cancellable = true)
	private static void pickFromInventory(MovingObjectPosition target, EntityPlayer player, World world, CallbackInfoReturnable<Boolean> cir, @Local ItemStack picked) {
		if (PickBlock.pickOwn(player, picked)) {
			cir.setReturnValue(true);
		}
	}

	/**
	 * All packets are already sent then.
	 */
	@Inject(method = "onPickBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/InventoryPlayer;getFirstEmptyStack()I", remap = true), cancellable = true)
	private static void pickInCreative(MovingObjectPosition target, EntityPlayer player, World world, CallbackInfoReturnable<Boolean> cir, @Local ItemStack picked) {
		if (!PickBlock.pickOwn(player, picked)) {
			PickBlock.give(player, picked);
		}
		cir.setReturnValue(false);
	}
}
