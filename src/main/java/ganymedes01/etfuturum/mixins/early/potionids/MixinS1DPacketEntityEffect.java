package ganymedes01.etfuturum.mixins.early.potionids;

import net.minecraft.network.play.server.S1DPacketEntityEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * DragonAPI makes the ID of the packet an int but still cuts it to a byte, and EndlessIDs and Ars Magica leave the packet to it.
 * Without them the ID turns into a byte right after this, so nothing changes.
 */
@Mixin(S1DPacketEntityEffect.class)
public class MixinS1DPacketEntityEffect {

	@ModifyConstant(method = "<init>(ILnet/minecraft/potion/PotionEffect;)V", constant = @Constant(intValue = 255, ordinal = 0), require = 0)
	private int keepHighIds(int mask) {
		return 0xFFFF;
	}
}
