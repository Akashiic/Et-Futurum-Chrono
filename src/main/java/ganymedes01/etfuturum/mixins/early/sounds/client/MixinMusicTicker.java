package ganymedes01.etfuturum.mixins.early.sounds.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.sound.BiomeMusic;
import ganymedes01.etfuturum.client.sound.FadingMusic;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.MusicTicker;
import net.minecraft.client.audio.MusicTicker.MusicType;
import net.minecraft.util.ResourceLocation;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MusicTicker.class)
public class MixinMusicTicker {

	@Shadow
	private ISound field_147678_c; // currentMusic
	@Shadow
	private int field_147676_d; // timeUntilNextMusic

	@Inject(method = "update", at = @At("HEAD"))
	private void waitInSilence(CallbackInfo ci) {
		if (BiomeMusic.isPlayerInSilence()) {
			field_147676_d = Math.max(field_147676_d, 100);
		} else if (field_147678_c == null) {
			//The option can change while it waits
			field_147676_d = Math.min(field_147676_d, BiomeMusic.limitDelay(field_147676_d));
		}
	}

	@WrapOperation(method = "update", at = @At(value = "FIELD", target = "Lnet/minecraft/client/audio/MusicTicker;field_147678_c:Lnet/minecraft/client/audio/ISound;", opcode = Opcodes.PUTFIELD))
	private void makeMusicFade(MusicTicker ticker, ISound music, Operation<Void> original) {
		original.call(ticker, music != null && BiomeMusic.isWorldTrack(music) ? new FadingMusic(music.getPositionedSoundLocation()) : music);
	}

	/**
	 * MCP name: {@code getAmbientMusicType}
	 */
	@WrapOperation(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;func_147109_W()Lnet/minecraft/client/audio/MusicTicker$MusicType;"))
	private MusicType getType(Minecraft mc, Operation<MusicType> original) {
		return BiomeMusic.getType(original.call(mc));
	}

	/**
	 * The track that is playing stops when it is not this one.
	 */
	@WrapOperation(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/audio/MusicTicker$MusicType;getMusicTickerLocation()Lnet/minecraft/util/ResourceLocation;", ordinal = 0))
	private ResourceLocation keepPlaying(MusicType type, Operation<ResourceLocation> original) {
		return BiomeMusic.canKeepPlaying(type, field_147678_c) ? field_147678_c.getPositionedSoundLocation() : BiomeMusic.getFixedMusic(type);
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
		return BiomeMusic.getMinDelay(type, original.call(type));
	}

	/**
	 * MCP name: {@code getMaxDelay}
	 */
	@WrapOperation(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/audio/MusicTicker$MusicType;func_148633_c()I"))
	private int getMaxDelay(MusicType type, Operation<Integer> original) {
		return BiomeMusic.getMaxDelay(type, original.call(type));
	}
}
