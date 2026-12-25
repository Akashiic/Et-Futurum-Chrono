package ganymedes01.etfuturum.mixins.early.attackcooldown.client;

import ganymedes01.etfuturum.client.combat.AttackIndicator;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MixinMinecraft {

	@Shadow
	public MovingObjectPosition objectMouseOver;
	@Shadow
	public WorldClient theWorld;

	@Inject(method = "func_147116_af"/*clickMouse*/, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/EntityClientPlayerMP;swingItem()V"))
	private void restartOnMiss(CallbackInfo ci) {
		MovingObjectPosition target = objectMouseOver;
		if (target != null && (target.typeOfHit == MovingObjectType.MISS
				|| target.typeOfHit == MovingObjectType.BLOCK && theWorld.getBlock(target.blockX, target.blockY, target.blockZ).getMaterial() == Material.air)) {
			AttackIndicator.restart();
		}
	}
}
