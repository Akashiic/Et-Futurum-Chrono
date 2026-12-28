package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.compat.CompatBelowCore;
import ganymedes01.etfuturum.compat.CompatWater;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.entities.EntityFallingDripstone;
import ganymedes01.etfuturum.entities.FallRules;
import ganymedes01.etfuturum.lib.RenderIDs;
import ganymedes01.etfuturum.shapes.PlantOffset;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

/**
 * Something pointed that grows from the ceiling or the floor of a cave and falls down if nothing holds it.
 * Metadata 0-4 is a stalactite (hanging), 5-9 is a stalagmite (standing). The remainder of the division by five is the thickness.
 */
public abstract class BaseSpeleothem extends Block {

	protected static final int states = 5;
	protected static final int TIP = 0;
	private static final int FRUSTUM = 1;
	private static final int MIDDLE = 2;
	private static final int BASE = 3;
	protected static final int TIP_MERGE = 4;
	/** Every other number can be a height. */
	protected static final int NO_TIP = Integer.MIN_VALUE;

	private static final float[] WIDTHS = {6 / 16F, 8 / 16F, 10 / 16F, 12 / 16F, 6 / 16F};

	private static final int MAX_STALAGMITE_DISTANCE = 10;
	private static final float GROWTH_CHANCE = 0.011377778F;

	private IIcon[] downIcons;
	private IIcon[] upIcons;

	public static final DamageSource STALACTITE_DAMAGE = new DamageSource("stalactite");
	public static final DamageSource STALAGMITE_DAMAGE = new DamageSource("stalagmite").setDamageBypassesArmor();

	protected BaseSpeleothem(Material material, String name, SoundType sound) {
		super(material);
		Utils.setBlockSound(this, sound);
		this.setBlockName(Utils.getUnlocalisedName(name));
		this.setBlockTextureName(name);
		this.setCreativeTab(EtFuturum.creativeTabBlocks);
		this.setTickRandomly(true);
	}

	/**
	 * It can only grow if it hangs from this block.
	 */
	protected abstract Block getBlockToGrowOn();

	protected abstract int getMaxGrowthLength();

	/**
	 * @return The full name of the sound for a stalactite that hits the ground
	 */
	public abstract String getLandingSound();

	public PlantOffset getOffset() {
		return PlantOffset.SPELEOTHEM;
	}

	/**
	 * Called for the topmost block of a stalactite.
	 */
	protected boolean canGrow(World world, int x, int y, int z) {
		return world.getBlock(x, y + 1, z) == getBlockToGrowOn();
	}

	/**
	 * @return true if stalagmites grow below the stalactites
	 */
	protected boolean growsStalagmites() {
		return true;
	}

	protected static boolean isHanging(int meta) {
		return meta < states;
	}

	protected static int getThickness(int meta) {
		return meta % states;
	}

	protected final boolean isSpeleothem(IBlockAccess world, int x, int y, int z, boolean hanging) {
		return world.getBlock(x, y, z) == this && isHanging(world.getBlockMetadata(x, y, z)) == hanging;
	}

	protected final boolean isUnmergedTip(IBlockAccess world, int x, int y, int z, boolean hanging) {
		return isSpeleothem(world, x, y, z, hanging) && getThickness(world.getBlockMetadata(x, y, z)) == TIP;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		downIcons = new IIcon[5];
		downIcons[0] = reg.registerIcon(getTextureName() + "_down_tip");
		downIcons[1] = reg.registerIcon(getTextureName() + "_down_frustum");
		downIcons[2] = reg.registerIcon(getTextureName() + "_down_middle");
		downIcons[3] = reg.registerIcon(getTextureName() + "_down_base");
		downIcons[4] = reg.registerIcon(getTextureName() + "_down_tip_merge");

		upIcons = new IIcon[5];
		upIcons[0] = reg.registerIcon(getTextureName() + "_up_tip");
		upIcons[1] = reg.registerIcon(getTextureName() + "_up_frustum");
		upIcons[2] = reg.registerIcon(getTextureName() + "_up_middle");
		upIcons[3] = reg.registerIcon(getTextureName() + "_up_base");
		upIcons[4] = reg.registerIcon(getTextureName() + "_up_tip_merge");

		this.blockIcon = downIcons[3];
	}

	@Override
	public int onBlockPlaced(World world, int x, int y, int z, int side, float subX, float subY, float subZ, int meta) {
		boolean hanging = side == 0 || (side != 1 && !canStay(world, x, y, z, false));
		return hanging ? 0 : states;
	}

	@Override
	public boolean canPlaceBlockOnSide(World world, int x, int y, int z, int side) {
		if (side < 2) {
			return super.canPlaceBlockOnSide(world, x, y, z, side) && canStay(world, x, y, z, side == 0);
		}
		return super.canPlaceBlockOnSide(world, x, y, z, side) && (canStay(world, x, y, z, false) || canStay(world, x, y, z, true));
	}

	@Override
	public void onBlockAdded(World world, int x, int y, int z) {
		updateThickness(world, x, y, z);
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
		if (canBlockStay(world, x, y, z)) {
			updateThickness(world, x, y, z);
		} else {
			world.scheduleBlockUpdate(x, y, z, this, isHanging(world.getBlockMetadata(x, y, z)) ? 2 : 1);
		}
	}

	private void updateThickness(World world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		int newMeta = calculateMeta(world, x, y, z, isHanging(meta));
		if (meta != newMeta) {
			world.setBlockMetadataWithNotify(x, y, z, newMeta, 3);
		}
	}

	private int calculateMeta(World world, int x, int y, int z, boolean hanging) {
		int front = hanging ? y - 1 : y + 1;
		int back = hanging ? y + 1 : y - 1;
		int thickness;
		if (isSpeleothem(world, x, front, z, !hanging)) {
			thickness = TIP_MERGE;
		} else if (!isSpeleothem(world, x, front, z, hanging)) {
			thickness = TIP;
		} else {
			int frontThickness = getThickness(world.getBlockMetadata(x, front, z));
			if (frontThickness == TIP || frontThickness == TIP_MERGE) {
				thickness = FRUSTUM;
			} else {
				thickness = isSpeleothem(world, x, back, z, hanging) ? MIDDLE : BASE;
			}
		}
		return hanging ? thickness : thickness + states;
	}

	@Override
	public boolean canBlockStay(World world, int x, int y, int z) {
		return canStay(world, x, y, z, isHanging(world.getBlockMetadata(x, y, z)));
	}

	protected final boolean canStay(World world, int x, int y, int z, boolean hanging) {
		int back = hanging ? y + 1 : y - 1;
		return isSpeleothem(world, x, back, z, hanging) || world.isSideSolid(x, back, z, hanging ? ForgeDirection.DOWN : ForgeDirection.UP);
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		if (world.isRemote) {
			return;
		}
		boolean hanging = isHanging(world.getBlockMetadata(x, y, z));
		if (!canStay(world, x, y, z, hanging)) {
			if (hanging) {
				dropStalactite(world, x, y, z);
			} else {
				world.func_147480_a/*destroyBlock*/(x, y, z, true);
			}
			return;
		}
		//Only the block a stalactite hangs from handles everything that is random
		if (hanging && !isSpeleothem(world, x, y + 1, z, true)) {
			updateStalactite(world, x, y, z, random);
		}
	}

	/**
	 * Called at random intervals for the topmost block of a stalactite.
	 */
	protected void updateStalactite(World world, int x, int y, int z, Random random) {
		if (random.nextFloat() < GROWTH_CHANCE) {
			grow(world, x, y, z, random);
		}
	}

	protected final void dropStalactite(World world, int x, int y, int z) {
		for (int fallY = y; isSpeleothem(world, x, fallY, z, true); fallY--) {
			int meta = world.getBlockMetadata(x, fallY, z);
			boolean tip = getThickness(meta) == TIP || getThickness(meta) == TIP_MERGE;
			world.setBlock(x, fallY, z, CompatWater.getBlockLeftBehind(world, x, fallY, z), 0, 2); //The remaining blocks fall as well so they do not need an update
			world.notifyBlockChange(x, fallY, z, this);
			EntityFallingDripstone entity = new EntityFallingDripstone(world, x + 0.5D, fallY + 0.5D, z + 0.5D, this, tip ? TIP : meta);
			if (tip) {
				entity.setDamagePerBlock(Math.max(1 + y - fallY, 6));
			}
			world.spawnEntityInWorld(entity);
			if (tip) {
				break;
			}
		}
	}

	/**
	 * @return The Y coordinate of the unmerged tip of a stalactite, or {@link #NO_TIP}
	 */
	protected final int findTip(World world, int x, int y, int z, int maxLength) {
		for (int i = 0; i < maxLength && isSpeleothem(world, x, y - i, z, true); i++) {
			if (isUnmergedTip(world, x, y - i, z, true)) {
				return y - i;
			}
		}
		return NO_TIP;
	}

	/**
	 * Tries to grow the stalactite or the stalagmite below it.
	 *
	 * @param y Has to be the topmost block of the stalactite
	 */
	public boolean grow(World world, int x, int y, int z, Random random) {
		if (!canGrow(world, x, y, z)) {
			return false;
		}
		int tipY = findTip(world, x, y, z, getMaxGrowthLength());
		if (tipY == NO_TIP || !(world.isAirBlock(x, tipY - 1, z) || isUnmergedTip(world, x, tipY - 1, z, false))) {
			return false;
		}
		if (!growsStalagmites() || random.nextBoolean()) {
			return world.isAirBlock(x, tipY - 1, z) && world.setBlock(x, tipY - 1, z, this, TIP, 3);
		}
		return growStalagmite(world, x, tipY, z);
	}

	private boolean growStalagmite(World world, int x, int tipY, int z) {
		for (int y = tipY - 1, minY = Math.max(tipY - MAX_STALAGMITE_DISTANCE, CompatBelowCore.getMinY(world) + 1); y >= minY; y--) {
			if (world.getBlock(x, y, z).getMaterial().isLiquid()) {
				return false;
			}
			if (isUnmergedTip(world, x, y, z, false)) {
				return world.isAirBlock(x, y + 1, z) && world.setBlock(x, y + 1, z, this, states, 3);
			}
			if (world.isAirBlock(x, y, z) && canStay(world, x, y, z, false)) {
				return world.setBlock(x, y, z, this, states, 3);
			}
			if (!canDripThrough(world, x, y, z)) {
				return false;
			}
		}
		return false;
	}

	/**
	 * Hurts entities that fall on the tip of a stalagmite.
	 */
	protected final void hurtFallenEntity(World world, int x, int y, int z, Entity entity, float distance) {
		if (!world.isRemote && isUnmergedTip(world, x, y, z, false)) {
			//Like a fall from 2.5 blocks higher, with twice the damage. The normal fall damage is swallowed by the invulnerability after this hit.
			int damage = ConfigFunctions.enableModernFalls ? FallRules.getDamage(distance + 2.5F, 2.0F) : MathHelper.ceiling_float_int((distance + 2.5F - 3.0F) * 2.0F);
			if (damage > 0) {
				entity.attackEntityFrom(STALAGMITE_DAMAGE, damage);
			}
		}
	}

	protected static boolean canDripThrough(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		return block.isAir(world, x, y, z) || (!block.isOpaqueCube() && !block.getMaterial().isLiquid() && block.getCollisionBoundingBoxFromPool(world, x, y, z) == null);
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess access, int x, int y, int z) {
		int meta = access.getBlockMetadata(x, y, z);
		boolean tip = getThickness(meta) == TIP;
		float offset = (1.0F - WIDTHS[getThickness(meta)]) / 2.0F;
		float offsetX = (float) getOffset().getX(x, z);
		float offsetZ = (float) getOffset().getZ(x, z);
		setBlockBounds(offset + offsetX, tip && isHanging(meta) ? 0.3125F : 0.0F, offset + offsetZ, 1.0F - offset + offsetX, tip && !isHanging(meta) ? 0.6875F : 1.0F, 1.0F - offset + offsetZ);
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
		setBlockBoundsBasedOnState(world, x, y, z);
		return super.getCollisionBoundingBoxFromPool(world, x, y, z);
	}

	@Override
	public int getMobilityFlag() {
		return 1;
	}

	@Override
	public IIcon getIcon(int side, int meta) {
		return meta < states ? downIcons[meta % states] : upIcons[meta % states];
	}

	@Override
	public int getRenderType() {
		return RenderIDs.POINTED_DRIPSTONE;
	}

	@Override
	public boolean isOpaqueCube() {
		return false;
	}

	@Override
	public boolean renderAsNormalBlock() {
		return false;
	}

	@Override
	public String getItemIconName() {
		return getTextureName();
	}
}
