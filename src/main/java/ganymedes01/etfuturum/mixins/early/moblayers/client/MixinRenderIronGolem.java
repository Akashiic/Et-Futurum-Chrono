package ganymedes01.etfuturum.mixins.early.moblayers.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderIronGolem;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * Iron golems that have lost health have cracks.
 */
@Mixin(RenderIronGolem.class)
public abstract class MixinRenderIronGolem extends RenderLiving {

	/** For less than a quarter, half and three quarters of the health. */
	@Unique
	private static final ResourceLocation[] etfuturum$CRACKS = {
			new ResourceLocation("textures/entity/iron_golem_crackiness_high.png"),
			new ResourceLocation("textures/entity/iron_golem_crackiness_medium.png"),
			new ResourceLocation("textures/entity/iron_golem_crackiness_low.png")};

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
}
