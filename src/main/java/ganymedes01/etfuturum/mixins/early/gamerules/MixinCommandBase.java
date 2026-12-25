package ganymedes01.etfuturum.mixins.early.gamerules;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.gamerule.ModernGameRule;
import net.minecraft.command.CommandBase;
import net.minecraft.command.IAdminCommand;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CommandBase.class)
public class MixinCommandBase {

	@Unique
	private static final int etfuturum$NOT_TO_SENDER = 1;

	@WrapOperation(method = "func_152374_a", at = @At(value = "INVOKE", target = "Lnet/minecraft/command/IAdminCommand;func_152372_a(Lnet/minecraft/command/ICommandSender;Lnet/minecraft/command/ICommand;ILjava/lang/String;[Ljava/lang/Object;)V"))
	private static void hideFeedback(IAdminCommand commands, ICommandSender sender, ICommand command, int flags, String message, Object[] args, Operation<Void> original) {
		if (sender instanceof EntityPlayer && !ModernGameRule.SEND_COMMAND_FEEDBACK.isEnabled(sender.getEntityWorld())) {
			flags |= etfuturum$NOT_TO_SENDER;
		}
		original.call(commands, sender, command, flags, message, args);
	}
}
