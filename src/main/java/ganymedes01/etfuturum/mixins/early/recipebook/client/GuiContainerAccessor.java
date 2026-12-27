package ganymedes01.etfuturum.mixins.early.recipebook.client;

import net.minecraft.client.gui.inventory.GuiContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GuiContainer.class)
public interface GuiContainerAccessor {

	@Accessor("guiLeft")
	int etfuturum$getGuiLeft();

	@Accessor("guiLeft")
	void etfuturum$setGuiLeft(int guiLeft);

	@Accessor("guiTop")
	int etfuturum$getGuiTop();

	@Accessor("xSize")
	int etfuturum$getXSize();

	@Accessor("ySize")
	int etfuturum$getYSize();
}
