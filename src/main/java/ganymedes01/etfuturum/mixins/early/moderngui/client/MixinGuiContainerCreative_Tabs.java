package ganymedes01.etfuturum.mixins.early.moderngui.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.client.gui.creative.CreativeTabItems;
import ganymedes01.etfuturum.client.gui.creative.CreativeTabLayout;
import ganymedes01.etfuturum.client.gui.creative.ExtraCreativeTab;
import ganymedes01.etfuturum.client.gui.creative.ModernCreativeTab;
import ganymedes01.etfuturum.client.gui.creative.OperatorTab;
import ganymedes01.etfuturum.client.gui.creative.SavedHotbarTab;
import ganymedes01.etfuturum.client.gui.creative.SavedHotbars;
import ganymedes01.etfuturum.client.gui.modern.GuiSprites;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.renderer.InventoryEffectRenderer;
import net.minecraft.client.resources.I18n;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * The creative tabs of newer versions, with their places, their textures and their items.
 */
@Mixin(GuiContainerCreative.class)
public abstract class MixinGuiContainerCreative_Tabs extends InventoryEffectRenderer {

	private static final int SCROLLER_U = 232;
	private static final int MAX_SEARCH_LENGTH = 50;
	private static final int PREVIOUS_PAGE = 101;
	private static final int NEXT_PAGE = 102;

	@Shadow
	private static int selectedTabIndex;
	@Shadow(remap = false)
	private static int tabPage;
	@Shadow(remap = false)
	private int maxPages;
	@Shadow
	private static InventoryBasic field_147060_v; //The items of the selected tab

	@Unique
	private CreativeTabItems etfuturum$items;

	private MixinGuiContainerCreative_Tabs(Container container) {
		super(container);
	}

	@Unique
	private CreativeTabItems etfuturum$getItems() {
		if (etfuturum$items == null) {
			etfuturum$items = new CreativeTabItems();
		}
		return etfuturum$items;
	}

	@Unique
	private static boolean etfuturum$isHotbarTab(CreativeTabs tab) {
		return tab != null && tab == SavedHotbarTab.get();
	}

	@Unique
	private static boolean etfuturum$isOnOtherPage(CreativeTabs tab) {
		return tab instanceof ExtraCreativeTab && tabPage != 0;
	}

	@WrapOperation(method = "setCurrentCreativeTab", at = @At(value = "INVOKE", target = "Lnet/minecraft/creativetab/CreativeTabs;displayAllReleventItems(Ljava/util/List;)V"))
	private void addModernItems(CreativeTabs tab, List<ItemStack> list, Operation<Void> original) {
		ModernCreativeTab modernTab = ModernGuis.areActive() ? ModernCreativeTab.get(tab) : null;
		if (modernTab != null && modernTab.hasItems()) {
			list.addAll(etfuturum$getItems().get(modernTab));
		} else if (etfuturum$isHotbarTab(tab)) {
			SavedHotbars.INSTANCE.addItems(list);
		} else {
			original.call(tab, list);
		}
	}

	/**
	 * The search finds what is in the tab of the operators.
	 */
	@WrapOperation(method = "updateCreativeSearch", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/inventory/GuiContainerCreative;updateFilteredItems(Lnet/minecraft/client/gui/inventory/GuiContainerCreative$ContainerCreative;)V", remap = false, ordinal = 1))
	private void searchOperatorItems(GuiContainerCreative screen, GuiContainerCreative.ContainerCreative container, Operation<Void> original) {
		if (OperatorTab.get() != null && ModernGuis.areActive()) {
			container.itemList.addAll(etfuturum$getItems().get(ModernCreativeTab.OPERATOR));
		}
		original.call(screen, container);
	}

	/**
	 * MCP name: {@code drawTab}
	 */
	@Inject(method = "func_147051_a", at = @At("HEAD"), cancellable = true)
	private void drawModernTab(CreativeTabs tab, CallbackInfo ci) {
		if (!ModernGuis.areActive()) {
			return;
		}
		ci.cancel();
		if (etfuturum$isOnOtherPage(tab)) {
			return;
		}
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glColor4f(1, 1, 1, 1);
		CreativeTabLayout.draw(tab, tab.getTabIndex() == selectedTabIndex, guiLeft, guiTop, xSize, ySize);
		zLevel = 100;
		itemRender.zLevel = 100;
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		ItemStack icon = CreativeTabLayout.getIcon(tab);
		int x = CreativeTabLayout.getIconX(tab, guiLeft, xSize);
		int y = CreativeTabLayout.getIconY(tab, guiTop, ySize);
		itemRender.renderItemAndEffectIntoGUI(fontRendererObj, mc.getTextureManager(), icon, x, y);
		itemRender.renderItemOverlayIntoGUI(fontRendererObj, mc.getTextureManager(), icon, x, y);
		GL11.glDisable(GL11.GL_LIGHTING);
		itemRender.zLevel = 0;
		zLevel = 0;
	}

	/**
	 * MCP name: {@code isMouseOverTab}
	 */
	@Inject(method = "func_147049_a", at = @At("HEAD"), cancellable = true)
	private void checkModernTab(CreativeTabs tab, int x, int y, CallbackInfoReturnable<Boolean> cir) {
		if (ModernGuis.areActive()) {
			boolean isShown = tab.getTabPage() == tabPage || tab == CreativeTabs.tabAllSearch || tab == CreativeTabs.tabInventory;
			cir.setReturnValue(isShown && CreativeTabLayout.isInside(tab, xSize, ySize, x, y));
		}
	}

	@Inject(method = "renderCreativeInventoryHoveringText", at = @At("HEAD"), cancellable = true)
	private void drawModernLabel(CreativeTabs tab, int mouseX, int mouseY, CallbackInfoReturnable<Boolean> cir) {
		if (ModernGuis.areActive()) {
			boolean isHovered = !etfuturum$isOnOtherPage(tab) && CreativeTabLayout.isHovered(tab, xSize, ySize, mouseX - guiLeft, mouseY - guiTop);
			if (isHovered) {
				drawCreativeTabHoveringText(I18n.format(CreativeTabLayout.getLabel(tab)), mouseX, mouseY);
			}
			cir.setReturnValue(isHovered);
		}
	}

	/**
	 * The game only draws the tabs that belong to the page by their number.
	 */
	@Inject(method = "drawGuiContainerBackgroundLayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderHelper;enableGUIStandardItemLighting()V", shift = At.Shift.AFTER))
	private void drawExtraTabs(float partialTicks, int mouseX, int mouseY, CallbackInfo ci) {
		if (!ModernGuis.areActive() || tabPage != 0) {
			return;
		}
		for (ExtraCreativeTab tab : ExtraCreativeTab.getAll()) {
			if (tab.getTabIndex() != selectedTabIndex) {
				func_147051_a(tab);
			}
		}
	}

	@Shadow
	protected abstract void func_147051_a(CreativeTabs tab); //drawTab

	@Shadow
	protected abstract boolean renderCreativeInventoryHoveringText(CreativeTabs tab, int mouseX, int mouseY);

	@Inject(method = "drawScreen", at = @At("RETURN"))
	private void drawExtraLabels(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
		if (!ModernGuis.areActive()) {
			return;
		}
		for (ExtraCreativeTab tab : ExtraCreativeTab.getAll()) {
			if (renderCreativeInventoryHoveringText(tab, mouseX, mouseY)) {
				GL11.glColor4f(1, 1, 1, 1);
				GL11.glDisable(GL11.GL_LIGHTING);
			}
		}
	}

	/**
	 * The new tabs don't need a page of their own.
	 */
	@Inject(method = "initGui", at = @At("RETURN"))
	private void countPages(CallbackInfo ci) {
		if (maxPages == 0) {
			return;
		}
		maxPages = ExtraCreativeTab.getMaxPages(maxPages);
		tabPage = Math.min(tabPage, maxPages);
		if (maxPages == 0) {
			buttonList.removeIf(button -> button.id == PREVIOUS_PAGE || button.id == NEXT_PAGE);
		}
	}

	/**
	 * The paper that tells the keys is not an item to be taken.
	 */
	@Inject(method = "handleMouseClick", at = @At("HEAD"), cancellable = true)
	private void keepLockedSlot(Slot slot, int slotId, int button, int mode, CallbackInfo ci) {
		if (slot != null && slot.inventory == field_147060_v && SavedHotbars.isLocked(slot.getStack())) {
			ci.cancel();
		}
	}

	@WrapOperation(method = "drawGuiContainerForegroundLayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/creativetab/CreativeTabs;getTranslatedTabLabel()Ljava/lang/String;"))
	private String changeTitle(CreativeTabs tab, Operation<String> original) {
		return ModernGuis.areActive() ? CreativeTabLayout.getLabel(tab) : original.call(tab);
	}

	/**
	 * The names of the tabs that have the item, when it is found in the search.
	 */
	@WrapOperation(method = "renderToolTip", at = @At(value = "INVOKE", target = "Ljava/util/List;add(ILjava/lang/Object;)V", remap = false))
	private void addModernLabels(List<Object> tooltip, int index, Object line, Operation<Void> original, @Local(argsOnly = true) ItemStack stack) {
		List<ModernCreativeTab> tabs = ModernGuis.areActive() ? etfuturum$getItems().getTabs(stack) : null;
		if (tabs == null || tabs.isEmpty()) {
			original.call(tooltip, index, line);
			return;
		}
		for (ModernCreativeTab tab : tabs) {
			original.call(tooltip, index++, "" + EnumChatFormatting.BLUE + I18n.format(tab.getLabel()));
		}
	}

	@WrapOperation(method = "drawGuiContainerBackgroundLayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/inventory/GuiContainerCreative;drawTexturedModalRect(IIIIII)V"))
	private void drawScroller(GuiContainerCreative screen, int x, int y, int u, int v, int width, int height, Operation<Void> original) {
		if (ModernGuis.areActive() && u >= SCROLLER_U) {
			GuiSprites.draw("container/creative_inventory/" + (u == SCROLLER_U ? "scroller" : "scroller_disabled"), x, y, width, height);
		} else {
			original.call(screen, x, y, u, v, width, height);
		}
	}

	@ModifyConstant(method = "initGui", constant = @Constant(intValue = 15))
	private int allowLongerSearch(int length) {
		return ModernGuis.areActive() ? MAX_SEARCH_LENGTH : length;
	}
}
