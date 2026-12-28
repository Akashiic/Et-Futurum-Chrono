package ganymedes01.etfuturum.mixins.early.commandblock;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.core.utils.helpers.OperatorBlocks;
import ganymedes01.etfuturum.network.BlockEditorOpenMessage;
import net.minecraft.entity.EntityMinecartCommandBlock;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The server opens the GUI, as only it knows all settings.
 */
@Mixin(EntityMinecartCommandBlock.class)
public abstract class MixinEntityMinecartCommandBlock extends EntityMinecart {

	private MixinEntityMinecartCommandBlock(World world) {
		super(world);
	}

	@Inject(method = "interactFirst", at = @At("HEAD"), cancellable = true)
	private void etfuturum$openEditor(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
		if (!worldObj.isRemote && player instanceof EntityPlayerMP playerMP && OperatorBlocks.canUse(player)) {
			EtFuturum.networkWrapper.sendTo(new BlockEditorOpenMessage((EntityMinecartCommandBlock) (Object) this), playerMP);
		}
		cir.setReturnValue(super.interactFirst(player));
	}
}
