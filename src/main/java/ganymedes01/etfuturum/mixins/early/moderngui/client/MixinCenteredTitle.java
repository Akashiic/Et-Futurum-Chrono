package ganymedes01.etfuturum.mixins.early.moderngui.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.inventory.GuiBrewingStand;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiDispenser;
import net.minecraft.client.gui.inventory.GuiFurnace;
import net.minecraft.inventory.Container;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Titles with an odd width are one pixel more to the left in newer versions.
 */
@Mixin({GuiFurnace.class, GuiDispenser.class, GuiBrewingStand.class})
public abstract class MixinCenteredTitle extends GuiContainer {

	private MixinCenteredTitle(Container container) {
		super(container);
	}

	@WrapOperation(method = "drawGuiContainerForegroundLayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/FontRenderer;drawString(Ljava/lang/String;III)I", ordinal = 0), require = 0)
	private int centerTitle(FontRenderer font, String text, int x, int y, int color, Operation<Integer> original) {
		return original.call(font, text, ModernGuis.areActive() ? (xSize - font.getStringWidth(text)) / 2 : x, y, color);
	}
}
