package ganymedes01.etfuturum.mixins.early.moderngui.client;

import net.minecraft.client.gui.GuiTextField;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GuiTextField.class)
public interface GuiTextFieldAccessor {

	@Accessor
	int getLineScrollOffset();

	@Accessor
	int getCursorCounter();

	@Accessor
	int getEnabledColor();

	@Accessor
	int getDisabledColor();

	@Accessor
	boolean getIsEnabled();
}
