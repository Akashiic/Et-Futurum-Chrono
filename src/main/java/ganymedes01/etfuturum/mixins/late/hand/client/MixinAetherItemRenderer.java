package ganymedes01.etfuturum.mixins.late.hand.client;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import ganymedes01.etfuturum.client.hand.Gloves;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.gildedgames.the_aether.client.renders.AetherItemRenderer", remap = false)
public abstract class MixinAetherItemRenderer implements Gloves.Drawer {

	@Unique
	private boolean etfuturum$onlyGloves;

	@Shadow
	public abstract void renderFirstPersonArm(RenderPlayer renderPlayer, EntityClientPlayerMP player);

	@Override
	public void etfuturum$drawGloves(RenderPlayer renderPlayer, EntityClientPlayerMP player) {
		etfuturum$onlyGloves = true;
		try {
			renderFirstPersonArm(renderPlayer, player);
		} finally {
			etfuturum$onlyGloves = false;
		}
	}

	@WrapWithCondition(method = "renderFirstPersonArm", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/RenderPlayer;func_82441_a(Lnet/minecraft/entity/player/EntityPlayer;)V"/*renderFirstPersonArm*/))
	private boolean drawArm(RenderPlayer renderPlayer, EntityPlayer player) {
		return !etfuturum$onlyGloves;
	}
}
