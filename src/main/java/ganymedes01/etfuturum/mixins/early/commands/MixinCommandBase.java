package ganymedes01.etfuturum.mixins.early.commands;

import ganymedes01.etfuturum.command.ExecuteSender;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Commands without a target work on the player that the execute command runs them as.
 */
@Mixin(CommandBase.class)
public class MixinCommandBase {

	@Inject(method = "getCommandSenderAsPlayer", at = @At("HEAD"), cancellable = true)
	private static void getExecutingPlayer(ICommandSender sender, CallbackInfoReturnable<EntityPlayerMP> cir) {
		if (sender instanceof ExecuteSender source && source.getEntity() instanceof EntityPlayerMP player) {
			cir.setReturnValue(player);
		}
	}
}
