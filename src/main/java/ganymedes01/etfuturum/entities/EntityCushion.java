package ganymedes01.etfuturum.entities;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.lib.Reference;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayer;

import java.util.List;

/**
 * Lies on a block, and players sit on it. It never moves: what would move it breaks it.
 */
public class EntityCushion extends Entity implements IEntityAdditionalSpawnData {

	private static final int COLOR = 16;
	private static final int NAME = 17;
	private static final int CHECK_INTERVAL = 100;
	/**
	 * Outlasts the lightning, which would burn the item otherwise.
	 */
	private static final int LIGHTNING_DROP_DELAY = 20;
	private static final double ANCHOR_HEIGHT = 0.015625D;
	private static final double EPSILON = 1.0E-5D;

	private int checkTicks;
	private int lightningTicks;
	private boolean occupied;

	public EntityCushion(World world) {
		super(world);
		setSize(1, 0.25F);
	}

	@Override
	protected void entityInit() {
		dataWatcher.addObject(COLOR, (byte) 0);
		dataWatcher.addObject(NAME, "");
	}

	/**
	 * The metadata of wool.
	 */
	public int getColor() {
		return dataWatcher.getWatchableObjectByte(COLOR) & 15;
	}

	public void setColor(int color) {
		dataWatcher.updateObject(COLOR, (byte) (color & 15));
	}

	public String getCustomName() {
		return dataWatcher.getWatchableObjectString(NAME);
	}

	public boolean hasCustomName() {
		return !getCustomName().isEmpty();
	}

	public void setCustomName(String name) {
		dataWatcher.updateObject(NAME, name);
	}

	@Override
	public String getCommandSenderName() {
		return hasCustomName() ? getCustomName() : super.getCommandSenderName();
	}

	@Override
	protected void writeEntityToNBT(NBTTagCompound nbt) {
		nbt.setByte("Color", (byte) getColor());
		if (hasCustomName()) {
			nbt.setString("CustomName", getCustomName());
		}
	}

	@Override
	protected void readEntityFromNBT(NBTTagCompound nbt) {
		setColor(nbt.getByte("Color"));
		setCustomName(nbt.getString("CustomName"));
	}

	/**
	 * The normal spawn packet is only exact to 1/32 of a block.
	 */
	@Override
	public void writeSpawnData(ByteBuf buffer) {
		buffer.writeDouble(posY);
	}

	@Override
	public void readSpawnData(ByteBuf buffer) {
		setPosition(posX, buffer.readDouble(), posZ);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int increments) {
	}

	@Override
	public void onUpdate() {
		prevPosX = posX;
		prevPosY = posY;
		prevPosZ = posZ;
		if (worldObj.isRemote) {
			return;
		}
		if (occupied != (riddenByEntity != null)) {
			occupied = !occupied;
			playCushionSound(occupied ? "sit" : "get_up");
		}
		if (lightningTicks > 0 && --lightningTicks == 0) {
			breakCushion(null);
		} else if (++checkTicks >= CHECK_INTERVAL) {
			checkTicks = 0;
			if (isInLava() || isInFire() || !canStayAt(worldObj, boundingBox)) {
				breakCushion(null);
			}
		}
	}

	private boolean isInLava() {
		return worldObj.getBlock(MathHelper.floor_double(posX), MathHelper.floor_double(posY), MathHelper.floor_double(posZ)).getMaterial() == Material.lava;
	}

	public boolean isInFire() {
		int x = MathHelper.floor_double(posX);
		int z = MathHelper.floor_double(posZ);
		for (int y = MathHelper.floor_double(boundingBox.minY); y <= MathHelper.floor_double(boundingBox.maxY - EPSILON); y++) {
			if (worldObj.getBlock(x, y, z).getMaterial() == Material.fire) {
				return true;
			}
		}
		return false;
	}

	public static boolean canBePlacedAt(World world, AxisAlignedBB box) {
		return canStayAt(world, box) && !isBuried(world, box) && world.getEntitiesWithinAABB(EntityCushion.class, box).isEmpty();
	}

	private static boolean canStayAt(World world, AxisAlignedBB box) {
		int x = MathHelper.floor_double((box.minX + box.maxX) / 2);
		int z = MathHelper.floor_double((box.minZ + box.maxZ) / 2);
		return hasAnchor(world, box, x, z) && !isCovered(world, box, x, z);
	}

	private static boolean hasAnchor(World world, AxisAlignedBB box, int x, int z) {
		for (int y = MathHelper.floor_double(box.minY - ANCHOR_HEIGHT); y <= MathHelper.floor_double(box.minY); y++) {
			Block block = world.getBlock(x, y, z);
			if (block.getMaterial() == Material.air || block.getMaterial().isLiquid()) {
				continue;
			}
			block.setBlockBoundsBasedOnState(world, x, y, z);
			if (y + block.getBlockBoundsMaxY() > box.minY - ANCHOR_HEIGHT && y + block.getBlockBoundsMinY() < box.minY) {
				return true;
			}
		}
		return false;
	}

	private static boolean isCovered(World world, AxisAlignedBB box, int x, int z) {
		for (int y = MathHelper.floor_double(box.minY); y <= MathHelper.floor_double(box.maxY - EPSILON); y++) {
			if (!world.getBlock(x, y, z).isNormalCube()) {
				return false;
			}
		}
		return true;
	}

	/**
	 * Whether nothing of its lower side would be outside of other blocks. Their shapes are only looked at in steps of a pixel.
	 */
	@SuppressWarnings("unchecked")
	private static boolean isBuried(World world, AxisAlignedBB box) {
		AxisAlignedBB slice = AxisAlignedBB.getBoundingBox(box.minX + EPSILON, box.minY + EPSILON, box.minZ + EPSILON, box.maxX - EPSILON, box.minY + ANCHOR_HEIGHT - EPSILON, box.maxZ - EPSILON);
		List<AxisAlignedBB> colliders = world.func_147461_a(slice);
		if (colliders.isEmpty()) {
			return false;
		}
		double y = box.minY + ANCHOR_HEIGHT / 2;
		for (int i = 0; i < 256; i++) {
			double x = box.minX + ((i & 15) + 0.5D) / 16;
			double z = box.minZ + ((i >> 4) + 0.5D) / 16;
			if (colliders.stream().noneMatch(collider -> x > collider.minX && x < collider.maxX && y > collider.minY && y < collider.maxY && z > collider.minZ && z < collider.maxZ)) {
				return false;
			}
		}
		return true;
	}

	@Override
	public boolean interactFirst(EntityPlayer player) {
		if (player.isSneaking() || riddenByEntity != null || player instanceof FakePlayer) {
			return false;
		}
		if (!worldObj.isRemote) {
			player.mountEntity(this);
		}
		return true;
	}

	/**
	 * Seats players as low as on the ground.
	 */
	@Override
	public double getMountedYOffset() {
		return 0.15D;
	}

	@Override
	public boolean hitByEntity(Entity entity) {
		return entity instanceof EntityPlayer player && attackEntityFrom(DamageSource.causePlayerDamage(player), 0);
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		if (isEntityInvulnerable() || isDead) {
			return false;
		}
		Entity attacker = source.getEntity();
		if (attacker instanceof EntityPlayer player) {
			if (!player.capabilities.allowEdit || !worldObj.canMineBlock(player, MathHelper.floor_double(posX), MathHelper.floor_double(posY), MathHelper.floor_double(posZ))) {
				return false;
			}
		} else if (attacker instanceof EntityLiving && !worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing")) {
			return false;
		}
		if (!worldObj.isRemote) {
			setBeenAttacked();
			breakCushion(attacker);
		}
		return true;
	}

	@Override
	public void onStruckByLightning(EntityLightningBolt bolt) {
		if (!worldObj.isRemote) {
			lightningTicks = LIGHTNING_DROP_DELAY;
		}
	}

	@Override
	public void moveEntity(double x, double y, double z) {
		if (!worldObj.isRemote && !isDead && x * x + y * y + z * z > 0) {
			breakCushion(null);
		}
	}

	@Override
	public void addVelocity(double x, double y, double z) {
		moveEntity(x, y, z);
	}

	private void breakCushion(Entity breaker) {
		setDead();
		playCushionSound("break");
		((WorldServer) worldObj).func_147487_a("blockcrack_" + Block.getIdFromBlock(Blocks.wool) + "_" + getColor(), posX, posY + height * 2 / 3, posZ, 10,
				width / 4, height / 4, width / 4, 0.05D);
		if (ModItems.CUSHION.isEnabled() && !(breaker instanceof EntityPlayer player && player.capabilities.isCreativeMode)) {
			ItemStack stack = ModItems.CUSHION.newItemStack(1, getColor());
			if (hasCustomName()) {
				stack.setStackDisplayName(getCustomName());
			}
			entityDropItem(stack, 0);
		}
	}

	private void playCushionSound(String sound) {
		playSound(Reference.MCAssetVer + ":entity.cushion." + sound, 1, 1);
	}

	@Override
	public ItemStack getPickedResult(MovingObjectPosition target) {
		return ModItems.CUSHION.newItemStack(1, getColor());
	}

	@Override
	public boolean canBeCollidedWith() {
		return !isDead;
	}

	@Override
	protected boolean canTriggerWalking() {
		return false;
	}
}
