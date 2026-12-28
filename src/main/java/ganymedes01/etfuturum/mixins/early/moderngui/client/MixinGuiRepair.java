package ganymedes01.etfuturum.mixins.early.moderngui.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiRepair;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Container;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiRepair.class)
public abstract class MixinGuiRepair extends GuiContainer {

	private MixinGuiRepair(Container container) {
		super(container);
	}

	@ModifyConstant(method = "initGui", constant = @Constant(intValue = 40), require = 0)
	private int allowLongerNames(int length) {
		return 50;
	}

	@Inject(method = "drawGuiContainerForegroundLayer", at = @At(value = "FIELD", target = "Lnet/minecraft/inventory/ContainerRepair;maximumCost:I", opcode = Opcodes.GETFIELD, ordinal = 0))
	private void drawInventoryName(int mouseX, int mouseY, CallbackInfo ci) {
		if (ModernGuis.areActive()) {
			fontRendererObj.drawString(I18n.format("container.inventory"), 8, ySize - 94, 0x404040);
		}
	}

	/**
	 * The cost has a dark box and a shadow behind it, instead of an outline.
	 */
	@WrapOperation(method = "drawGuiContainerForegroundLayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/FontRenderer;drawString(Ljava/lang/String;III)I"), slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/FontRenderer;getUnicodeFlag()Z")), require = 0)
	private int drawCost(FontRenderer font, String text, int x, int y, int color, Operation<Integer> original) {
		if (!ModernGuis.areActive()) {
			return original.call(font, text, x, y, color);
		}
		if ((color & 0xFF000000) != 0) {
			return 0;
		}
		int left = xSize - 10 - font.getStringWidth(text);
		drawRect(left - 2, 67, xSize - 8, 79, 0x4F000000);
		return font.drawStringWithShadow(text, left, 69, color);
	}

	@WrapOperation(method = "drawGuiContainerForegroundLayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/FontRenderer;getUnicodeFlag()Z"), require = 0)
	private boolean hideUnicodeBox(FontRenderer font, Operation<Boolean> original) {
		return !ModernGuis.areActive() && original.call(font);
	}
}
