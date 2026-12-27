package ganymedes01.etfuturum.mixins.early.moderngui.client;

import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.gui.GuiIngameMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(GuiIngameMenu.class)
public class MixinGuiIngameMenu {

	@ModifyConstant(method = "initGui", constant = @Constant(stringValue = "gui.achievements"))
	private String renameAchievements(String name) {
		return ModernGuis.areActive() ? "gui.advancements" : name;
	}
}
