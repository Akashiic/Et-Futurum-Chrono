package ganymedes01.etfuturum.mixins.early.offhand.client;

import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ItemRenderer.class)
public interface ItemRendererAccessor {

	@Accessor("itemToRender")
	ItemStack etfuturum$getItemToRender();

	@Accessor("itemToRender")
	void etfuturum$setItemToRender(ItemStack stack);

	@Accessor("equippedItemSlot")
	void etfuturum$setEquippedItemSlot(int slot);

	@Accessor("equippedProgress")
	float etfuturum$getEquippedProgress();

	@Accessor("prevEquippedProgress")
	float etfuturum$getPrevEquippedProgress();
}
