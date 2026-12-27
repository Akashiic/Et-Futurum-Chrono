package ganymedes01.etfuturum.mixins.early.offhand;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import ganymedes01.etfuturum.ducks.IOffhandUser;
import ganymedes01.etfuturum.offhand.Offhand;
import ganymedes01.etfuturum.offhand.OffhandServer;
import ganymedes01.etfuturum.offhand.OffhandState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayer implements IOffhandUser {

	@Shadow
	public InventoryPlayer inventory;
	@Shadow
	private ItemStack itemInUse;
	@Unique
	private OffhandState etfuturum$offhandState;
	@Unique
	private boolean etfuturum$isTickingUse;

	@Override
	public OffhandState etfuturum$getOffhandState() {
		if (etfuturum$offhandState == null) {
			etfuturum$offhandState = new OffhandState();
		}
		return etfuturum$offhandState;
	}

	@Unique
	private EntityPlayer etfuturum$self() {
		return (EntityPlayer) (Object) this;
	}

	@Inject(method = "setItemInUse", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/player/EntityPlayer;itemInUse:Lnet/minecraft/item/ItemStack;", opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER))
	private void rememberHand(ItemStack stack, int duration, CallbackInfo ci) {
		etfuturum$getOffhandState().setUsing(Offhand.isSwapped(etfuturum$self()));
		if (etfuturum$self() instanceof EntityPlayerMP player) {
			OffhandServer.sendUse(player);
		}
	}

	@Inject(method = "clearItemInUse", at = @At("RETURN"))
	private void forgetHand(CallbackInfo ci) {
		etfuturum$getOffhandState().setUsing(false);
	}

	/**
	 * Only while the item is used, not for what the player does after that.
	 */
	@Inject(method = "onUpdate", at = @At(value = "INVOKE", target = "Lcpw/mods/fml/common/FMLCommonHandler;onPlayerPreTick(Lnet/minecraft/entity/player/EntityPlayer;)V", shift = At.Shift.AFTER, remap = false))
	private void beginUseTick(CallbackInfo ci) {
		if (itemInUse == null || !etfuturum$getOffhandState().isUsing()) {
			return;
		}
		etfuturum$isTickingUse = Offhand.begin(etfuturum$self());
		ItemStack held = inventory.getCurrentItem();
		if (etfuturum$isTickingUse && etfuturum$self().worldObj.isRemote && held != null && held != itemInUse && held.getItem() == itemInUse.getItem()) {
			//The server has sent it again
			itemInUse = held;
		}
	}

	@Inject(method = "onUpdate", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/player/EntityPlayer;xpCooldown:I", opcode = Opcodes.GETFIELD, ordinal = 0))
	private void endUseTick(CallbackInfo ci) {
		if (etfuturum$isTickingUse) {
			etfuturum$isTickingUse = false;
			Offhand.end(etfuturum$self());
		}
	}

	@WrapMethod(method = "stopUsingItem")
	private void stopWithOffhand(Operation<Void> original) {
		if (itemInUse != null && etfuturum$getOffhandState().isUsing()) {
			Offhand.run(etfuturum$self(), original::call);
		} else {
			original.call();
		}
	}

	@WrapMethod(method = "onItemUseFinish")
	private void finishWithOffhand(Operation<Void> original) {
		if (itemInUse != null && etfuturum$getOffhandState().isUsing()) {
			Offhand.run(etfuturum$self(), original::call);
		} else {
			original.call();
		}
	}

	@ModifyReturnValue(method = "interactWith", at = @At("RETURN"))
	private boolean rememberInteraction(boolean acted, Entity target) {
		if (acted) {
			OffhandServer.onHandActed(etfuturum$self());
		}
		return acted;
	}
}
