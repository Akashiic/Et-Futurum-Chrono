package ganymedes01.etfuturum.tileentities;

import ganymedes01.etfuturum.blocks.BlockSculkShrieker;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationEventHandler;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;

public class TileEntitySculkShrieker extends TileEntityVibrationListener {

	@Override
	public int getListenerRadius() {
		return 8;
	}

	@Override
	public boolean canReceiveVibration(VibrationEvent event, int x, int y, int z, Entity source) {
		return event == VibrationEvent.SCULK_SENSOR_CLICKING && !BlockSculkShrieker.isShrieking(getBlockMetadata()) && getResponsiblePlayer(source) != null;
	}

	@Override
	protected void onVibrationReceived(VibrationEvent event, Entity source, float distance) {
		Block block = getBlockType();
		if (block instanceof BlockSculkShrieker) {
			((BlockSculkShrieker) block).shriek(worldObj, xCoord, yCoord, zCoord);
		}
	}

	/**
	 * Shriekers only react to what players do, directly or with a mount, a projectile or an item they threw.
	 */
	private EntityPlayer getResponsiblePlayer(Entity source) {
		if (source == null || source instanceof EntityPlayer) {
			return (EntityPlayer) source;
		}
		if (source.riddenByEntity instanceof EntityPlayer) {
			return (EntityPlayer) source.riddenByEntity;
		}
		if (source instanceof EntityItem) {
			String thrower = ((EntityItem) source).func_145800_j();
			return thrower == null ? null : worldObj.getPlayerEntityByName(thrower);
		}
		Entity shooter = VibrationEventHandler.getShooter(source);
		return shooter instanceof EntityPlayer ? (EntityPlayer) shooter : null;
	}
}
