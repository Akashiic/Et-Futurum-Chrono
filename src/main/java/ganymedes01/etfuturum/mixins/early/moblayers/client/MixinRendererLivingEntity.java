package ganymedes01.etfuturum.mixins.early.moblayers.client;

import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.EntityLivingBase;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Thin parts of mobs are lit from the side that they are seen from. Models of other mods may have their faces the wrong way round, so they keep their light.
 */
@Mixin(RendererLivingEntity.class)
public class MixinRendererLivingEntity {

	@Unique
	private final boolean etfuturum$hasTwoSidedLight = getClass().getName().startsWith("net.minecraft.") || getClass().getName().startsWith("ganymedes01.etfuturum.");

	/**
	 * Models were almost a hundredth of a block too high above the ground.
	 */
	@ModifyConstant(method = "doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V", constant = @Constant(floatValue = 0.0078125F), require = 0)
	private float etfuturum$standOnGround(float gap) {
		return 0.001F;
	}

	@Inject(method = "doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V", at = @At("HEAD"))
	private void etfuturum$lightBothSides(EntityLivingBase entity, double x, double y, double z, float yaw, float partialTicks, CallbackInfo ci) {
		if (etfuturum$hasTwoSidedLight) {
			GL11.glLightModeli(GL11.GL_LIGHT_MODEL_TWO_SIDE, GL11.GL_TRUE);
		}
	}

	@Inject(method = "doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V", at = @At("RETURN"))
	private void etfuturum$lightOneSide(EntityLivingBase entity, double x, double y, double z, float yaw, float partialTicks, CallbackInfo ci) {
		if (etfuturum$hasTwoSidedLight) {
			GL11.glLightModeli(GL11.GL_LIGHT_MODEL_TWO_SIDE, GL11.GL_FALSE);
		}
	}
}
