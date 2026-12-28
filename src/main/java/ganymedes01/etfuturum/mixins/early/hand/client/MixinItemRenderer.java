package ganymedes01.etfuturum.mixins.early.hand.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import ganymedes01.etfuturum.client.hand.EquipAnimation;
import ganymedes01.etfuturum.client.hand.HandMatrix;
import ganymedes01.etfuturum.client.hand.HandMirror;
import ganymedes01.etfuturum.client.hand.HandPlacer;
import ganymedes01.etfuturum.client.hand.HandTransform;
import ganymedes01.etfuturum.client.hand.MapBackground;
import ganymedes01.etfuturum.client.renderer.item.HeldItemPose;
import ganymedes01.etfuturum.client.renderer.item.ModernItemModels;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Holds and moves things like newer versions do. The code of the game still runs, with one more transform before each thing is drawn.
 */
@Mixin(ItemRenderer.class)
public class MixinItemRenderer {

	@Shadow
	private Minecraft mc;
	@Shadow
	private ItemStack itemToRender;
	@Shadow
	private float equippedProgress;
	@Shadow
	private float prevEquippedProgress;
	@Shadow
	private int equippedItemSlot;

	@WrapOperation(method = "renderItemInFirstPerson", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemRenderer;renderItem(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;ILnet/minecraftforge/client/IItemRenderer$ItemRenderType;)V", remap = false))
	private void placeItem(ItemRenderer renderer, EntityLivingBase holder, ItemStack stack, int pass, ItemRenderType type, Operation<Void> original, float partialTicks) {
		boolean leftHand = HandMirror.isMirrored();
		boolean isPlaced = HandPlacer.begin(mc.thePlayer, stack, partialTicks);
		try {
			if (isPlaced) {
				HeldItemPose.drawBlock(ModernItemModels.Place.FIRST_PERSON, () -> original.call(renderer, holder, stack, pass, type));
			} else {
				original.call(renderer, holder, stack, pass, type);
			}
		} finally {
			if (isPlaced) {
				HandPlacer.end(leftHand);
			}
		}
	}

	/**
	 * The first call is for the arms that hold a map.
	 */
	@WrapOperation(method = "renderItemInFirstPerson", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/RenderPlayer;renderFirstPersonArm(Lnet/minecraft/entity/player/EntityPlayer;)V", ordinal = 0))
	private void placeMapArm(RenderPlayer renderPlayer, EntityPlayer player, Operation<Void> original, float partialTicks, @Share("arms") LocalIntRef arms) {
		boolean leftHand = arms.get() == 1;
		arms.set(arms.get() + 1);
		if (player.isInvisible()) {
			return;
		}
		HandPlacer.multiply(HandTransform.mapArm(leftHand, player.getSwingProgress(partialTicks), etfuturum$getPitch(partialTicks), etfuturum$getHeight(partialTicks)));
		if (leftHand) {
			HandMirror.mirror();
		}
		original.call(renderPlayer, player);
		HandMirror.setMirrored(false);
	}

	@ModifyExpressionValue(method = "renderItemInFirstPerson", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/ItemRenderer;RES_MAP_BACKGROUND:Lnet/minecraft/util/ResourceLocation;"))
	private ResourceLocation placeMap(ResourceLocation background, float partialTicks) {
		HandMatrix matrix = HandTransform.mapPaper(mc.thePlayer.getSwingProgress(partialTicks), etfuturum$getPitch(partialTicks), etfuturum$getHeight(partialTicks));
		HandPlacer.multiply(matrix);
		GL11.glDisable(GL11.GL_LIGHTING); // Maps are as bright from each side. It is turned off after the hands anyway.
		return MapBackground.get(itemToRender, background);
	}

	@Unique
	private float etfuturum$getPitch(float partialTicks) {
		EntityClientPlayerMP player = mc.thePlayer;
		return player.prevRotationPitch + (player.rotationPitch - player.prevRotationPitch) * partialTicks;
	}

	@Unique
	private float etfuturum$getHeight(float partialTicks) {
		return prevEquippedProgress + (equippedProgress - prevEquippedProgress) * partialTicks;
	}

	@Inject(method = "updateEquippedItem", at = @At("HEAD"))
	private void replaceAtOnce(CallbackInfo ci) {
		EntityClientPlayerMP player = mc.thePlayer;
		ItemStack held = player.inventory.getCurrentItem();
		if (EquipAnimation.isSkipped(itemToRender, held, equippedItemSlot == player.inventory.currentItem)) {
			itemToRender = held;
			equippedItemSlot = player.inventory.currentItem;
		}
	}

	@Inject(method = "updateEquippedItem", at = @At("RETURN"))
	private void lowerWhilePaddling(CallbackInfo ci) {
		EntityClientPlayerMP player = mc.thePlayer;
		if (EquipAnimation.isPaddling(player)) {
			equippedProgress = Math.max(0, prevEquippedProgress - EquipAnimation.SPEED);
			if (equippedProgress < EquipAnimation.HIDDEN) {
				itemToRender = player.inventory.getCurrentItem();
				equippedItemSlot = player.inventory.currentItem;
			}
		}
	}
}
