package ganymedes01.etfuturum.mixins.early.moderngui.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import cpw.mods.fml.common.Loader;
import ganymedes01.etfuturum.client.gui.modern.EntityPortrait;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import ganymedes01.etfuturum.compat.nei.ModernGuiHandler;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.InventoryEffectRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hodgepodge also has an inventory like the one of newer versions, with its own texture and the grid in another place. The priority makes this one win.
 */
@Mixin(value = GuiInventory.class, priority = 500)
public abstract class MixinGuiInventory extends InventoryEffectRenderer {

	/** Where the result and the grid of 2x2 are, first in 1.7.10 and then in the new texture. */
	@Unique
	private static final int[][] etfuturum$OLD_SLOTS = {{144, 36}, {88, 26}, {106, 26}, {88, 44}, {106, 44}};
	@Unique
	private static final int[][] etfuturum$SLOTS = {{154, 28}, {98, 18}, {116, 18}, {98, 36}, {116, 36}};
	/** Other mods move the whole grid by a few pixels. More than this is another inventory. */
	@Unique
	private static final int etfuturum$MAX_OFFSET = 4;
	@Unique
	private static int etfuturum$offsetX;
	@Unique
	private static int etfuturum$offsetY;

	private MixinGuiInventory(Container container) {
		super(container);
	}

	@Inject(method = "initGui", at = @At("HEAD"))
	private void moveCraftingSlots(CallbackInfo ci) {
		if (ModernGuis.areActive()) {
			Slot result = etfuturum$getSlot(0);
			int x = result.xDisplayPosition - etfuturum$OLD_SLOTS[0][0];
			int y = result.yDisplayPosition - etfuturum$OLD_SLOTS[0][1];
			if (Math.abs(x) <= etfuturum$MAX_OFFSET && Math.abs(y) <= etfuturum$MAX_OFFSET && etfuturum$moveSlots(etfuturum$OLD_SLOTS, x, y, etfuturum$SLOTS, 0, 0)) {
				etfuturum$offsetX = x;
				etfuturum$offsetY = y;
			}
		} else {
			etfuturum$moveSlots(etfuturum$SLOTS, 0, 0, etfuturum$OLD_SLOTS, etfuturum$offsetX, etfuturum$offsetY);
		}
		if (Loader.isModLoaded("NotEnoughItems")) {
			ModernGuiHandler.setInventoryGrid(etfuturum$getSlot(1));
		}
	}

	@Unique
	private Slot etfuturum$getSlot(int index) {
		return (Slot) inventorySlots.inventorySlots.get(index);
	}

	@Unique
	private boolean etfuturum$moveSlots(int[][] from, int fromX, int fromY, int[][] to, int toX, int toY) {
		for (int i = 0; i < from.length; i++) {
			Slot slot = etfuturum$getSlot(i);
			if (slot.xDisplayPosition != from[i][0] + fromX || slot.yDisplayPosition != from[i][1] + fromY) {
				return false;
			}
		}
		for (int i = 0; i < to.length; i++) {
			Slot slot = etfuturum$getSlot(i);
			slot.xDisplayPosition = to[i][0] + toX;
			slot.yDisplayPosition = to[i][1] + toY;
		}
		return true;
	}

	@WrapOperation(method = "drawGuiContainerBackgroundLayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/texture/TextureManager;bindTexture(Lnet/minecraft/util/ResourceLocation;)V"), require = 0)
	private void bindModernInventory(TextureManager manager, ResourceLocation texture, Operation<Void> original) {
		original.call(manager, ModernGuis.areActive() ? ModernGuis.INVENTORY : texture);
	}

	@WrapOperation(method = "drawGuiContainerForegroundLayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/FontRenderer;drawString(Ljava/lang/String;III)I", ordinal = 0), require = 0)
	private int moveTitle(FontRenderer font, String text, int x, int y, int color, Operation<Integer> original) {
		return ModernGuis.areActive() ? original.call(font, text, 97, 6, color) : original.call(font, text, x, y, color);
	}

	/**
	 * MCP name: {@code drawEntityOnScreen}
	 */
	@WrapOperation(method = "drawGuiContainerBackgroundLayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/inventory/GuiInventory;func_147046_a(IIIFFLnet/minecraft/entity/EntityLivingBase;)V"), require = 0)
	private void drawPortrait(int x, int y, int size, float lookX, float lookY, EntityLivingBase entity, Operation<Void> original, @Local(argsOnly = true, ordinal = 0) int mouseX, @Local(argsOnly = true, ordinal = 1) int mouseY) {
		if (ModernGuis.areActive()) {
			EntityPortrait.draw(guiLeft + 26, guiTop + 8, guiLeft + 75, guiTop + 78, 30, 0.0625F, mouseX, mouseY, height, entity);
		} else {
			original.call(x, y, size, lookX, lookY, entity);
		}
	}

	/**
	 * MCP name: {@code drawEntityOnScreen}
	 */
	@Inject(method = "func_147046_a", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderHelper;enableStandardItemLighting()V", shift = At.Shift.AFTER), require = 0)
	private static void lightFromTheFront(CallbackInfo ci) {
		if (ModernGuis.areActive()) {
			EntityPortrait.moveLights();
		}
	}
}
