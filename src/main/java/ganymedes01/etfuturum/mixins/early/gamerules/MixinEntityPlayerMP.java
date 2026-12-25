package ganymedes01.etfuturum.mixins.early.gamerules;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.gamerule.ModernGameRule;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.management.ServerConfigurationManager;
import net.minecraft.util.IChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Crucible sends the message in another way, plugins can hide it there.
 */
@Mixin(EntityPlayerMP.class)
public class MixinEntityPlayerMP {

	@WrapOperation(method = {"onDeath", "localOnDeath"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/server/management/ServerConfigurationManager;sendChatMsg(Lnet/minecraft/util/IChatComponent;)V"), require = 0)
	private void hideDeathMessage(ServerConfigurationManager manager, IChatComponent message, Operation<Void> original) {
		if (ModernGameRule.SHOW_DEATH_MESSAGES.isEnabled(((EntityPlayerMP) (Object) this).worldObj)) {
			original.call(manager, message);
		}
	}
}
