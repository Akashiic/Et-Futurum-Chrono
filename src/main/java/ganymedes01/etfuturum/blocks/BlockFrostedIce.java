package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.compat.CompatBelowCore;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.block.BlockIce;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

public class BlockFrostedIce extends BlockIce {

	private static final int MAX_AGE = 3;

	private IIcon[] icons;

	public BlockFrostedIce() {
		setHardness(0.5F);
		setLightOpacity(3);
		setTickRandomly(false);
		setCreativeTab(null);
		Utils.setBlockSound(this, ModSounds.soundFrostedIce);
		setBlockTextureName("frosted_ice");
		setBlockName(Utils.getUnlocalisedName("frosted_ice"));
	}

	/**
	 * Freezes the still water below the feet of an entity, in a disk around it.
	 */
	public static void freezeWater(Entity entity, int radius) {
		World world = entity.worldObj;
		int centerX = MathHelper.floor_double(entity.posX);
		int y = MathHelper.floor_double(entity.boundingBox.minY) - 1;
		int centerZ = MathHelper.floor_double(entity.posZ);
		if (y < CompatBelowCore.getMinY(world)) {
			return;
		}
		for (int x = centerX - radius; x <= centerX + radius; x++) {
			for (int z = centerZ - radius; z <= centerZ + radius; z++) {
				double distX = x + 0.5D - entity.posX;
				double distZ = z + 0.5D - entity.posZ;
				if (distX * distX + distZ * distZ < radius * radius && canFreeze(world, x, y, z) && world.setBlock(x, y, z, ModBlocks.FROSTED_ICE.get())) {
					VibrationManager.emit(world, VibrationEvent.BLOCK_PLACE, x, y, z, entity, ModBlocks.FROSTED_ICE.get());
				}
			}
		}
	}

	private static boolean canFreeze(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		return (block == Blocks.water || block == Blocks.flowing_water) && world.getBlockMetadata(x, y, z) == 0 && world.isAirBlock(x, y + 1, z)
				&& world.checkNoEntityCollision(AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1));
	}

	@Override
	public void onBlockAdded(World world, int x, int y, int z) {
		if (!world.isRemote) {
			world.scheduleBlockUpdate(x, y, z, this, MathHelper.getRandomIntegerInRange(world.rand, 60, 120));
		}
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random rand) {
		if (world.isRemote) {
			return;
		}
		if ((rand.nextInt(3) == 0 || hasFewerNeighborsThan(world, x, y, z, 4)) && isBrightEnough(world, x, y, z) && slightlyMelt(world, x, y, z)) {
			for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
				int neighborX = x + dir.offsetX;
				int neighborY = y + dir.offsetY;
				int neighborZ = z + dir.offsetZ;
				if (world.getBlock(neighborX, neighborY, neighborZ) == this && !slightlyMelt(world, neighborX, neighborY, neighborZ)) {
					scheduleMelting(world, neighborX, neighborY, neighborZ, rand);
				}
			}
		} else {
			scheduleMelting(world, x, y, z, rand);
		}
	}

	private void scheduleMelting(World world, int x, int y, int z, Random rand) {
		world.scheduleBlockUpdate(x, y, z, this, MathHelper.getRandomIntegerInRange(rand, 20, 40));
	}

	/** The sky doesn't melt it in the End. */
	private boolean isBrightEnough(World world, int x, int y, int z) {
		int light = world.provider.dimensionId == 1 ? world.getSavedLightValue(EnumSkyBlock.Block, x, y, z) : world.getBlockLightValue(x, y, z);
		return light > 11 - world.getBlockMetadata(x, y, z) - getLightOpacity();
	}

	private boolean hasFewerNeighborsThan(World world, int x, int y, int z, int amount) {
		int neighbors = 0;
		for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
			if (world.getBlock(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ) == this && ++neighbors >= amount) {
				return false;
			}
		}
		return true;
	}

	/**
	 * @return true if it is water now
	 */
	private boolean slightlyMelt(World world, int x, int y, int z) {
		int age = world.getBlockMetadata(x, y, z);
		if (age < MAX_AGE) {
			world.setBlockMetadataWithNotify(x, y, z, age + 1, 2);
			VibrationManager.emit(world, VibrationEvent.BLOCK_CHANGE, x, y, z, null, this);
			return false;
		}
		melt(world, x, y, z);
		return true;
	}

	private static void melt(World world, int x, int y, int z) {
		if (world.provider.isHellWorld) {
			world.setBlockToAir(x, y, z);
		} else {
			world.setBlock(x, y, z, Blocks.flowing_water, 0, 3);
		}
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		if (!world.isRemote && neighbor == this && hasFewerNeighborsThan(world, x, y, z, 2)) {
			melt(world, x, y, z);
		}
	}

	@Override
	protected boolean canSilkHarvest() {
		return false;
	}

	@Override
	public IIcon getIcon(int side, int meta) {
		if (meta < 0 || meta >= icons.length)
			meta = 0;
		return icons[meta];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		icons = new IIcon[4];
		for (int i = 0; i < icons.length; i++)
			icons[i] = reg.registerIcon(getTextureName() + "_" + i);
	}

	@Override
	protected ItemStack createStackedBlock(int meta) {
		return new ItemStack(Blocks.ice);
	}

	@Override
	public Item getItem(World worldIn, int x, int y, int z) {
		return null;
	}
}