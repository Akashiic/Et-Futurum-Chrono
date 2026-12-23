package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.particle.CustomParticles;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.entities.EntityFallingDripstone;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.lib.RenderIDs;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

/**
 * Metadata 0-4 is a stalactite (hanging), 5-9 is a stalagmite (standing). The remainder of the division by five is the thickness.
 */
public class BlockPointedDripstone extends Block {

	private static final int states = 5;
	private static final int TIP = 0;
	private static final int FRUSTUM = 1;
	private static final int MIDDLE = 2;
	private static final int BASE = 3;
	private static final int TIP_MERGE = 4;

	private static final float[] WIDTHS = {6 / 16F, 8 / 16F, 10 / 16F, 12 / 16F, 6 / 16F};

	private static final int MAX_GROWTH_LENGTH = 7;
	private static final int MAX_STALAGMITE_DISTANCE = 10;
	private static final int MAX_DRIP_LENGTH = 11;
	private static final float GROWTH_CHANCE = 0.011377778F;
	private static final float WATER_TRANSFER_CHANCE = 0.17578125F;
	private static final float LAVA_TRANSFER_CHANCE = 0.05859375F;

	private static final int WATER_COLOR = 0xFF334DFF;
	private static final int LAVA_COLOR = 0xFFFF5A1E;

	private IIcon[] downIcons;
	private IIcon[] upIcons;

	public static final DamageSource STALACTITE_DAMAGE = new DamageSource("stalactite");
	public static final DamageSource STALAGMITE_DAMAGE = new DamageSource("stalagmite").setDamageBypassesArmor();

	public BlockPointedDripstone() {
		super(Material.rock);
		Utils.setBlockSound(this, ModSounds.soundPointedDripstone);
		this.setHardness(1.5F);
		this.setResistance(3F);
		this.setHarvestLevel("pickaxe", 0);
		this.setBlockName(Utils.getUnlocalisedName("pointed_dripstone"));
		this.setBlockTextureName("pointed_dripstone");
		this.setCreativeTab(EtFuturum.creativeTabBlocks);
		this.setTickRandomly(true);
	}

	private static boolean isHanging(int meta) {
		return meta < states;
	}

	private static int getThickness(int meta) {
		return meta % states;
	}

	private boolean isDripstone(IBlockAccess world, int x, int y, int z, boolean hanging) {
		return world.getBlock(x, y, z) == this && isHanging(world.getBlockMetadata(x, y, z)) == hanging;
	}

	private boolean isUnmergedTip(IBlockAccess world, int x, int y, int z, boolean hanging) {
		return isDripstone(world, x, y, z, hanging) && getThickness(world.getBlockMetadata(x, y, z)) == TIP;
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
		if (isDripstone(world, x, front, z, !hanging)) {
			thickness = TIP_MERGE;
		} else if (!isDripstone(world, x, front, z, hanging)) {
			thickness = TIP;
		} else {
			int frontThickness = getThickness(world.getBlockMetadata(x, front, z));
			if (frontThickness == TIP || frontThickness == TIP_MERGE) {
				thickness = FRUSTUM;
			} else {
				thickness = isDripstone(world, x, back, z, hanging) ? MIDDLE : BASE;
			}
		}
		return hanging ? thickness : thickness + states;
	}

	@Override
	public boolean canBlockStay(World world, int x, int y, int z) {
		return canStay(world, x, y, z, isHanging(world.getBlockMetadata(x, y, z)));
	}

	private boolean canStay(World world, int x, int y, int z, boolean hanging) {
		int back = hanging ? y + 1 : y - 1;
		return isDripstone(world, x, back, z, hanging) || world.isSideSolid(x, back, z, hanging ? ForgeDirection.DOWN : ForgeDirection.UP);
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
		if (hanging && !isDripstone(world, x, y + 1, z, true)) {
			transferFluid(world, x, y, z, random.nextFloat());
			if (random.nextFloat() < GROWTH_CHANCE) {
				grow(world, x, y, z, random);
			}
		}
	}

	private void dropStalactite(World world, int x, int y, int z) {
		for (int fallY = y; isDripstone(world, x, fallY, z, true); fallY--) {
			int meta = world.getBlockMetadata(x, fallY, z);
			boolean tip = getThickness(meta) == TIP || getThickness(meta) == TIP_MERGE;
			world.setBlock(x, fallY, z, Blocks.air, 0, 2); //The remaining blocks fall as well so they do not need an update
			world.notifyBlockChange(x, fallY, z, this);
			EntityFallingDripstone entity = new EntityFallingDripstone(world, x + 0.5D, fallY + 0.5D, z + 0.5D, tip ? TIP : meta);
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
	 * @return The Y coordinate of the unmerged tip of a stalactite, or -1 if there is none
	 */
	private int findTip(World world, int x, int y, int z, int maxLength) {
		for (int i = 0; i < maxLength && isDripstone(world, x, y - i, z, true); i++) {
			if (isUnmergedTip(world, x, y - i, z, true)) {
				return y - i;
			}
		}
		return -1;
	}

	/**
	 * Tries to grow the stalactite or the stalagmite below it. Needs a dripstone block with a water source on top of it.
	 *
	 * @param y Has to be the topmost block of the stalactite
	 */
	public boolean grow(World world, int x, int y, int z, Random random) {
		if (world.getBlock(x, y + 1, z) != ModBlocks.DRIPSTONE_BLOCK.get() || getFluid(world, x, y + 2, z) != Material.water) {
			return false;
		}
		int tipY = findTip(world, x, y, z, MAX_GROWTH_LENGTH);
		if (tipY == -1 || !(world.isAirBlock(x, tipY - 1, z) || isUnmergedTip(world, x, tipY - 1, z, false))) {
			return false;
		}
		if (random.nextBoolean()) {
			return world.isAirBlock(x, tipY - 1, z) && world.setBlock(x, tipY - 1, z, this, TIP, 3);
		}
		return growStalagmite(world, x, tipY, z);
	}

	private boolean growStalagmite(World world, int x, int tipY, int z) {
		for (int y = tipY - 1; y >= tipY - MAX_STALAGMITE_DISTANCE && y > 0; y--) {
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
	 * @return The material of the fluid if there is a source block at the position, otherwise null. Mud counts as water.
	 */
	private static Material getFluid(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		if (block == ModBlocks.MUD.get()) {
			return world.provider.isHellWorld ? null : Material.water;
		}
		if ((block.getMaterial() == Material.water || block.getMaterial() == Material.lava) && world.getBlockMetadata(x, y, z) == 0) {
			return block.getMaterial();
		}
		return null;
	}

	private static boolean canDripThrough(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		return block.isAir(world, x, y, z) || (!block.isOpaqueCube() && !block.getMaterial().isLiquid() && block.getCollisionBoundingBoxFromPool(world, x, y, z) == null);
	}

	private void transferFluid(World world, int x, int y, int z, float chance) {
		Material fluid = getFluid(world, x, y + 2, z);
		if (fluid == null || chance >= (fluid == Material.water ? WATER_TRANSFER_CHANCE : LAVA_TRANSFER_CHANCE)) {
			return;
		}
		int tipY = findTip(world, x, y, z, MAX_DRIP_LENGTH);
		if (tipY == -1) {
			return;
		}
		if (world.getBlock(x, y + 2, z) == ModBlocks.MUD.get()) {
			world.setBlock(x, y + 2, z, Blocks.clay);
			return;
		}
		for (int cauldronY = tipY - 1; cauldronY > tipY - MAX_DRIP_LENGTH && cauldronY >= 0; cauldronY--) {
			if (world.getBlock(x, cauldronY, z) == Blocks.cauldron) {
				fillCauldron(world, x, cauldronY, z, fluid);
				return;
			}
			if (!canDripThrough(world, x, cauldronY, z)) {
				return;
			}
		}
	}

	private void fillCauldron(World world, int x, int y, int z, Material fluid) {
		int level = world.getBlockMetadata(x, y, z);
		String sound;
		if (fluid == Material.water && level < 3) {
			Blocks.cauldron.func_150024_a/*setWaterLevel*/(world, x, y, z, level + 1);
			sound = ":block.pointed_dripstone.drip_water_into_cauldron";
		} else if (fluid == Material.lava && level == 0 && ModBlocks.LAVA_CAULDRON.isEnabled()) {
			world.setBlock(x, y, z, ModBlocks.LAVA_CAULDRON.get());
			sound = ":block.pointed_dripstone.drip_lava_into_cauldron";
		} else {
			return;
		}
		world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + sound, 1.0F, 1.0F);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void randomDisplayTick(World world, int x, int y, int z, Random random) {
		if (!isUnmergedTip(world, x, y, z, true)) {
			return;
		}
		float chance = random.nextFloat();
		if (chance > 0.12F) {
			return;
		}
		int root = y;
		for (int i = 0; i < MAX_DRIP_LENGTH && isDripstone(world, x, root, z, true); i++) {
			root++;
		}
		Material fluid = getFluid(world, x, root + 1, z);
		if (fluid != null || chance < 0.02F) {
			boolean lava = fluid == null ? world.provider.isHellWorld : fluid == Material.lava;
			CustomParticles.spawnDrippingParticleWithSound(world, x + 0.5D, y + 0.25D, z + 0.5D,
					Reference.MCAssetVer + (lava ? ":block.pointed_dripstone.drip_lava" : ":block.pointed_dripstone.drip_water"), lava ? LAVA_COLOR : WATER_COLOR, !lava);
		}
	}

	@Override
	public void onFallenUpon(World world, int x, int y, int z, Entity entity, float distance) {
		if (!world.isRemote && isUnmergedTip(world, x, y, z, false)) {
			//Like a fall from 2.5 blocks higher, with twice the damage. The normal fall damage is swallowed by the invulnerability after this hit.
			int damage = MathHelper.ceiling_float_int((distance + 2.5F - 3.0F) * 2.0F);
			if (damage > 0) {
				entity.attackEntityFrom(STALAGMITE_DAMAGE, damage);
			}
		}
	}

	@Override
	public void setBlockBoundsBasedOnState(IBlockAccess access, int x, int y, int z) {
		int meta = access.getBlockMetadata(x, y, z);
		boolean tip = getThickness(meta) == TIP;
		float offset = (1.0F - WIDTHS[getThickness(meta)]) / 2.0F;
		setBlockBounds(offset, tip && isHanging(meta) ? 0.3125F : 0.0F, offset, 1.0F - offset, tip && !isHanging(meta) ? 0.6875F : 1.0F, 1.0F - offset);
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
		return "pointed_dripstone";
	}

}
