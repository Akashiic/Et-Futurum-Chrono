package ganymedes01.etfuturum.mixins.early.sounds;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntityNote;
import net.minecraft.tileentity.TileEntitySkull;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Note blocks sound like the mob whose head is on top of them.
 */
@Mixin(TileEntityNote.class)
public class MixinTileEntityNote {

	@Unique
	private static final String[] etfuturum$MOBS_BY_SKULL = {"skeleton", "wither_skeleton", "zombie", null, "creeper"};

	@Inject(method = "triggerNote", at = @At("HEAD"), cancellable = true)
	private void imitateMob(World world, int x, int y, int z, CallbackInfo ci) {
		String mob = etfuturum$getMobOfHead(world, x, y + 1, z);
		if (mob != null) {
			world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":block.note_block.imitate." + mob, 3.0F, 1.0F);
			VibrationManager.emit(world, VibrationEvent.NOTE_BLOCK_PLAY, x, y, z, null, null);
			ci.cancel();
		}
	}

	@Unique
	private static String etfuturum$getMobOfHead(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		if (block == ModBlocks.PIGLIN_HEAD.get()) {
			return "piglin";
		}
		if (block == ModBlocks.DRAGON_HEAD.get()) {
			return "ender_dragon";
		}
		if (block == Blocks.skull && world.getTileEntity(x, y, z) instanceof TileEntitySkull skull) {
			int type = skull.func_145904_a(); // getSkullType
			return type >= 0 && type < etfuturum$MOBS_BY_SKULL.length ? etfuturum$MOBS_BY_SKULL[type] : null;
		}
		return null;
	}
}
