package ganymedes01.etfuturum.mixins.early.moderngui.client;

import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(GuiContainerCreative.class)
public class MixinGuiContainerCreative {

	/**
	 * The first 9 is the last armor slot, and the second one is where the first row of armor starts.
	 */
	@ModifyConstant(method = "setCurrentCreativeTab", constant = @Constant(intValue = 9, ordinal = 1))
	private int moveArmorSlots(int x) {
		return ModernGuis.areActive() ? 54 : x;
	}

	@ModifyConstant(method = "drawGuiContainerBackgroundLayer", constant = @Constant(intValue = 43))
	private int movePlayer(int x) {
		return ModernGuis.areActive() ? 88 : x;
	}
}
