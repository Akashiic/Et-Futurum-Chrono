package ganymedes01.etfuturum.tileentities;

import ganymedes01.etfuturum.blocks.BlockSculkShrieker;
import ganymedes01.etfuturum.storage.WardenWarnings;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationEventHandler;
import ganymedes01.etfuturum.world.WardenSummoner;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraftforge.common.util.FakePlayer;

public class TileEntitySculkShrieker extends TileEntityVibrationListener {

	private static final String TAG_CAN_SUMMON = "can_summon";
	private static final String TAG_WARNING_LEVEL = "warning_level";

	/** The metadata can also say so, see {@link BlockSculkShrieker#CAN_SUMMON_META}. */
	private boolean canSummon;
	private int warningLevel;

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
		EntityPlayer player = getResponsiblePlayer(source);
		if (player != null) {
			tryShriek(player);
		}
	}

	public void tryShriek(EntityPlayer player) {
		int meta = worldObj.getBlockMetadata(xCoord, yCoord, zCoord);
		if (!(worldObj.getBlock(xCoord, yCoord, zCoord) instanceof BlockSculkShrieker shrieker) || BlockSculkShrieker.isShrieking(meta)) {
			return;
		}
		warningLevel = 0;
		if (canSummon(meta) && !(player instanceof FakePlayer)) {
			warningLevel = WardenSummoner.warn(worldObj, xCoord, yCoord, zCoord, player);
			if (warningLevel == 0) {
				return;
			}
		}
		markDirty();
		shrieker.shriek(worldObj, xCoord, yCoord, zCoord, player);
	}

	/**
	 * Called when it stops shrieking, the block may already be gone.
	 */
	public void respond(int meta) {
		int level = warningLevel;
		warningLevel = 0;
		markDirty();
		if (level > 0 && canSummon(meta)) {
			WardenSummoner.respond(worldObj, xCoord, yCoord, zCoord, level);
		}
	}

	private boolean canSummon(int meta) {
		return (canSummon || BlockSculkShrieker.canSummon(meta)) && WardenSummoner.isEnabled(worldObj);
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setBoolean(TAG_CAN_SUMMON, canSummon);
		nbt.setInteger(TAG_WARNING_LEVEL, warningLevel);
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		canSummon = nbt.getBoolean(TAG_CAN_SUMMON);
		warningLevel = MathHelper.clamp_int(nbt.getInteger(TAG_WARNING_LEVEL), 0, WardenWarnings.MAX_LEVEL);
	}

	/**
	 * Shriekers only react to what players do, directly or with a mount, a projectile or an item they threw.
	 */
	public static EntityPlayer getResponsiblePlayer(Entity source) {
		if (source == null || source instanceof EntityPlayer) {
			return (EntityPlayer) source;
		}
		if (source.riddenByEntity instanceof EntityPlayer) {
			return (EntityPlayer) source.riddenByEntity;
		}
		if (source instanceof EntityItem) {
			String thrower = ((EntityItem) source).func_145800_j();
			return thrower == null ? null : source.worldObj.getPlayerEntityByName(thrower);
		}
		Entity shooter = VibrationEventHandler.getShooter(source);
		return shooter instanceof EntityPlayer ? (EntityPlayer) shooter : null;
	}
}
