package ganymedes01.etfuturum.mixins.early.moderngui.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.client.gui.modern.EntityPortrait;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.renderer.InventoryEffectRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.inventory.Container;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Hodgepodge clips the player to the box of the old texture. The priority makes the box of this one win.
 */
@Mixin(value = GuiContainerCreative.class, priority = 500)
public abstract class MixinGuiContainerCreative extends InventoryEffectRenderer {

	private MixinGuiContainerCreative(Container container) {
		super(container);
	}

	/**
	 * The first 9 is the last armor slot, and the second one is where the first row of armor starts.
	 */
	@ModifyConstant(method = "setCurrentCreativeTab", constant = @Constant(intValue = 9, ordinal = 1))
	private int moveArmorSlots(int x) {
		return ModernGuis.areActive() ? 54 : x;
	}

	@WrapOperation(method = "drawGuiContainerBackgroundLayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/texture/TextureManager;bindTexture(Lnet/minecraft/util/ResourceLocation;)V"))
	private void bindModernInventory(TextureManager manager, ResourceLocation texture, Operation<Void> original) {
		boolean isInventory = ModernGuis.areActive() && texture.getResourcePath().endsWith("creative_inventory/tab_inventory.png");
		original.call(manager, isInventory ? ModernGuis.CREATIVE_INVENTORY : texture);
	}

	/**
	 * MCP name: {@code drawEntityOnScreen}
	 */
	@WrapOperation(method = "drawGuiContainerBackgroundLayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/inventory/GuiInventory;func_147046_a(IIIFFLnet/minecraft/entity/EntityLivingBase;)V"), require = 0)
	private void drawPortrait(int x, int y, int size, float lookX, float lookY, EntityLivingBase entity, Operation<Void> original, @Local(argsOnly = true, ordinal = 0) int mouseX, @Local(argsOnly = true, ordinal = 1) int mouseY) {
		if (ModernGuis.areActive()) {
			EntityPortrait.draw(guiLeft + 73, guiTop + 6, guiLeft + 105, guiTop + 49, 20, 0.0625F, mouseX, mouseY, height, entity);
		} else {
			original.call(x, y, size, lookX, lookY, entity);
		}
	}
}
