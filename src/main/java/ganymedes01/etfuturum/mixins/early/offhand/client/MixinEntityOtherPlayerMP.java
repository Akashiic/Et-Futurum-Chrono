package ganymedes01.etfuturum.mixins.early.offhand.client;

import com.mojang.authlib.GameProfile;
import ganymedes01.etfuturum.offhand.Offhand;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.world.World;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityOtherPlayerMP.class)
public abstract class MixinEntityOtherPlayerMP extends AbstractClientPlayer {

	@Unique
	private boolean etfuturum$isSwapped;

	private MixinEntityOtherPlayerMP(World world, GameProfile profile) {
		super(world, profile);
	}

	/**
	 * It starts to use what is in the hand that the server has said.
	 */
	@Inject(method = "onUpdate", at = @At(value = "FIELD", target = "Lnet/minecraft/client/entity/EntityOtherPlayerMP;isItemInUse:Z", opcode = Opcodes.GETFIELD, ordinal = 0))
	private void beginUse(CallbackInfo ci) {
		etfuturum$isSwapped = Offhand.getState(this).isUsingOnServer() && Offhand.begin(this);
	}

	@Inject(method = "onUpdate", at = @At("RETURN"))
	private void endUse(CallbackInfo ci) {
		if (etfuturum$isSwapped) {
			etfuturum$isSwapped = false;
			Offhand.end(this);
		}
	}
}
