package ganymedes01.etfuturum.mixins.early.moblayers.client;

import net.minecraft.client.renderer.entity.Render;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Render.class)
public interface RenderAccessor {

	@Accessor("shadowSize")
	void etfuturum$setShadowSize(float size);
}
