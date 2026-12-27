package ganymedes01.etfuturum.mixins.early.moderngui.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(targets = "net.minecraft.client.gui.GuiLanguage$List")
public interface GuiLanguageListAccessor {

	/**
	 * The codes of the languages on the list.
	 */
	@Accessor("field_148176_l")
	List<String> etfuturum$getCodes();
}
