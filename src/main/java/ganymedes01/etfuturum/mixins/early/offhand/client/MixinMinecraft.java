package ganymedes01.etfuturum.mixins.early.offhand.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import ganymedes01.etfuturum.client.offhand.OffhandClient;
import ganymedes01.etfuturum.client.offhand.OffhandRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Minecraft.class)
public class MixinMinecraft {

	@WrapMethod(method = "func_147121_ag"/*rightClickMouse*/)
	private void useBothHands(Operation<Void> original) {
		OffhandClient.rightClick(original::call);
	}

	@ModifyExpressionValue(method = "func_147121_ag"/*rightClickMouse*/, at = {
			@At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/PlayerControllerMP;interactWithEntitySendPacket(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/entity/Entity;)Z"),
			@At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/PlayerControllerMP;onPlayerRightClick(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/world/World;Lnet/minecraft/item/ItemStack;IIIILnet/minecraft/util/Vec3;)Z"),
			@At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/PlayerControllerMP;sendUseItem(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/world/World;Lnet/minecraft/item/ItemStack;)Z")
	})
	private boolean rememberResult(boolean acted) {
		OffhandClient.setActed(acted);
		return acted;
	}

	@ModifyExpressionValue(method = "func_147121_ag"/*rightClickMouse*/, at = @At(value = "INVOKE", target = "Lnet/minecraftforge/event/ForgeEventFactory;onPlayerInteract(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraftforge/event/entity/player/PlayerInteractEvent$Action;IIIILnet/minecraft/world/World;)Lnet/minecraftforge/event/entity/player/PlayerInteractEvent;", remap = false))
	private PlayerInteractEvent rememberCancellation(PlayerInteractEvent event) {
		OffhandClient.setActed(event.isCanceled());
		return event;
	}

	@ModifyExpressionValue(method = "func_147121_ag"/*rightClickMouse*/, at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/EntityRenderer;itemRenderer:Lnet/minecraft/client/renderer/ItemRenderer;", opcode = Opcodes.GETFIELD))
	private ItemRenderer moveUsedHand(ItemRenderer renderer) {
		return OffhandRenderer.getRenderer(renderer);
	}
}
