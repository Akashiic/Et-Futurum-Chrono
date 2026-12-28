package ganymedes01.etfuturum.mixins.early.signs;

import ganymedes01.etfuturum.blocks.BlockWoodSign;
import ganymedes01.etfuturum.ducks.IModernSign;
import ganymedes01.etfuturum.tileentities.SignContents;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockSign;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.Direction;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(BlockSign.class)
public abstract class MixinBlockSign extends BlockContainer {

	/** Distance of the board on a wall from the middle of the block. */
	@Unique
	private static final double etfuturum$WALL_OFFSET = 0.4375D;

	@Shadow
	private boolean field_149967_b/*isStanding*/;

	protected MixinBlockSign(Material material) {
		super(material);
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		boolean isKnown = this == Blocks.standing_sign || this == Blocks.wall_sign || (Object) this instanceof BlockWoodSign;
		if (!isKnown || !player.capabilities.allowEdit || !(world.getTileEntity(x, y, z) instanceof IModernSign sign)) {
			return super.onBlockActivated(world, x, y, z, player, side, hitX, hitY, hitZ);
		}
		SignContents contents = sign.etfuturum$getContents();
		if (world.isRemote) {
			return ((SignContents.Owner) sign).isEditable() || contents.isWaxed();
		}
		return contents.use(player, etfuturum$isFacingFront(world.getBlockMetadata(x, y, z), player.posX - x - 0.5D, player.posZ - z - 0.5D) ? SignContents.FRONT : SignContents.BACK);
	}

	@Unique
	private boolean etfuturum$isFacingFront(int meta, double x, double z) {
		if (field_149967_b) {
			double angle = Math.toRadians(meta * 22.5D);
			return x * -Math.sin(angle) + z * Math.cos(angle) >= 0;
		}
		int direction = Math.max(0, Direction.facingToDirection[(meta & 7) % 6]);
		return x * Direction.offsetX[direction] + z * Direction.offsetZ[direction] >= -etfuturum$WALL_OFFSET;
	}
}
