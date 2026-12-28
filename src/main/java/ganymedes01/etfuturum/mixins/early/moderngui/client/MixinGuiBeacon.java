package ganymedes01.etfuturum.mixins.early.moderngui.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import ganymedes01.etfuturum.client.gui.modern.WidgetTooltip;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiBeacon;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityBeacon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiBeacon.class)
public abstract class MixinGuiBeacon extends GuiContainer {

	@Shadow
	private TileEntityBeacon tileBeacon;
	@Unique
	private int etfuturum$shownLevels;

	private MixinGuiBeacon(Container container) {
		super(container);
	}

	/**
	 * The buttons follow the levels of the beacon while the screen is open.
	 */
	@Inject(method = "updateScreen", at = @At("HEAD"))
	private void updateButtons(CallbackInfo ci) {
		if (ModernGuis.areActive() && etfuturum$shownLevels != tileBeacon.getLevels()) {
			etfuturum$shownLevels = tileBeacon.getLevels();
			buttonList.clear();
			initGui();
		}
	}

	/**
	 * They are there before the beacon has counted its levels.
	 */
	@ModifyExpressionValue(method = "updateScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/tileentity/TileEntityBeacon;getLevels()I", ordinal = 0))
	private int showAlways(int levels) {
		return ModernGuis.areActive() ? Math.max(levels, 0) : levels;
	}

	@Inject(method = "drawGuiContainerBackgroundLayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/RenderItem;renderItemAndEffectIntoGUI(Lnet/minecraft/client/gui/FontRenderer;Lnet/minecraft/client/renderer/texture/TextureManager;Lnet/minecraft/item/ItemStack;II)V", ordinal = 0))
	private void drawNetherite(float partialTicks, int mouseX, int mouseY, CallbackInfo ci) {
		if (ModernGuis.areActive() && ModItems.NETHERITE_INGOT.isEnabled()) {
			itemRender.renderItemAndEffectIntoGUI(fontRendererObj, mc.getTextureManager(), new ItemStack(ModItems.NETHERITE_INGOT.get()), guiLeft + 20, guiTop + 109);
		}
	}

	/**
	 * The emerald and the diamond are one pixel more to the left, to make room for the netherite ingot.
	 */
	@ModifyConstant(method = "drawGuiContainerBackgroundLayer", constant = @Constant(intValue = 42, ordinal = 0), require = 0)
	private int moveEmerald(int x) {
		return ModernGuis.areActive() ? 41 : x;
	}

	@ModifyConstant(method = "drawGuiContainerBackgroundLayer", constant = @Constant(intValue = 42, ordinal = 1), require = 0)
	private int moveDiamond(int x) {
		return ModernGuis.areActive() ? 41 : x;
	}

	@WrapOperation(method = "drawGuiContainerForegroundLayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiButton;func_146111_b(II)V"))
	private void placeTooltip(GuiButton button, int mouseX, int mouseY, Operation<Void> original) {
		original.call(button, mouseX, WidgetTooltip.getMouseY(mouseY + guiTop, button.yPosition, button.height, 1, height) - guiTop);
	}
}
