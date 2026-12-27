package ganymedes01.etfuturum.mixins.early.recipebook.client;

import net.minecraft.client.gui.GuiScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;

@Mixin(GuiScreen.class)
public interface GuiScreenAccessor {

	/**
	 * MCP name: {@code drawCreativeTabHoveringText} with many lines
	 */
	@Invoker("func_146283_a")
	void etfuturum$drawTooltip(List<String> lines, int x, int y);
}
