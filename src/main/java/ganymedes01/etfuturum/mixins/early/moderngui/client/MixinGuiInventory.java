package ganymedes01.etfuturum.mixins.early.moderngui.client;

import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.InventoryEffectRenderer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiInventory.class)
public abstract class MixinGuiInventory extends InventoryEffectRenderer {

	/** Where the result and the grid of 2x2 are, first in 1.7.10 and then in the new texture. */
	@Unique
	private static final int[][] etfuturum$OLD_SLOTS = {{144, 36}, {88, 26}, {106, 26}, {88, 44}, {106, 44}};
	@Unique
	private static final int[][] etfuturum$SLOTS = {{154, 28}, {98, 18}, {116, 18}, {98, 36}, {116, 36}};

	private MixinGuiInventory(Container container) {
		super(container);
	}

	/**
	 * Only moves slots that are where 1.7.10 has them, or else another mod changed the inventory.
	 */
	@Inject(method = "initGui", at = @At("HEAD"))
	private void moveCraftingSlots(CallbackInfo ci) {
		int[][] from = ModernGuis.areActive() ? etfuturum$OLD_SLOTS : etfuturum$SLOTS;
		int[][] to = ModernGuis.areActive() ? etfuturum$SLOTS : etfuturum$OLD_SLOTS;
		for (int i = 0; i < from.length; i++) {
			Slot slot = (Slot) inventorySlots.inventorySlots.get(i);
			if (slot.xDisplayPosition == from[i][0] && slot.yDisplayPosition == from[i][1]) {
				slot.xDisplayPosition = to[i][0];
				slot.yDisplayPosition = to[i][1];
			}
		}
	}

	@ModifyConstant(method = "drawGuiContainerForegroundLayer", constant = @Constant(intValue = 86), require = 0)
	private int moveTitle(int x) {
		return ModernGuis.areActive() ? 97 : x;
	}

	@ModifyConstant(method = "drawGuiContainerForegroundLayer", constant = @Constant(intValue = 16), require = 0)
	private int raiseTitle(int y) {
		return ModernGuis.areActive() ? 6 : y;
	}
}
