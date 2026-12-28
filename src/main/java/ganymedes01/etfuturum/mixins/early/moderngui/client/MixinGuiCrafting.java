package ganymedes01.etfuturum.mixins.early.moderngui.client;

import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.gui.inventory.GuiCrafting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(GuiCrafting.class)
public class MixinGuiCrafting {

	@ModifyConstant(method = "drawGuiContainerForegroundLayer", constant = @Constant(intValue = 28), require = 0)
	private int moveTitle(int x) {
		return ModernGuis.areActive() ? 29 : x;
	}
}
