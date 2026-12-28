package ganymedes01.etfuturum.mixins.early.falls.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import ganymedes01.etfuturum.blocks.BlockDirtPath;
import ganymedes01.etfuturum.entities.FallRules;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFarmland;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(WorldClient.class)
public class MixinWorldClient {

	/** Only the game of a player moves them, so it has to push them up by itself when farmland becomes dirt. */
	@WrapMethod(method = "func_147492_c")
	private boolean etfuturum$pushUp(int x, int y, int z, Block block, int meta, Operation<Boolean> original) {
		World world = (World) (Object) this;
		Block old = world.getBlock(x, y, z);
		boolean changed = original.call(x, y, z, block, meta);
		if ((old instanceof BlockFarmland || old instanceof BlockDirtPath) && block.renderAsNormalBlock()) {
			FallRules.pushUp(world, x, y, z);
		}
		return changed;
	}
}
