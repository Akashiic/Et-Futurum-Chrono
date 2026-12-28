package ganymedes01.etfuturum.mixins.early.moderngui.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.EnumChatFormatting;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Translates why there is no answer. The list gives it its color.
 */
@Mixin(targets = "net.minecraft.client.gui.ServerListEntryNormal$1")
public class MixinServerListEntryNormal_Pinger {

	@ModifyExpressionValue(method = "run", at = @At(value = "FIELD", target = "Lnet/minecraft/util/EnumChatFormatting;DARK_RED:Lnet/minecraft/util/EnumChatFormatting;", opcode = Opcodes.GETSTATIC))
	private EnumChatFormatting etfuturum$modifyColor(EnumChatFormatting color) {
		return ModernGuis.areActive() ? EnumChatFormatting.RESET : color;
	}

	@ModifyExpressionValue(method = "run", at = @At(value = "CONSTANT", args = "stringValue=Can't resolve hostname"))
	private String etfuturum$translateHost(String text) {
		return ModernGuis.areActive() ? I18n.format("multiplayer.status.cannot_resolve") : text;
	}

	@ModifyExpressionValue(method = "run", at = @At(value = "CONSTANT", args = "stringValue=Can't connect to server."))
	private String etfuturum$translateConnection(String text) {
		return ModernGuis.areActive() ? I18n.format("multiplayer.status.cannot_connect") : text;
	}
}
