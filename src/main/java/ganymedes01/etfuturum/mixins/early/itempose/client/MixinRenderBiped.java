package ganymedes01.etfuturum.mixins.early.itempose.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.renderer.item.HeldItemPose;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(RenderBiped.class)
public class MixinRenderBiped {

	/**
	 * The slice leaves out the item on the head.
	 */
	@WrapOperation(method = "renderEquippedItems(Lnet/minecraft/entity/EntityLiving;F)V",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemRenderer;renderItem(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;I)V"),
			slice = @Slice(from = @At(value = "FIELD", target = "Lnet/minecraft/client/model/ModelBiped;bipedRightArm:Lnet/minecraft/client/model/ModelRenderer;", opcode = Opcodes.GETFIELD)))
	private void holdLikeNewerVersions(ItemRenderer renderer, EntityLivingBase entity, ItemStack stack, int pass, Operation<Void> original) {
		HeldItemPose.draw(stack, () -> original.call(renderer, entity, stack, pass));
	}
}
