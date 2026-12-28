package ganymedes01.etfuturum.mixins.early.moderngui.client;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSelectWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GuiSelectWorld.class)
public interface GuiSelectWorldAccessor {

	@Accessor("field_146632_a")
	GuiScreen getParent();
}
