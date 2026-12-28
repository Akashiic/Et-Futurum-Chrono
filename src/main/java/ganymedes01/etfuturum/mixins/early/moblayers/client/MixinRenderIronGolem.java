package ganymedes01.etfuturum.mixins.early.moblayers.client;

import ganymedes01.etfuturum.client.renderer.entity.EntityBlocks;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelIronGolem;
import net.minecraft.client.renderer.entity.RenderIronGolem;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Iron golems that have lost health have cracks. The flower for villagers is smaller.
 */
@Mixin(RenderIronGolem.class)
public abstract class MixinRenderIronGolem extends RenderLiving {

	/** For less than a quarter, half and three quarters of the health. */
	@Unique
	private static final ResourceLocation[] etfuturum$CRACKS = {
			new ResourceLocation("textures/entity/iron_golem_crackiness_high.png"),
			new ResourceLocation("textures/entity/iron_golem_crackiness_medium.png"),
			new ResourceLocation("textures/entity/iron_golem_crackiness_low.png")};

	@Shadow
	@Final
	private ModelIronGolem ironGolemModel;

	private MixinRenderIronGolem(ModelBase model, float shadowSize) {
		super(model, shadowSize);
	}

	@Override
	protected int shouldRenderPass(EntityLivingBase golem, int pass, float partialTicks) {
		int crack = (int) (golem.getHealth() / golem.getMaxHealth() * (etfuturum$CRACKS.length + 1));
		if (pass != 0 || golem.isInvisible() || crack < 0 || crack >= etfuturum$CRACKS.length) {
			return super.shouldRenderPass(golem, pass, partialTicks);
		}
		setRenderPassModel(mainModel);
		bindTexture(etfuturum$CRACKS[crack]);
		return 1;
	}

	@Override
	protected int inheritRenderPass(EntityLivingBase golem, int pass, float partialTicks) {
		return -1;
	}

	@Inject(method = "renderEquippedItems(Lnet/minecraft/entity/monster/EntityIronGolem;F)V", at = @At("HEAD"), cancellable = true)
	private void holdFlower(EntityIronGolem golem, float partialTicks, CallbackInfo ci) {
		if (golem.getHoldRoseTick() != 0) {
			GL11.glPushMatrix();
			ironGolemModel.ironGolemRightArm.postRender(0.0625F);
			GL11.glTranslatef(-0.6875F, 1.5625F, -0.4375F);
			GL11.glScalef(0.5F, 0.5F, 0.5F);
			GL11.glRotatef(-90, 1, 0, 0);
			GL11.glColor4f(1, 1, 1, 1);
			bindTexture(TextureMap.locationBlocksTexture);
			EntityBlocks.render(field_147909_c, Blocks.red_flower, 0);
			GL11.glPopMatrix();
		}
		ci.cancel();
	}
}
