package ganymedes01.etfuturum.mixins.early.itempose.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.renderer.item.HeldItemPose;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.item.ItemStack;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(RenderPlayer.class)
public class MixinRenderPlayer {

	/**
	 * The slice leaves out the item on the head.
	 */
	@WrapOperation(method = "renderEquippedItems(Lnet/minecraft/client/entity/AbstractClientPlayer;F)V",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemRenderer;renderItem(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;I)V"),
			slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/InventoryPlayer;getCurrentItem()Lnet/minecraft/item/ItemStack;")))
	private void holdLikeNewerVersions(ItemRenderer renderer, EntityLivingBase entity, ItemStack stack, int pass, Operation<Void> original) {
		HeldItemPose.draw(stack, () -> original.call(renderer, entity, stack, pass));
	}

	/**
	 * Without a hook, a stick isn't held instead of the rod. The rod shows itself that the line is out.
	 */
	@ModifyExpressionValue(method = "renderEquippedItems(Lnet/minecraft/client/entity/AbstractClientPlayer;F)V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/entity/AbstractClientPlayer;fishEntity:Lnet/minecraft/entity/projectile/EntityFishHook;", opcode = Opcodes.GETFIELD))
	private EntityFishHook keepRod(EntityFishHook hook) {
		return null;
	}
}
