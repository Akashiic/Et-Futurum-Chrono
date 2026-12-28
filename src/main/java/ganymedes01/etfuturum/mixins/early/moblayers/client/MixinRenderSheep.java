package ganymedes01.etfuturum.mixins.early.moblayers.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.renderer.TintedTextures;
import ganymedes01.etfuturum.lib.ModernDyeColors;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderSheep;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Dyed sheep have some of their color on the skin, which stays when they are sheared.
 */
@Mixin(RenderSheep.class)
public abstract class MixinRenderSheep extends RenderLiving {

	@Unique
	private static final ResourceLocation etfuturum$UNDERCOAT = new ResourceLocation("textures/entity/sheep_wool_undercoat.png");
	@Unique
	private static final int etfuturum$UNDERCOAT_PASS = 1;
	@Unique
	private static final int etfuturum$RAINBOW_TICKS = 25;

	@Unique
	private ModelBase etfuturum$woolModel;

	private MixinRenderSheep(ModelBase model, float shadowSize) {
		super(model, shadowSize);
	}

	@Inject(method = "shouldRenderPass(Lnet/minecraft/entity/passive/EntitySheep;IF)I", at = @At("HEAD"), cancellable = true)
	private void etfuturum$renderUndercoat(EntitySheep sheep, int pass, float partialTicks, CallbackInfoReturnable<Integer> cir) {
		if (etfuturum$woolModel != null) {
			setRenderPassModel(etfuturum$woolModel);
			etfuturum$woolModel = null;
			GL11.glPolygonOffset(0, 0);
			GL11.glDisable(GL11.GL_POLYGON_OFFSET_FILL);
			GL11.glDepthMask(true);
		}
		boolean isRainbow = sheep.hasCustomNameTag() && "jeb_".equals(sheep.getCustomNameTag());
		if (pass != etfuturum$UNDERCOAT_PASS || sheep.isInvisible() || sheep.isChild() || !isRainbow && sheep.getFleeceColor() == 0) {
			return;
		}
		etfuturum$woolModel = renderPassModel;
		setRenderPassModel(mainModel);
		bindTexture(etfuturum$UNDERCOAT);
		//The skin has the same shape, and some drivers would show parts of it instead
		GL11.glEnable(GL11.GL_POLYGON_OFFSET_FILL);
		GL11.glPolygonOffset(-1, -1);
		GL11.glDepthMask(false);
		float[][] colors = ModernDyeColors.getSheepColors();
		float[] color = colors[sheep.getFleeceColor()];
		if (isRainbow) {
			int step = sheep.ticksExisted / etfuturum$RAINBOW_TICKS + sheep.getEntityId();
			color = colors[step % colors.length];
			float[] next = colors[(step + 1) % colors.length];
			float progress = (sheep.ticksExisted % etfuturum$RAINBOW_TICKS + partialTicks) / etfuturum$RAINBOW_TICKS;
			TintedTextures.dye(color[0] + (next[0] - color[0]) * progress, color[1] + (next[1] - color[1]) * progress, color[2] + (next[2] - color[2]) * progress);
		} else {
			TintedTextures.dye(color[0], color[1], color[2]);
		}
		cir.setReturnValue(1);
	}

	@WrapOperation(method = "shouldRenderPass(Lnet/minecraft/entity/passive/EntitySheep;IF)I", at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glColor3f(FFF)V", remap = false))
	private void etfuturum$dyeWool(float red, float green, float blue, Operation<Void> original) {
		TintedTextures.dye(red, green, blue);
	}

	/**
	 * The skin gets the red of a hit with the body, once is enough.
	 */
	@Override
	protected int inheritRenderPass(EntityLivingBase sheep, int pass, float partialTicks) {
		return pass == etfuturum$UNDERCOAT_PASS ? -1 : super.inheritRenderPass(sheep, pass, partialTicks);
	}
}
