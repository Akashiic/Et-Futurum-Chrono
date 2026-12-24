package ganymedes01.etfuturum.tileentities;

import ganymedes01.etfuturum.blocks.BlockCopperChest;
import ganymedes01.etfuturum.entities.EntityCopperGolem;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryLargeChest;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * Like a normal chest, but it stays when the block is replaced by another stage, and the sounds depend on the stage.
 */
public class TileEntityCopperChest extends TileEntityChest {

	private static final int CHECK_INTERVAL = 200;
	private static final double CHECK_RANGE = 5;
	private static final float LID_SPEED = 0.1F;
	private static final float CLOSE_SOUND_ANGLE = 0.5F;

	private int ticks;

	public TileEntityCopperChest() {
	}

	public TileEntityCopperChest(int type) {
		super(type);
	}

	@Override
	public String getInventoryName() {
		return hasCustomInventoryName() ? super.getInventoryName() : "container.etfuturum.copper_chest";
	}

	@Override
	public boolean shouldRefresh(Block oldBlock, Block newBlock, int oldMeta, int newMeta, World world, int x, int y, int z) {
		return !(newBlock instanceof BlockCopperChest);
	}

	@Override
	public void updateEntity() {
		checkForAdjacentChests();
		ticks++;
		if (!worldObj.isRemote && numPlayersUsing != 0 && (ticks + xCoord + yCoord + zCoord) % CHECK_INTERVAL == 0) {
			numPlayersUsing = countUsers();
		}
		prevLidAngle = lidAngle;
		if (numPlayersUsing > 0) {
			if (lidAngle == 0) {
				playLidSound("open");
			}
			lidAngle = Math.min(lidAngle + LID_SPEED, 1);
		} else if (lidAngle > 0) {
			lidAngle = Math.max(lidAngle - LID_SPEED, 0);
			if (lidAngle < CLOSE_SOUND_ANGLE && prevLidAngle >= CLOSE_SOUND_ANGLE) {
				playLidSound("close");
			}
		}
	}

	private int countUsers() {
		int users = 0;
		AxisAlignedBB range = AxisAlignedBB.getBoundingBox(xCoord, yCoord, zCoord, xCoord + 1, yCoord + 1, zCoord + 1).expand(CHECK_RANGE, CHECK_RANGE, CHECK_RANGE);
		for (EntityPlayer player : worldObj.getEntitiesWithinAABB(EntityPlayer.class, range)) {
			if (player.openContainer instanceof ContainerChest container) {
				IInventory inventory = container.getLowerChestInventory();
				if (inventory == this || inventory instanceof InventoryLargeChest large && large.isPartOfLargeChest(this)) {
					users++;
				}
			}
		}
		for (EntityCopperGolem golem : worldObj.getEntitiesWithinAABB(EntityCopperGolem.class, range)) {
			if (golem.isUsing(this)) {
				users++;
			}
		}
		return users;
	}

	/**
	 * Only one half of a double chest plays it, in the middle of both.
	 */
	private void playLidSound(String action) {
		if (adjacentChestZNeg != null || adjacentChestXNeg != null || !(getBlockType() instanceof BlockCopperChest chest)) {
			return;
		}
		double x = xCoord + (adjacentChestXPos == null ? 0.5D : 1);
		double z = zCoord + (adjacentChestZPos == null ? 0.5D : 1);
		worldObj.playSoundEffect(x, yCoord + 0.5D, z, Reference.MCAssetVer + ":block." + chest.getSoundName() + "." + action, 0.5F, worldObj.rand.nextFloat() * 0.1F + 0.9F);
	}

	/**
	 * @return How far it is open, from 0 to 1. Both halves of a double chest are the same.
	 */
	public float getOpenness(float partialTicks) {
		float openness = prevLidAngle + (lidAngle - prevLidAngle) * partialTicks;
		for (TileEntityChest other : new TileEntityChest[]{adjacentChestXNeg, adjacentChestXPos, adjacentChestZNeg, adjacentChestZPos}) {
			if (other != null) {
				openness = Math.max(openness, other.prevLidAngle + (other.lidAngle - other.prevLidAngle) * partialTicks);
			}
		}
		openness = 1 - MathHelper.clamp_float(openness, 0, 1);
		return 1 - openness * openness * openness;
	}
}
