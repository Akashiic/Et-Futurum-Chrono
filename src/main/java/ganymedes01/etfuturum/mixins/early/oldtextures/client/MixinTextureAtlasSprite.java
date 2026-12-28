package ganymedes01.etfuturum.mixins.early.oldtextures.client;

import ganymedes01.etfuturum.client.OldTextureRemains;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.data.AnimationMetadataSection;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.awt.image.BufferedImage;

@Mixin(TextureAtlasSprite.class)
public class MixinTextureAtlasSprite {

	@Shadow
	@Final
	private String iconName;

	@Inject(method = "loadSprite", at = @At("HEAD"))
	private void replaceOldTextures(BufferedImage[] images, AnimationMetadataSection animation, boolean anisotropic, CallbackInfo ci) {
		//The ones without a domain are of the game, or replaced by a resource pack that wants them like that
		if (images.length > 0 && iconName.indexOf(':') > 0 && !iconName.startsWith("minecraft:")) {
			images[0] = OldTextureRemains.replace(images[0]);
		}
	}
}
