package ganymedes01.etfuturum.mixins.early.maps.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.MapItemRenderer;
import net.minecraft.world.storage.MapData;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;

/**
 * In newer versions a map is as bright from each side.
 */
@Mixin(MapItemRenderer.class)
public class MixinMapItemRendererLight {

	@WrapMethod(method = "func_148250_a")
	private void drawWithoutShade(MapData data, boolean withoutPlayers, Operation<Void> original) {
		boolean isLit = GL11.glIsEnabled(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_LIGHTING);
		original.call(data, withoutPlayers);
		if (isLit) {
			GL11.glEnable(GL11.GL_LIGHTING);
		}
	}
}
