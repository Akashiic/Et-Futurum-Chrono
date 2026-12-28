package ganymedes01.etfuturum.mixins.early.jukebox;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.core.utils.JukeboxSongs;
import ganymedes01.etfuturum.ducks.IModernJukebox;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockJukebox;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockJukebox.class)
public abstract class MixinBlockJukebox extends BlockContainer {

	@Unique
	private static final int MAX_POWER = 15;
	@Unique
	private static final double EJECT_HEIGHT = 1.01D;
	@Unique
	private static final double PLAYLIST_EJECT_HEIGHT = 2.2D;
	@Unique
	private static final double EJECT_SPREAD = 0.7D;

	private MixinBlockJukebox(Material material) {
		super(material);
	}

	@Inject(method = "func_149926_b", at = @At("TAIL"))
	private void etfuturum$onInserted(World world, int x, int y, int z, ItemStack stack, CallbackInfo ci) {
		if (!world.isRemote && world.getTileEntity(x, y, z) instanceof IModernJukebox jukebox) {
			jukebox.etfuturum$onRecordChanged();
		}
	}

	@WrapOperation(method = "func_149925_e", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;spawnEntityInWorld(Lnet/minecraft/entity/Entity;)Z"))
	private boolean etfuturum$onEjected(World world, Entity item, Operation<Boolean> original, World sameWorld, int x, int y, int z) {
		if (JukeboxSongs.getPlaylist(world, x, y, z) != null) {
			item.setPosition(x + 0.5D, y + PLAYLIST_EJECT_HEIGHT, z + 0.5D);
		} else {
			item.setPosition(x + 0.5D + (world.rand.nextFloat() - 0.5D) * EJECT_SPREAD, y + EJECT_HEIGHT, z + 0.5D + (world.rand.nextFloat() - 0.5D) * EJECT_SPREAD);
		}
		boolean spawned = original.call(world, item);
		if (world.getTileEntity(x, y, z) instanceof IModernJukebox jukebox) {
			jukebox.etfuturum$onRecordChanged();
		}
		return spawned;
	}

	@ModifyReturnValue(method = "getComparatorInputOverride", at = @At("RETURN"))
	private int etfuturum$getOutputOfSong(int original, World world, int x, int y, int z, int side) {
		return world.getTileEntity(x, y, z) instanceof BlockJukebox.TileEntityJukebox jukebox ? JukeboxSongs.getComparatorOutput(jukebox.func_145856_a(), original) : original;
	}

	/**
	 * It only reaches the neighbors with the modern redstone, because the block also passes power on
	 */
	@Override
	public int isProvidingWeakPower(IBlockAccess world, int x, int y, int z, int side) {
		return world.getTileEntity(x, y, z) instanceof IModernJukebox jukebox && jukebox.etfuturum$isPlaying() ? MAX_POWER : 0;
	}
}
