package ganymedes01.etfuturum.mixins.early.moderngui.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import ganymedes01.etfuturum.client.gui.modern.KeyCategories;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.gui.GuiKeyBindingList;
import net.minecraft.client.gui.GuiListExtended;
import net.minecraft.client.settings.KeyBinding;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;
import java.util.Objects;

@Mixin(GuiKeyBindingList.class)
public abstract class MixinGuiKeyBindingList extends GuiListExtended {

	/** Everything in the list */
	@Shadow
	@Final
	@Mutable
	private IGuiListEntry[] field_148190_m;

	private MixinGuiKeyBindingList() {
		super(null, 0, 0, 0, 0, 0);
	}

	/**
	 * The list still has places for what is not in it anymore.
	 */
	@Inject(method = "<init>", at = @At("RETURN"))
	private void removeEmptyPlaces(CallbackInfo ci) {
		field_148190_m = Arrays.stream(field_148190_m).filter(Objects::nonNull).toArray(IGuiListEntry[]::new);
	}

	@ModifyExpressionValue(method = "<init>", at = @At(value = "INVOKE", target = "Lorg/apache/commons/lang3/ArrayUtils;clone([Ljava/lang/Object;)[Ljava/lang/Object;", remap = false))
	private Object[] hideStreamKeys(Object[] keys) {
		return ModernGuis.areActive() ? Arrays.stream((KeyBinding[]) keys).filter(key -> !KeyCategories.isHidden(key)).toArray(KeyBinding[]::new) : keys;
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
