package ganymedes01.etfuturum.mixins.early.placement;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import ganymedes01.etfuturum.shapes.BlockConnections;
import net.minecraft.block.Block;
import net.minecraft.block.BlockPane;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockPane.class)
public class MixinBlockPane {

	@ModifyReturnValue(method = "canPaneConnectTo", at = @At("RETURN"), remap = false)
	private boolean etfuturum$connect(boolean original, IBlockAccess world, int x, int y, int z, ForgeDirection direction) {
		return BlockConnections.canConnect((Block) (Object) this, world, x, y, z, direction, original);
	}
}
