package ganymedes01.etfuturum.mixins.early.oldtextures.client;

import ganymedes01.etfuturum.client.OldTextureRemains;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.IResourceManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TextureMap.class)
public class MixinTextureMap {

	@Shadow
	@Final
	private int textureType;

	@Inject(method = "loadTextureAtlas", at = @At("HEAD"))
	private void loadOldTextures(IResourceManager resources, CallbackInfo ci) {
		if (textureType == 0) {
			OldTextureRemains.loadBases(resources);
		}
	}
}
