package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.model.quad.FurnitureModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.particle.CustomParticles;
import ganymedes01.etfuturum.compat.CompatWater;
import ganymedes01.etfuturum.core.utils.HorizontalFacing;
import ganymedes01.etfuturum.core.utils.Lighters;
import ganymedes01.etfuturum.entities.ProjectileHits;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.tileentities.TileEntityCampfire;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The metadata is the direction of the front, plus 4 if it burns.
 */
public class BlockCampfire extends BlockQuadModel implements IProjectileTarget {

	private static final int LIT = 4;
	private static final int SMOKE_DISTANCE = 5;
	private static final float[][] BOXES = {{0, 0, 0, 16, 7, 16}};

	private final boolean soul;

	public BlockCampfire(boolean soul) {
		super(Material.wood, soul ? "soul_campfire" : "campfire", "campfire_log", (soul ? "soul_campfire" : "campfire") + "_log_lit", (soul ? "soul_campfire" : "campfire") + "_fire");
		this.soul = soul;
		setHardness(2.0F);
		setHarvestLevel("axe", 0);
		setBlockSound(Block.soundTypeWood);
		setBlockTextureName(soul ? "soul_campfire" : "campfire");
	}

	public static boolean isLit(int meta) {
		return (meta & LIT) != 0;
	}

	private static boolean isInWater(World world, int x, int y, int z) {
		return CompatWater.isWaterlogged(world, x, y, z);
	}

	/**
	 * @return If the smoke rises higher because of the block below
	 */
	public static boolean isSignalFire(World world, int x, int y, int z) {
		return world.getBlock(x, y - 1, z) == Blocks.hay_block;
	}

	private static boolean isLitCampfire(World world, int x, int y, int z) {
		return world.getBlock(x, y, z) instanceof BlockCampfire && isLit(world.getBlockMetadata(x, y, z));
	}

	/**
	 * @return If the smoke of a campfire below reaches this block
	 */
	public static boolean isSmokeyPos(World world, int x, int y, int z) {
		for (int i = 1; i <= SMOKE_DISTANCE; i++) {
			if (isLitCampfire(world, x, y - i, z)) {
				return true;
			}
			List<AxisAlignedBB> boxes = new ArrayList<>();
			world.getBlock(x, y - i, z).addCollisionBoxesToList(world, x, y - i, z, AxisAlignedBB.getBoundingBox(x + 0.375D, y - i, z + 0.375D, x + 0.625D, y - i + 1, z + 0.625D), boxes, null);
			if (!boxes.isEmpty()) {
				return isLitCampfire(world, x, y - i - 1, z);
			}
		}
		return false;
	}

	@SideOnly(Side.CLIENT)
	public static void spawnSmoke(World world, int x, int y, int z, boolean signal) {
		Random random = world.rand;
		CustomParticles.spawnCampfireSmoke(world, x + 0.5D + random.nextDouble() / 3 * (random.nextBoolean() ? 1 : -1), y + random.nextDouble() + random.nextDouble(),
				z + 0.5D + random.nextDouble() / 3 * (random.nextBoolean() ? 1 : -1), signal);
	}

	/**
	 * Water puts it out. Only for the server.
	 */
	public void douse(World world, int x, int y, int z, Entity source) {
		if (!isLitCampfire(world, x, y, z)) {
			return;
		}
		if (world instanceof WorldServer server) {
			server.func_147487_a("smoke", x + 0.5D, y + 0.4D, z + 0.5D, 20, 0.25D, 0, 0.25D, 0.005D);
		}
		extinguish(world, x, y, z, source);
	}

	private void extinguish(World world, int x, int y, int z, Entity source) {
		if (world.isRemote) {
			boolean signal = isSignalFire(world, x, y, z);
			for (int i = 0; i < 20; i++) {
				spawnSmoke(world, x, y, z, signal);
				world.spawnParticle("smoke", x + 0.5D + world.rand.nextDouble() / 4 * (world.rand.nextBoolean() ? 1 : -1), y + 0.4D, z + 0.5D + world.rand.nextDouble() / 4 * (world.rand.nextBoolean() ? 1 : -1), 0, 0.005D, 0);
			}
			return;
		}
		setMetadataAndLight(world, x, y, z, world.getBlockMetadata(x, y, z) & 3);
		world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "random.fizz", 0.5F, 2.6F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.8F);
		VibrationManager.emit(world, VibrationEvent.BLOCK_CHANGE, x + 0.5D, y + 0.5D, z + 0.5D, source, this);
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		setMetadataAndLight(world, x, y, z, HorizontalFacing.getFacingTowards(placer) | (isInWater(world, x, y, z) ? 0 : LIT));
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		if (!world.isRemote && isLit(world.getBlockMetadata(x, y, z)) && isInWater(world, x, y, z)) {
			extinguish(world, x, y, z, null);
		}
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		ItemStack stack = player.getHeldItem();
		if (stack == null || !(world.getTileEntity(x, y, z) instanceof TileEntityCampfire campfire)) {
			return false;
		}
		if (TileEntityCampfire.getResult(stack) != null) {
			if (!world.isRemote && campfire.addFood(stack)) {
				if (!player.capabilities.isCreativeMode) {
					stack.stackSize--;
				}
				VibrationManager.emit(world, VibrationEvent.BLOCK_CHANGE, x + 0.5D, y + 0.5D, z + 0.5D, player, this);
			}
			return true;
		}
		int meta = world.getBlockMetadata(x, y, z);
		if (isLit(meta)) {
			if (!(stack.getItem() instanceof ItemSpade)) {
				return false;
			}
			extinguish(world, x, y, z, player);
			stack.damageItem(1, player);
			return true;
		}
		if (isInWater(world, x, y, z) || !Lighters.use(world, x, y, z, player)) {
			return false;
		}
		if (!world.isRemote) {
			setMetadataAndLight(world, x, y, z, meta | LIT);
			VibrationManager.emit(world, VibrationEvent.BLOCK_CHANGE, x + 0.5D, y + 0.5D, z + 0.5D, player, this);
		}
		return true;
	}

	/**
	 * @return If it was out and burns now
	 */
	public boolean light(World world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		if (isLit(meta) || isInWater(world, x, y, z)) {
			return false;
		}
		setMetadataAndLight(world, x, y, z, meta | LIT);
		VibrationManager.emit(world, VibrationEvent.BLOCK_CHANGE, x + 0.5D, y + 0.5D, z + 0.5D, null, this);
		return true;
	}

	@Override
	public void onProjectileHit(World world, int x, int y, int z, Entity projectile, MovingObjectPosition hit) {
		int meta = world.getBlockMetadata(x, y, z);
		if (!isLit(meta) && ProjectileHits.isBurning(projectile) && ProjectileHits.canChangeBlocks(projectile) && !isInWater(world, x, y, z)) {
			setMetadataAndLight(world, x, y, z, meta | LIT);
		}
	}

	@Override
	public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
		if (world.isRemote) {
			return;
		}
		int meta = world.getBlockMetadata(x, y, z);
		if (!isLit(meta)) {
			if (!ProjectileHits.isHandled(entity) && Lighters.isBurningProjectile(entity) && !isInWater(world, x, y, z)) {
				setMetadataAndLight(world, x, y, z, meta | LIT);
			}
		} else if (entity instanceof EntityLivingBase && !entity.isImmuneToFire()) {
			entity.attackEntityFrom(DamageSource.inFire, soul ? 2 : 1);
		}
	}

	@Override
	public void fillWithRain(World world, int x, int y, int z) {
		//Rain doesn't extinguish it
	}

	@Override
	public int getLightValue(IBlockAccess world, int x, int y, int z) {
		if (world.getBlock(x, y, z) != this) {
			return getLightValue();
		}
		return isLit(world.getBlockMetadata(x, y, z)) ? soul ? 10 : 15 : 0;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void randomDisplayTick(World world, int x, int y, int z, Random random) {
		if (!isLit(world.getBlockMetadata(x, y, z))) {
			return;
		}
		if (random.nextInt(10) == 0) {
			world.playSound(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":block.campfire.crackle", 0.5F + random.nextFloat(), random.nextFloat() * 0.7F + 0.6F, false);
		}
		if (!soul && random.nextInt(5) == 0) {
			world.spawnParticle("lava", x + 0.5D, y + 0.5D, z + 0.5D, random.nextFloat() / 2, 5.0E-5D, random.nextFloat() / 2);
		}
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
		if (world.getBlock(x, y, z) != this) {
			if (world.getTileEntity(x, y, z) instanceof TileEntityCampfire campfire) {
				campfire.dropItems();
			}
			super.breakBlock(world, x, y, z, block, meta);
		}
	}

	@Override
	public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
		ArrayList<ItemStack> drops = new ArrayList<>();
		if (soul) {
			drops.add(ModBlocks.SOUL_SOIL.isEnabled() ? ModBlocks.SOUL_SOIL.newItemStack() : new ItemStack(Blocks.soul_sand));
		} else {
			drops.add(new ItemStack(Items.coal, 2, 1));
		}
		return drops;
	}

	@Override
	protected boolean canSilkHarvest() {
		return true;
	}

	@Override
	protected ItemStack createStackedBlock(int meta) {
		return new ItemStack(Item.getItemFromBlock(this));
	}

	@Override
	public int getDamageValue(World world, int x, int y, int z) {
		return 0;
	}

	@Override
	public boolean hasTileEntity(int meta) {
		return true;
	}

	@Override
	public TileEntity createTileEntity(World world, int meta) {
		return new TileEntityCampfire();
	}

	@Override
	public boolean getBlocksMovement(IBlockAccess world, int x, int y, int z) {
		return false;
	}

	@Override
	protected float[][] getBoxes(IBlockAccess world, int x, int y, int z) {
		return BOXES;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		int meta = world.getBlockMetadata(x, y, z);
		return FurnitureModels.CAMPFIRE[isLit(meta) ? 1 : 0][meta & 3];
	}
}
