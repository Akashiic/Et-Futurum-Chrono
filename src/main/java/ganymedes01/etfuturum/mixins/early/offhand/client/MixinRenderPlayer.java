package ganymedes01.etfuturum.mixins.early.offhand.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.client.hand.HandMirror;
import ganymedes01.etfuturum.client.offhand.OffhandRenderer;
import ganymedes01.etfuturum.client.skins.ClientSkinOptions;
import ganymedes01.etfuturum.offhand.Offhand;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.RenderPlayerEvent;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderPlayer.class)
public class MixinRenderPlayer {

	/** Those of ModelBiped.heldItemLeft. */
	@Unique
	private static final int ETFUTURUM$HOLDING = 1;
	@Unique
	private static final int ETFUTURUM$BLOCKING = 3;

	@Shadow
	public ModelBiped modelBipedMain;
	@Shadow
	public ModelBiped modelArmorChestplate;
	@Shadow
	public ModelBiped modelArmor;

	/**
	 * The item in the main hand isn't the one that is used.
	 */
	@ModifyExpressionValue(method = {"doRender(Lnet/minecraft/client/entity/AbstractClientPlayer;DDDFF)V", "renderEquippedItems(Lnet/minecraft/client/entity/AbstractClientPlayer;F)V"},
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/AbstractClientPlayer;getItemInUseCount()I"))
	private int getUseCountOfMainHand(int count, AbstractClientPlayer player) {
		return Offhand.isUsing(player) ? 0 : count;
	}

	@Inject(method = "doRender(Lnet/minecraft/client/entity/AbstractClientPlayer;DDDFF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/RendererLivingEntity;doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V"))
	private void raiseLeftArm(AbstractClientPlayer player, double x, double y, double z, float yaw, float partialTicks, CallbackInfo ci) {
		int held = 0;
		ItemStack stack = Offhand.get(player);
		if (stack != null) {
			EnumAction action = Offhand.isUsing(player) ? stack.getItemUseAction() : EnumAction.none;
			held = action == EnumAction.block ? ETFUTURUM$BLOCKING : ETFUTURUM$HOLDING;
			if (action == EnumAction.bow) {
				modelArmorChestplate.aimedBow = modelArmor.aimedBow = modelBipedMain.aimedBow = true;
			}
		}
		if (ClientSkinOptions.isLeftHanded(player)) {
			etfuturum$holdInLeftHand(modelBipedMain.heldItemRight);
			modelArmorChestplate.heldItemRight = modelArmor.heldItemRight = modelBipedMain.heldItemRight = held;
		} else {
			etfuturum$holdInLeftHand(held);
		}
	}

	@Inject(method = "doRender(Lnet/minecraft/client/entity/AbstractClientPlayer;DDDFF)V", at = @At("RETURN"))
	private void lowerLeftArm(AbstractClientPlayer player, double x, double y, double z, float yaw, float partialTicks, CallbackInfo ci) {
		etfuturum$holdInLeftHand(0);
	}

	@Unique
	private void etfuturum$holdInLeftHand(int held) {
		modelArmorChestplate.heldItemLeft = modelArmor.heldItemLeft = modelBipedMain.heldItemLeft = held;
	}

	/**
	 * It makes the item in the main hand look like a rod without a line.
	 */
	@ModifyExpressionValue(method = "renderEquippedItems(Lnet/minecraft/client/entity/AbstractClientPlayer;F)V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/entity/AbstractClientPlayer;fishEntity:Lnet/minecraft/entity/projectile/EntityFishHook;", opcode = Opcodes.GETFIELD))
	private EntityFishHook getHookOfMainHand(EntityFishHook hook, AbstractClientPlayer player) {
		return Offhand.isOnlyInOffhand(player, Items.fishing_rod) ? null : hook;
	}

	/**
	 * The slice leaves out the item on the head.
	 */
	@WrapOperation(method = "renderEquippedItems(Lnet/minecraft/client/entity/AbstractClientPlayer;F)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/ModelRenderer;postRender(F)V"),
			slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/InventoryPlayer;getCurrentItem()Lnet/minecraft/item/ItemStack;")))
	private void moveToLeftHand(ModelRenderer arm, float scale, Operation<Void> original, AbstractClientPlayer player) {
		boolean isLeft = arm == modelBipedMain.bipedRightArm && ClientSkinOptions.isLeftHanded(player);
		original.call(isLeft ? modelBipedMain.bipedLeftArm : arm, scale);
		if (isLeft) {
			HandMirror.mirror();
		}
	}

	@Inject(method = "renderEquippedItems(Lnet/minecraft/client/entity/AbstractClientPlayer;F)V", at = @At(value = "NEW", target = "(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/client/renderer/entity/RenderPlayer;F)Lnet/minecraftforge/client/event/RenderPlayerEvent$Specials$Post;", remap = false))
	private void endMirror(AbstractClientPlayer player, float partialTicks, CallbackInfo ci) {
		HandMirror.setMirrored(false);
	}

	@Inject(method = "renderEquippedItems(Lnet/minecraft/client/entity/AbstractClientPlayer;F)V", at = @At("RETURN"))
	private void renderOffhand(AbstractClientPlayer player, float partialTicks, CallbackInfo ci, @Local(name = "event") RenderPlayerEvent.Specials.Pre event) {
		if (!event.isCanceled() && event.renderItem) {
			OffhandRenderer.renderInThirdPerson((RenderPlayer) (Object) this, player);
		}
	}
}
