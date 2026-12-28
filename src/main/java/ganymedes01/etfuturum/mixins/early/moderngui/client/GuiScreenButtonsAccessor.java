package ganymedes01.etfuturum.mixins.early.moderngui.client;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;

@Mixin(GuiScreen.class)
public interface GuiScreenButtonsAccessor {

	@Accessor("buttonList")
	List<GuiButton> etfuturum$getButtons();

	/**
	 * MCP name: {@code drawCreativeTabHoveringText} with many lines
	 */
	@Invoker("func_146283_a")
	void etfuturum$drawText(List<String> text, int mouseX, int mouseY);
}
