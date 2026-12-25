package ganymedes01.etfuturum.mixins.early.pose.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.pose.PlayerPoses;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityRenderer.class)
public class MixinEntityRenderer {

	@Shadow
	private Minecraft mc;

	//The game takes a higher offset for a camera that is lower
	@ModifyExpressionValue(method = "orientCamera", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/EntityLivingBase;yOffset:F", ordinal = 0))
	private float lowerCamera(float yOffset, float partialTicks) {
		return mc.renderViewEntity instanceof EntityPlayer player ? yOffset + PlayerPoses.getState(player).getCameraDrop(partialTicks) : yOffset;
	}
}
