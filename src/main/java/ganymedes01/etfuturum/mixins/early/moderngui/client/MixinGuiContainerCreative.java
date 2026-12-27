package ganymedes01.etfuturum.mixins.early.moderngui.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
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

	@WrapOperation(method = "drawGuiContainerBackgroundLayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/texture/TextureManager;bindTexture(Lnet/minecraft/util/ResourceLocation;)V"))
	private void bindModernInventory(TextureManager manager, ResourceLocation texture, Operation<Void> original) {
		boolean isInventory = ModernGuis.areActive() && texture.getResourcePath().endsWith("creative_inventory/tab_inventory.png");
		original.call(manager, isInventory ? ModernGuis.CREATIVE_INVENTORY : texture);
	}
}
