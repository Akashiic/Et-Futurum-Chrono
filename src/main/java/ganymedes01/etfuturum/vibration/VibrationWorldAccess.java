package ganymedes01.etfuturum.vibration;

import net.minecraft.block.Block;
import net.minecraft.block.BlockBasePressurePlate;
import net.minecraft.block.BlockButton;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockLever;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.BlockTripWireHook;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IWorldAccess;
import net.minecraft.world.World;

/**
 * Finds out what blocks do by the sounds and effects they play. This also works for blocks of other mods, unlike changing all of the blocks.
 */
public class VibrationWorldAccess implements IWorldAccess {

	private final World world;

	public VibrationWorldAccess(World world) {
		this.world = world;
	}

	@Override
	public void playAuxSFX(EntityPlayer player, int id, int x, int y, int z, int data) {
		Entity source = player == null ? VibrationEventHandler.INSTANCE.getActor(world, x, y, z) : player;
		switch (id) {
			case 1001: //Dispenser that has nothing to dispense
				VibrationManager.emit(world, VibrationEvent.BLOCK_ACTIVATE, x, y, z, null, null);
				break;
			case 1003:
				VibrationManager.emit(world, isOpen(x, y, z) ? VibrationEvent.BLOCK_OPEN : VibrationEvent.BLOCK_CLOSE, x, y, z, source, null);
				break;
			case 1005: //Record in a jukebox
				VibrationManager.emit(world, VibrationEvent.BLOCK_CHANGE, x, y, z, source, null);
				break;
			case 2001:
				VibrationManager.emit(world, VibrationEvent.BLOCK_DESTROY, x, y, z, source, Block.getBlockById(data & 4095));
				break;
			case 2005: //Bone meal
				VibrationManager.emit(world, VibrationEvent.ITEM_INTERACT_FINISH, x, y, z, source, null);
				break;
			default:
				break;
		}
	}

	private boolean isOpen(int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		int meta = world.getBlockMetadata(x, y, z);
		if (block instanceof BlockDoor && (meta & 8) != 0) { //The upper half does not know if the door is open
			meta = world.getBlockMetadata(x, y - 1, z);
		}
		return (block instanceof BlockDoor || block instanceof BlockTrapDoor || block instanceof BlockFenceGate) && (meta & 4) != 0;
	}

	@Override
	public void playSound(String name, double posX, double posY, double posZ, float volume, float pitch) {
		switch (name) {
			case "tile.piston.out":
				emitFromBlock(VibrationEvent.BLOCK_ACTIVATE, posX, posY, posZ);
				break;
			case "tile.piston.in":
				emitFromBlock(VibrationEvent.BLOCK_DEACTIVATE, posX, posY, posZ);
				break;
			case "ambient.weather.thunder":
				VibrationManager.emit(world, VibrationEvent.LIGHTNING_STRIKE, posX, posY, posZ, null, null);
				break;
			case "random.click":
				onClick(posX, posY, posZ, pitch);
				break;
			case "random.bowhit":
				if (getBlock(posX, posY, posZ) instanceof BlockTripWireHook) {
					emitFromBlock(VibrationEvent.BLOCK_DETACH, posX, posY, posZ);
				}
				break;
			default:
				break;
		}
	}

	private void onClick(double posX, double posY, double posZ, float pitch) {
		Block block = getBlock(posX, posY, posZ);
		if (block instanceof BlockTripWireHook && pitch > 0.65F) {
			emitFromBlock(VibrationEvent.BLOCK_ATTACH, posX, posY, posZ);
		} else if (block instanceof BlockLever || block instanceof BlockButton || block instanceof BlockBasePressurePlate || block instanceof BlockTripWireHook) {
			emitFromBlock(pitch > 0.55F ? VibrationEvent.BLOCK_ACTIVATE : VibrationEvent.BLOCK_DEACTIVATE, posX, posY, posZ);
		}
	}

	private Block getBlock(double posX, double posY, double posZ) {
		return world.getBlock(MathHelper.floor_double(posX), MathHelper.floor_double(posY), MathHelper.floor_double(posZ));
	}

	private void emitFromBlock(VibrationEvent event, double posX, double posY, double posZ) {
		int x = MathHelper.floor_double(posX);
		int y = MathHelper.floor_double(posY);
		int z = MathHelper.floor_double(posZ);
		VibrationManager.emit(world, event, x, y, z, VibrationEventHandler.INSTANCE.getActor(world, x, y, z), null);
	}

	@Override
	public void markBlockForUpdate(int x, int y, int z) {
	}

	@Override
	public void markBlockForRenderUpdate(int x, int y, int z) {
	}

	@Override
	public void markBlockRangeForRenderUpdate(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
	}

	@Override
	public void playSoundToNearExcept(EntityPlayer player, String name, double x, double y, double z, float volume, float pitch) {
	}

	@Override
	public void spawnParticle(String name, double x, double y, double z, double speedX, double speedY, double speedZ) {
	}

	@Override
	public void onEntityCreate(Entity entity) {
	}

	@Override
	public void onEntityDestroy(Entity entity) {
	}

	@Override
	public void playRecord(String name, int x, int y, int z) {
	}

	@Override
	public void broadcastSound(int id, int x, int y, int z, int data) {
	}

	@Override
	public void destroyBlockPartially(int breakerId, int x, int y, int z, int progress) {
	}

	@Override
	public void onStaticEntitiesChanged() {
	}
}
