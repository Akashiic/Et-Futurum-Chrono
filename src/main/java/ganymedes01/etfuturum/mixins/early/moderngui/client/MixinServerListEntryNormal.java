package ganymedes01.etfuturum.mixins.early.moderngui.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.gui.modern.GuiSprites;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import ganymedes01.etfuturum.client.gui.worlds.ServerMover;
import ganymedes01.etfuturum.client.gui.worlds.ServerRows;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.ServerListEntryNormal;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Draws the servers like newer versions, whose icons are buttons.
 */
@Mixin(ServerListEntryNormal.class)
public class MixinServerListEntryNormal {

	@Unique
	private static final ResourceLocation etfuturum$MISSING_ICON = new ResourceLocation("textures/gui/modern/unknown_server.png");
	@Unique
	private static final int etfuturum$ERROR_COLOR = 0xFF0000;
	/** The protocol of the servers of this version */
	@Unique
	private static final int etfuturum$PROTOCOL = 5;

	@Shadow
	@Final
	private GuiMultiplayer field_148303_c;
	@Shadow
	@Final
	private ServerData field_148301_e;
	@Shadow
	private DynamicTexture field_148305_h;

	/**
	 * The width of 1.7.10 also counts the borders of the row.
	 */
	@ModifyVariable(method = "drawEntry", at = @At("HEAD"), argsOnly = true, ordinal = 3)
	private int etfuturum$modifyWidth(int width) {
		return ModernGuis.areActive() ? width - 4 : width;
	}

	@ModifyExpressionValue(method = "drawEntry", at = @At(value = "CONSTANT", args = "intValue=48"))
	private int etfuturum$modifyIconSpace(int space) {
		return ModernGuis.areActive() ? 32 : space;
	}

	@ModifyExpressionValue(method = "drawEntry", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/FontRenderer;getStringWidth(Ljava/lang/String;)I"))
	private int etfuturum$modifyStatusSpace(int width) {
		return ModernGuis.areActive() ? width + 3 : width;
	}

	/**
	 * Why there is no answer starts with the code of the plain text, instead of the one of the dark red of 1.7.10.
	 */
	@WrapOperation(method = "drawEntry", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/FontRenderer;drawString(Ljava/lang/String;III)I"))
	private int etfuturum$drawText(FontRenderer font, String text, int x, int y, int color, Operation<Integer> original) {
		if (!ModernGuis.areActive()) {
			return original.call(font, text, x, y, color);
		}
		boolean isError = field_148301_e.pingToServer == -1L && text.startsWith(EnumChatFormatting.RESET.toString());
		return font.drawStringWithShadow(text, x, y, isError ? etfuturum$ERROR_COLOR : color);
	}

	@ModifyExpressionValue(method = "drawEntry", at = @At(value = "FIELD", target = "Lnet/minecraft/util/EnumChatFormatting;DARK_RED:Lnet/minecraft/util/EnumChatFormatting;", opcode = Opcodes.GETSTATIC))
	private EnumChatFormatting etfuturum$modifyVersionColor(EnumChatFormatting color) {
		return ModernGuis.areActive() ? EnumChatFormatting.RED : color;
	}

	@ModifyExpressionValue(method = "drawEntry", at = {
			@At(value = "CONSTANT", args = "stringValue=Client out of date!"),
			@At(value = "CONSTANT", args = "stringValue=Server out of date!")
	})
	private String etfuturum$translateIncompatible(String text) {
		return ModernGuis.areActive() ? I18n.format("multiplayer.status.incompatible") : text;
	}

	@ModifyExpressionValue(method = "drawEntry", at = @At(value = "CONSTANT", args = "stringValue=(no connection)"))
	private String etfuturum$translateNoConnection(String text) {
		return ModernGuis.areActive() ? I18n.format("multiplayer.status.no_connection") : text;
	}

	@ModifyExpressionValue(method = "drawEntry", at = @At(value = "CONSTANT", args = "stringValue=Pinging..."))
	private String etfuturum$translatePinging(String text) {
		return ModernGuis.areActive() ? I18n.format("multiplayer.status.pinging") : text;
	}

	@ModifyExpressionValue(method = "drawEntry", at = @At(value = "CONSTANT", args = "stringValue=ms"))
	private String etfuturum$modifyMilliseconds(String text) {
		return ModernGuis.areActive() ? " ms" : text;
	}

	/**
	 * The place in the texture of 1.7.10 says which one it is.
	 */
	@WrapOperation(method = "drawEntry", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;func_146110_a(IIFFIIFF)V", ordinal = 0))
	private void etfuturum$drawStatus(int x, int y, float u, float v, int width, int height, float textureWidth, float textureHeight, Operation<Void> original) {
		if (!ModernGuis.areActive()) {
			original.call(x, y, u, v, width, height, textureWidth, textureHeight);
			return;
		}
		int icon = ((int) v - 176) / 8;
		String sprite;
		if (u > 0) {
			sprite = "pinging_" + (icon + 1);
		} else if (icon == 5) {
			sprite = field_148301_e.field_82821_f == etfuturum$PROTOCOL ? "unreachable" : "incompatible";
		} else {
			sprite = "ping_" + (5 - icon);
		}
		GuiSprites.draw("server_list/" + sprite, x, y, width, height);
	}

	@Inject(method = "drawEntry", at = @At(value = "INVOKE", target = "Lcpw/mods/fml/client/FMLClientHandler;enhanceServerListEntry(Lnet/minecraft/client/gui/ServerListEntryNormal;Lnet/minecraft/client/multiplayer/ServerData;IIIII)Ljava/lang/String;", remap = false))
	private void etfuturum$drawButtons(int index, int x, int y, int width, int height, Tessellator tessellator, int mouseX, int mouseY, boolean isHovered, CallbackInfo ci) {
		if (!ModernGuis.areActive()) {
			return;
		}
		if (field_148305_h == null) {
			GuiSprites.draw(etfuturum$MISSING_ICON, x, y, 32, 32);
		}
		if (isHovered) {
			ServerRows.drawButtons(index, ((ServerMover) field_148303_c).etfuturum$countServers(), x, y, mouseX - x, mouseY - y);
		}
	}

	@Inject(method = "mousePressed", at = @At("HEAD"), cancellable = true)
	private void etfuturum$press(int index, int mouseX, int mouseY, int button, int x, int y, CallbackInfoReturnable<Boolean> cir) {
		if (!ModernGuis.areActive() || button != 0) {
			return;
		}
		ServerMover mover = (ServerMover) field_148303_c;
		if (ServerRows.isJoin(x, y)) {
			field_148303_c.func_146790_a(index);
			field_148303_c.func_146796_h();
			cir.setReturnValue(false);
		} else if (index > 0 && ServerRows.isUp(x, y)) {
			mover.etfuturum$moveServer(index, index - 1);
			cir.setReturnValue(false);
		} else if (index < mover.etfuturum$countServers() - 1 && ServerRows.isDown(x, y)) {
			mover.etfuturum$moveServer(index, index + 1);
			cir.setReturnValue(false);
		}
	}
}
