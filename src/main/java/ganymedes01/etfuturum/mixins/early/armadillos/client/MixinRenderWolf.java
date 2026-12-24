package ganymedes01.etfuturum.mixins.early.armadillos.client;

import ganymedes01.etfuturum.client.renderer.entity.WolfArmorRenderer;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderWolf;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityWolf;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(RenderWolf.class)
public abstract class MixinRenderWolf extends RenderLiving {

	public MixinRenderWolf(ModelBase model, float shadowSize) {
		super(model, shadowSize);
	}

	@Override
	protected void renderEquippedItems(EntityLivingBase entity, float partialTicks) {
		super.renderEquippedItems(entity, partialTicks);
		WolfArmorRenderer.render((EntityWolf) entity, partialTicks);
	}
}
