package ganymedes01.etfuturum.mixins.early.moblayers.client;

import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelVillager;
import net.minecraft.client.model.ModelWitch;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The robe is as long as its texture, and the left sleeve is the mirror image of the right one.
 */
@Mixin(ModelWitch.class)
public class MixinModelWitch extends ModelVillager {

	public MixinModelWitch(float size) {
		super(size);
	}

	@Inject(method = "<init>", at = @At("RETURN"))
	private void etfuturum$useModernShape(float size, CallbackInfo ci) {
		if ((Class<?>) getClass() != ModelWitch.class) {
			return;
		}
		villagerBody.cubeList.clear();
		villagerBody.setTextureOffset(16, 20).addBox(-4, 0, -3, 8, 12, 6, size);
		villagerBody.setTextureOffset(0, 38).addBox(-4, 0, -3, 8, 20, 6, size + 0.5F);

		ModelRenderer arms = villagerArms;
		arms.cubeList.clear();
		arms.setTextureOffset(44, 22).addBox(-8, -2, -2, 4, 8, 4, size);
		arms.setTextureOffset(40, 38).addBox(-4, 2, -2, 8, 4, 4, size);
		arms.mirror = true;
		arms.setTextureOffset(44, 22).addBox(4, -2, -2, 4, 8, 4, size);
		arms.mirror = false;
	}
}
