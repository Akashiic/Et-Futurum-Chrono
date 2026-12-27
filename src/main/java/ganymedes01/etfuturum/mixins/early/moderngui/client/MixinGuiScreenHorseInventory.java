package ganymedes01.etfuturum.mixins.early.moderngui.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.client.gui.modern.EntityPortrait;
import ganymedes01.etfuturum.client.gui.modern.GuiSprites;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiScreenHorseInventory;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GuiScreenHorseInventory.class, priority = 500)
public abstract class MixinGuiScreenHorseInventory extends GuiContainer {

	private MixinGuiScreenHorseInventory(Container container) {
		super(container);
	}

	/**
	 * MCP name: {@code drawEntityOnScreen}
	 */
	@WrapOperation(method = "drawGuiContainerBackgroundLayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/inventory/GuiInventory;func_147046_a(IIIFFLnet/minecraft/entity/EntityLivingBase;)V"), require = 0)
	private void drawPortrait(int x, int y, int size, float lookX, float lookY, EntityLivingBase entity, Operation<Void> original, @Local(argsOnly = true, ordinal = 0) int mouseX, @Local(argsOnly = true, ordinal = 1) int mouseY) {
		if (ModernGuis.areActive()) {
			EntityPortrait.draw(guiLeft + 26, guiTop + 18, guiLeft + 78, guiTop + 70, 17, 0.25F, mouseX, mouseY, height, entity);
		} else {
			original.call(x, y, size, lookX, lookY, entity);
		}
	}

	/**
	 * The texture of the older version has the pictures in the slots, below their items.
	 */
	@Inject(method = "drawGuiContainerBackgroundLayer", at = @At("TAIL"))
	private void drawEmptySlots(float partialTicks, int mouseX, int mouseY, CallbackInfo ci) {
		if (ModernGuis.areActive()) {
			etfuturum$drawIfEmpty(0, "container/slot/saddle");
			etfuturum$drawIfEmpty(1, "container/slot/horse_armor");
		}
	}

	@Unique
	private void etfuturum$drawIfEmpty(int index, String sprite) {
		Slot slot = inventorySlots.getSlot(index);
		if (!slot.getHasStack() && slot.func_111238_b()) {
			GL11.glColor4f(1F, 1F, 1F, 1F);
			GuiSprites.draw(sprite, guiLeft + slot.xDisplayPosition, guiTop + slot.yDisplayPosition, 16, 16);
		}
	}
}
