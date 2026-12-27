package ganymedes01.etfuturum.mixins.late.offhand.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import ganymedes01.etfuturum.client.offhand.OffhandRenderer;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/**
 * The Aether draws the hand with its own copy of the ItemRenderer, that has its own fields too.
 */
@Pseudo
@Mixin(targets = "com.gildedgames.the_aether.client.renders.AetherItemRenderer", remap = false)
public class MixinAetherItemRenderer {

	@Shadow
	private ItemStack itemToRender;
	@Shadow
	private float equippedProgress;
	@Shadow
	private float prevEquippedProgress;

	@WrapMethod(method = "func_78440_a"/*renderItemInFirstPerson*/)
	private void renderBothHands(float partialTicks, Operation<Void> original) {
		OffhandRenderer.renderInFirstPerson((ItemRenderer) (Object) this, partialTicks, () -> original.call(partialTicks));
	}

	//Those of ItemRendererAccessor

	public ItemStack etfuturum$getItemToRender() {
		return itemToRender;
	}

	public float etfuturum$getEquippedProgress() {
		return equippedProgress;
	}

	public float etfuturum$getPrevEquippedProgress() {
		return prevEquippedProgress;
	}
}
