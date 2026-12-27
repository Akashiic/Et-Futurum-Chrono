package ganymedes01.etfuturum.entities;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.entities.dragon.DragonBrain;
import ganymedes01.etfuturum.world.end.fight.EndDragonFight;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;

/**
 * An End crystal that a player has placed, or that is on a pillar which was built again while the dragon is summoned.
 */
public class EntityPlacedEndCrystal extends EntityEnderCrystal {

	private static final int FLAGS_WATCHER = 9;
	/** And the next two. */
	private static final int TARGET_WATCHER = 10;
	private static final int HAS_BOTTOM = 1;
	private static final int HAS_BEAM = 2;

	private int blockX, blockY, blockZ;
	private int timer = 20 + rand.nextInt(20);
	private boolean isProtected;

	public EntityPlacedEndCrystal(World world) {
		super(world);
		yOffset = 0;
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(FLAGS_WATCHER, (byte) 0);
		for (int i = 0; i < 3; i++) {
			dataWatcher.addObject(TARGET_WATCHER + i, 0);
		}
	}

	/**
	 * @param x The block that it stands on
	 */
	public void setBlockPos(int x, int y, int z) {
		blockX = x;
		blockY = y;
		blockZ = z;
	}

	private boolean hasProperty(int flag) {
		return (dataWatcher.getWatchableObjectByte(FLAGS_WATCHER) & flag) != 0;
	}

	private void setProperty(int flag, boolean value) {
		int flags = dataWatcher.getWatchableObjectByte(FLAGS_WATCHER);
		dataWatcher.updateObject(FLAGS_WATCHER, (byte) (value ? flags | flag : flags & ~flag));
	}

	public boolean showsBottom() {
		return hasProperty(HAS_BOTTOM);
	}

	public void setShowsBottom(boolean value) {
		setProperty(HAS_BOTTOM, value);
	}

	/**
	 * @return The block that its beam goes to, or null
	 */
	public ChunkCoordinates getBeamTarget() {
		if (!hasProperty(HAS_BEAM)) {
			return null;
		}
		return new ChunkCoordinates(dataWatcher.getWatchableObjectInt(TARGET_WATCHER), dataWatcher.getWatchableObjectInt(TARGET_WATCHER + 1), dataWatcher.getWatchableObjectInt(TARGET_WATCHER + 2));
	}

	public void setBeamTarget(ChunkCoordinates target) {
		if (target != null) {
			dataWatcher.updateObject(TARGET_WATCHER, target.posX);
			dataWatcher.updateObject(TARGET_WATCHER + 1, target.posY);
			dataWatcher.updateObject(TARGET_WATCHER + 2, target.posZ);
		}
		setProperty(HAS_BEAM, target != null);
	}

	/**
	 * @param value If only players in creative mode can destroy it
	 */
	public void setProtected(boolean value) {
		isProtected = value;
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		if (isProtected && !(source.getEntity() instanceof EntityPlayer player && player.capabilities.isCreativeMode)) {
			return false;
		}
		return super.attackEntityFrom(source, amount);
	}

	@Override
	public void onUpdate() {
		prevPosX = posX;
		prevPosY = posY;
		prevPosZ = posZ;
		innerRotation++;
		dataWatcher.updateObject(8, Integer.valueOf(health));

		if (worldObj.isRemote) {
			ignoreFrustumCheck = hasProperty(HAS_BEAM);
			return;
		}
		if (isDead)
			return;

		if (EndDragonFight.isActive(worldObj)) {
			int x = MathHelper.floor_double(posX);
			int y = MathHelper.floor_double(posY);
			int z = MathHelper.floor_double(posZ);
			if (worldObj.isAirBlock(x, y, z)) {
				worldObj.setBlock(x, y, z, Blocks.fire);
			}
			return;
		}

		if (worldObj.getWorldTime() % timer == 0 && isOnSuitablePlace()) {
			timer = 20 + rand.nextInt(20);
			List<? extends EntityPlacedEndCrystal> crystals = worldObj.getEntitiesWithinAABB(getClass(), AxisAlignedBB.getBoundingBox(blockX - 6, blockY + 1, blockZ - 6, blockX + 6, blockY + 2, blockZ + 6));
			if (crystals.size() == 4) {
				for (EntityPlacedEndCrystal crystal : crystals)
					if (crystal.isDead || !crystal.isOnSuitablePlace())
						return;

				int x = 0;
				int z = 0;
				for (EntityPlacedEndCrystal crystal : crystals) {
					crystal.setDead();
					x += crystal.blockX;
					z += crystal.blockZ;
				}
				setDead();
				EntityRespawnedDragon dragon = new EntityRespawnedDragon(worldObj);
				dragon.setPosition(posX, posY + 30, posZ);
				DragonBrain brain = DragonBrain.get(dragon);
				if (brain != null) {
					brain.setOrigin(Math.round(x / 4F), Math.round(z / 4F));
				}
				worldObj.spawnEntityInWorld(dragon);
			}
		}
	}

	private boolean isOnSuitablePlace() {
		if (worldObj.provider.dimensionId == 1 && worldObj.getBlock(blockX, blockY, blockZ) == Blocks.bedrock) {
			int portalCount = 0;
			for (int i = -6; i <= 6; i++)
				for (int j = -6; j <= 6; j++)
					if (worldObj.getBlock(blockX + i, blockY, blockZ + j) == Blocks.end_portal)
						portalCount++;

			return portalCount == 20;
		}

		return false;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public boolean isInRangeToRenderDist(double distance) {
		return hasProperty(HAS_BEAM) || super.isInRangeToRenderDist(distance);
	}

	@Override
	protected void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setInteger("BlockX", blockX);
		nbt.setInteger("BlockY", blockY);
		nbt.setInteger("BlockZ", blockZ);
		nbt.setBoolean("ShowBottom", showsBottom());
		nbt.setBoolean("Protected", isProtected);
		ChunkCoordinates target = getBeamTarget();
		if (target != null) {
			nbt.setIntArray("BeamTarget", new int[]{target.posX, target.posY, target.posZ});
		}
	}

	@Override
	protected void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		blockX = nbt.getInteger("BlockX");
		blockY = nbt.getInteger("BlockY");
		blockZ = nbt.getInteger("BlockZ");
		setShowsBottom(nbt.getBoolean("ShowBottom"));
		isProtected = nbt.getBoolean("Protected");
		int[] target = nbt.getIntArray("BeamTarget");
		setBeamTarget(target.length == 3 ? new ChunkCoordinates(target[0], target[1], target[2]) : null);
		if (!nbt.hasKey("ShowBottom") && nbt.hasKey("BlockY") && MathHelper.floor_double(posY) == blockY) {
			// They used to be a block too low
			posY = blockY + 1;
		}
	}
}
