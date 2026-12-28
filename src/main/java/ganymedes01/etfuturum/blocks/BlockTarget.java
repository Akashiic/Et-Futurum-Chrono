package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.advancement.OverworldAdvancement;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.api.HoeRegistry;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

public class BlockTarget extends BaseBlock {

	private static final int BULLSEYE_POWER = 15;
	private static final double BULLSEYE_DISTANCE = 30;

	private IIcon topIcon;

	public BlockTarget() {
		super(Material.grass);
		setNames("target");
		setStepSound(soundTypeGrass);
		setHardness(0.5F);
		HoeRegistry.addToHoeArray(this);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		this.blockIcon = reg.registerIcon(getTextureName() + "_side");
		topIcon = reg.registerIcon(getTextureName() + "_top");
	}

	@Override
	public IIcon getIcon(int side, int meta) {
		return side <= 1 ? topIcon : blockIcon;
	}

	@Override
	public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity e) {
		if (world.isRemote)
			return;
		int power = world.getBlockMetadata(x, y, z);
		if (power == 0 && e instanceof IProjectile) {
			int newMeta = determinePower(world, x, y, z, e);
			world.setBlockMetadataWithNotify(x, y, z, newMeta, 3);
			Entity shooter = e instanceof EntityArrow arrow ? arrow.shootingEntity : e instanceof EntityThrowable thrown ? thrown.getThrower() : null;
			if (newMeta == BULLSEYE_POWER && shooter instanceof EntityPlayer player && isFar(player, x, z)) {
				OverworldAdvancement.BULLSEYE.award(player);
			}
			int delay = e instanceof EntityArrow ? 20 : 8;
			world.scheduleBlockUpdate(x, y, z, this, delay);
		}
	}

	private static boolean isFar(Entity shooter, int x, int z) {
		double distanceX = shooter.posX - x - 0.5D;
		double distanceZ = shooter.posZ - z - 0.5D;
		return distanceX * distanceX + distanceZ * distanceZ >= BULLSEYE_DISTANCE * BULLSEYE_DISTANCE;
	}

	private static double fractionalPos(double n) {
		return n - MathHelper.floor_double(n);
	}

	/**
	 * The projectile is somewhere inside or in front of the block when this gets called, so follow its path to where it entered.
	 */
	private MovingObjectPosition findImpact(World world, int x, int y, int z, Entity e) {
		Vec3 from = Vec3.createVectorHelper(e.posX - e.motionX, e.posY - e.motionY, e.posZ - e.motionZ);
		Vec3 to = Vec3.createVectorHelper(e.posX + e.motionX, e.posY + e.motionY, e.posZ + e.motionZ);
		MovingObjectPosition hit = collisionRayTrace(world, x, y, z, from, to);
		return hit != null ? hit : collisionRayTrace(world, x, y, z, Vec3.createVectorHelper(e.posX, e.posY, e.posZ), Vec3.createVectorHelper(x + 0.5, y + 0.5, z + 0.5));
	}

	private int determinePower(World world, int x, int y, int z, Entity e) {
		MovingObjectPosition hit = findImpact(world, x, y, z, e);
		if (hit != null && hit.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
			double xDiff = Math.abs(fractionalPos(hit.hitVec.xCoord) - 0.5);
			double yDiff = Math.abs(fractionalPos(hit.hitVec.yCoord) - 0.5);
			double zDiff = Math.abs(fractionalPos(hit.hitVec.zCoord) - 0.5);
			double finalDiff = switch (hit.sideHit) {
				case 2, 3 -> Math.max(xDiff, yDiff);
				case 4, 5 -> Math.max(yDiff, zDiff);
				default -> Math.max(xDiff, zDiff);
			};
			return Math.max(1, MathHelper.ceiling_double_int(15.0 * MathHelper.clamp_double((0.5 - finalDiff) / 0.5, 0.0, 1.0)));
		}
		return 0;
	}

	@Override
	public void updateTick(World worldIn, int x, int y, int z, Random random) {
		worldIn.setBlockMetadataWithNotify(x, y, z, 0, 3);
	}

	@Override
	public boolean canProvidePower() {
		return true;
	}

	/**
	 * If the block passes on the power of its neighbors, which comes on top of its own only with the mixin
	 */
	@Override
	public boolean shouldCheckWeakPower(IBlockAccess world, int x, int y, int z, int side) {
		return ConfigFunctions.enableModernRedstone;
	}

	@Override
	public int isProvidingStrongPower(IBlockAccess world, int x, int y, int z, int meta) {
		return isProvidingWeakPower(world, x, y, z, meta);
	}

	@Override
	public int isProvidingWeakPower(IBlockAccess world, int x, int y, int z, int meta) {
		return world.getBlockMetadata(x, y, z);
	}

	@Override
	public boolean isNormalCube(IBlockAccess world, int x, int y, int z) {
		return true;
	}

	@Override
	public boolean isNormalCube() {
		return true;
	}

}