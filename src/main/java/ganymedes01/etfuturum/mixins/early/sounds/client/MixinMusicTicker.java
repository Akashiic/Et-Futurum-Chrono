package ganymedes01.etfuturum.mixins.early.sounds.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.sound.BiomeMusic;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.MusicTicker;
import net.minecraft.client.audio.MusicTicker.MusicType;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MusicTicker.class)
public class MixinMusicTicker {

	@Shadow
	private ISound field_147678_c; // currentMusic

	/**
	 * The track that is playing stops when it is not this one.
	 */
	@WrapOperation(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/audio/MusicTicker$MusicType;getMusicTickerLocation()Lnet/minecraft/util/ResourceLocation;", ordinal = 0))
	private ResourceLocation keepPlaying(MusicType type, Operation<ResourceLocation> original) {
		return BiomeMusic.canKeepPlaying(type, field_147678_c) ? field_147678_c.getPositionedSoundLocation() : original.call(type);
	}

	@WrapOperation(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/audio/MusicTicker$MusicType;getMusicTickerLocation()Lnet/minecraft/util/ResourceLocation;", ordinal = 1))
	private ResourceLocation getBiomeMusic(MusicType type, Operation<ResourceLocation> original) {
		return BiomeMusic.getMusic(type);
	}

	/**
	 * MCP name: {@code getMinDelay}
	 */
	@WrapOperation(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/audio/MusicTicker$MusicType;func_148634_b()I"))
	private int getMinDelay(MusicType type, Operation<Integer> original) {
		return BiomeMusic.isWorldMusic(type) ? BiomeMusic.MIN_DELAY : original.call(type);
	}

	/**
	 * MCP name: {@code getMaxDelay}
	 */
	@WrapOperation(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/audio/MusicTicker$MusicType;func_148633_c()I"))
	private int getMaxDelay(MusicType type, Operation<Integer> original) {
		return BiomeMusic.isWorldMusic(type) ? BiomeMusic.MAX_DELAY : original.call(type);
	}
}
