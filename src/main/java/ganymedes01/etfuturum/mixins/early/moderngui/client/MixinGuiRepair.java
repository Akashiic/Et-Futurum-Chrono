package ganymedes01.etfuturum.mixins.early.moderngui.client;

import net.minecraft.client.gui.GuiRepair;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(GuiRepair.class)
public class MixinGuiRepair {

	@ModifyConstant(method = "initGui", constant = @Constant(intValue = 40), require = 0)
	private int allowLongerNames(int length) {
		return 50;
	}
}
