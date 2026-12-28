package ganymedes01.etfuturum.mixins.early.tooluse;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import ganymedes01.etfuturum.core.handlers.ModernToolUse;
import net.minecraft.block.BlockRedstoneOre;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockRedstoneOre.class)
public class MixinBlockRedstoneOre {

	@ModifyReturnValue(method = "onBlockActivated", at = @At("RETURN"))
	private boolean takeClick(boolean used, World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		return used || ModernToolUse.isNoBlock(player.getHeldItem());
	}
}
