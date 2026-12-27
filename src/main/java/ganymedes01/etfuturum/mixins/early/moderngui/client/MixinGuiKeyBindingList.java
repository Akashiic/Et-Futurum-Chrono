package ganymedes01.etfuturum.mixins.early.moderngui.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.gui.GuiKeyBindingList;
import net.minecraft.client.gui.GuiListExtended;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GuiKeyBindingList.class)
public abstract class MixinGuiKeyBindingList extends GuiListExtended {

	private MixinGuiKeyBindingList() {
		super(null, 0, 0, 0, 0, 0);
	}

	@ModifyReturnValue(method = "getListWidth", at = @At("RETURN"))
	private int makeWider(int listWidth) {
		return ModernGuis.areActive() ? 340 : listWidth;
	}

	@ModifyReturnValue(method = "getScrollBarX", at = @At("RETURN"))
	private int moveScrollBar(int x) {
		return ModernGuis.areActive() ? width / 2 + 178 : x;
	}
}
