package ganymedes01.etfuturum.mixins.early.sneakpose.client;

import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.client.model.SneakPose;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderPlayer;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderPlayer.class)
public class MixinRenderPlayer {

	@Unique
	private static final double ETFUTURUM$OLD_DROP = 0.125D;

	@Shadow
	public ModelBiped modelBipedMain;

	@ModifyArg(method = "doRender(Lnet/minecraft/client/entity/AbstractClientPlayer;DDDFF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/RendererLivingEntity;doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V"), index = 2)
	private double lowerPlayer(double y, @Local(argsOnly = true) AbstractClientPlayer player, @Local(argsOnly = true, ordinal = 1) float partialTicks) {
		double drop = modelBipedMain.isSneak ? SneakPose.PLAYER_DROP : 0;
		if (!(player instanceof EntityPlayerSP)) {
			return player.isSneaking() && modelBipedMain.isSneak ? y + ETFUTURUM$OLD_DROP - drop : y;
		}
		//The game has lowered the position of its own player instead, which menus don't draw it at
		return partialTicks == 1 ? y - drop : y + player.ySize - drop;
	}

	@Inject(method = "renderEquippedItems(Lnet/minecraft/client/entity/AbstractClientPlayer;F)V", at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glTranslatef(FFF)V", ordinal = 0, shift = At.Shift.AFTER, remap = false),
			slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/AbstractClientPlayer;getLocationCape()Lnet/minecraft/util/ResourceLocation;")))
	private void lowerCape(AbstractClientPlayer player, float partialTicks, CallbackInfo ci) {
		if (modelBipedMain.isSneak) {
			GL11.glTranslatef(0, SneakPose.BODY_DROP / 16, 0);
		}
	}
}
