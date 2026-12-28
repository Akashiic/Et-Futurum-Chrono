package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.combat.BadRespawnPoint;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.advancement.NetherAdvancement;
import ganymedes01.etfuturum.client.particle.CustomParticles;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.compat.CompatWater;
import ganymedes01.etfuturum.core.handlers.RespawnEventHandler;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFire;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

/**
 * Lets players respawn in the Nether. The metadata is the number of charges.
 */
public class BlockRespawnAnchor extends BaseBlock {

	private static final int MAX_CHARGES = 4;
	private static final int[] LIGHT = {0, 3, 7, 11, 15};
	private static final int[][] SPAWN_OFFSETS = {{0, -1}, {-1, 0}, {0, 1}, {1, 0}, {-1, -1}, {1, -1}, {-1, 1}, {1, 1}};
	private static final int[] SPAWN_HEIGHTS = {0, -1, 1};

	@SideOnly(Side.CLIENT)
	private IIcon bottomIcon;
	@SideOnly(Side.CLIENT)
	private IIcon topOffIcon;
	@SideOnly(Side.CLIENT)
	private IIcon[] sideIcons;

	public BlockRespawnAnchor() {
		super(Material.rock);
		setNames("respawn_anchor");
		setHardness(50.0F);
		setResistance(2000.0F);
		setHarvestLevel("pickaxe", 3);
		setBlockSound(soundTypePiston);
	}

	public static int getCharges(int meta) {
		return Math.min(meta, MAX_CHARGES);
	}

	private static boolean canUseIn(World world) {
		return world.provider.isHellWorld;
	}

	private static void setCharges(World world, int x, int y, int z, int charges) {
		world.setBlockMetadataWithNotify(x, y, z, charges, 3);
		world.func_147451_t/*updateAllLightTypes*/(x, y, z);
	}

	/**
	 * Takes one charge after a player has respawned here.
	 */
	public static void consumeCharge(World world, int x, int y, int z) {
		setCharges(world, x, y, z, Math.max(getCharges(world.getBlockMetadata(x, y, z)) - 1, 0));
		world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":block.respawn_anchor.deplete", 1, 1);
	}

	/**
	 * @return A safe position next to the anchor, or null if there is none
	 */
	public static ChunkCoordinates findSpawnPosition(World world, int x, int y, int z) {
		ChunkCoordinates position = findSpawnPosition(world, x, y, z, true);
		return position != null ? position : findSpawnPosition(world, x, y, z, false);
	}

	private static ChunkCoordinates findSpawnPosition(World world, int x, int y, int z, boolean avoidDanger) {
		for (int height : SPAWN_HEIGHTS) {
			for (int[] offset : SPAWN_OFFSETS) {
				if (isSafe(world, x + offset[0], y + height, z + offset[1], avoidDanger)) {
					return new ChunkCoordinates(x + offset[0], y + height, z + offset[1]);
				}
			}
		}
		return isSafe(world, x, y + 1, z, avoidDanger) ? new ChunkCoordinates(x, y + 1, z) : null;
	}

	private static boolean isSafe(World world, int x, int y, int z, boolean avoidDanger) {
		AxisAlignedBB player = AxisAlignedBB.getBoundingBox(x + 0.2D, y, z + 0.2D, x + 0.8D, y + 1.8D, z + 0.8D);
		if (!world.isSideSolid(x, y - 1, z, ForgeDirection.UP) || !world.func_147461_a/*getCollidingBlockBounds*/(player).isEmpty()) {
			return false;
		}
		return !avoidDanger || !isDangerous(world, x, y - 1, z) && !isDangerous(world, x, y, z) && !isDangerous(world, x, y + 1, z);
	}

	private static boolean isDangerous(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		return block.getMaterial() == Material.lava || block instanceof BlockFire || block == Blocks.cactus || block == ModBlocks.MAGMA.get()
				|| block instanceof BlockCampfire || block == ModBlocks.SWEET_BERRY_BUSH.get() || block == ModBlocks.WITHER_ROSE.get();
	}

	/**
	 * Has to be called after the anchor is gone. Water that would flow into its place keeps the explosion from breaking blocks.
	 */
	private static boolean isInWater(World world, int x, int y, int z) {
		return CompatWater.isWater(world, x, y + 1, z) || wouldFlow(world, x + 1, y, z) || wouldFlow(world, x - 1, y, z)
				|| wouldFlow(world, x, y, z + 1) || wouldFlow(world, x, y, z - 1);
	}

	private static boolean wouldFlow(World world, int x, int y, int z) {
		if (CompatWater.isWaterlogged(world, x, y, z)) {
			return true;
		}
		if (world.getBlock(x, y, z).getMaterial() != Material.water) {
			return false;
		}
		int meta = world.getBlockMetadata(x, y, z);
		//A level of 7 is the shallowest water, falling water has 8 added to it
		return meta == 0 || meta != 7 && !CompatWater.isWater(world, x, y - 1, z);
	}

	/**
	 * @param player Who charges it, null for a dispenser
	 * @return False if it is full
	 */
	public boolean charge(World world, int x, int y, int z, EntityPlayer player) {
		int charges = getCharges(world.getBlockMetadata(x, y, z));
		if (charges >= MAX_CHARGES) {
			return false;
		}
		setCharges(world, x, y, z, charges + 1);
		world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":block.respawn_anchor.charge", 1, 1);
		if (charges + 1 == MAX_CHARGES && player != null) {
			NetherAdvancement.CHARGE_RESPAWN_ANCHOR.award(player);
		}
		VibrationManager.emit(world, VibrationEvent.BLOCK_CHANGE, x + 0.5D, y + 0.5D, z + 0.5D, player, this);
		return true;
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		int charges = getCharges(world.getBlockMetadata(x, y, z));
		ItemStack stack = player.getHeldItem();
		if (charges < MAX_CHARGES && stack != null && stack.getItem() == Item.getItemFromBlock(Blocks.glowstone)) {
			if (!world.isRemote && charge(world, x, y, z, player) && !player.capabilities.isCreativeMode) {
				stack.stackSize--;
			}
			return true;
		}
		if (charges == 0) {
			return false;
		}
		if (world.isRemote) {
			return true;
		}
		if (!canUseIn(world)) {
			world.setBlockToAir(x, y, z);
			boolean inWater = isInWater(world, x, y, z);
			BadRespawnPoint.explode(() -> world.newExplosion(null, x + 0.5D, y + 0.5D, z + 0.5D, 5, !inWater, !inWater));
		} else if (player instanceof EntityPlayerMP && RespawnEventHandler.INSTANCE.setAnchor((EntityPlayerMP) player, x, y, z)) {
			world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":block.respawn_anchor.set_spawn", 1, 1);
			player.addChatComponentMessage(new ChatComponentTranslation("message.etfuturum.spawn_set"));
		}
		return true;
	}

	@Override
	public int getLightValue(IBlockAccess world, int x, int y, int z) {
		return world.getBlock(x, y, z) == this ? LIGHT[getCharges(world.getBlockMetadata(x, y, z))] : getLightValue();
	}

	@Override
	public boolean hasComparatorInputOverride() {
		return true;
	}

	@Override
	public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
		return LIGHT[getCharges(world.getBlockMetadata(x, y, z))];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void randomDisplayTick(World world, int x, int y, int z, Random random) {
		if (getCharges(world.getBlockMetadata(x, y, z)) == 0) {
			return;
		}
		if (random.nextInt(100) == 0) {
			world.playSound(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":block.respawn_anchor.ambient", 1, 1, false);
		}
		CustomParticles.spawnReversePortal(world, x + random.nextDouble(), y + 1, z + random.nextDouble(), 0, random.nextFloat() * 0.04D, 0);
	}

	@Override
	public MapColor getMapColor(int meta) {
		return MapColor.obsidianColor;
	}

	@Override
	public int getMobilityFlag() {
		return 2; //Pistons can't move it
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int meta) {
		return switch (side) {
			case 0 -> bottomIcon;
			case 1 -> getCharges(meta) == 0 ? topOffIcon : blockIcon;
			default -> sideIcons[getCharges(meta)];
		};
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		blockIcon = reg.registerIcon("respawn_anchor_top");
		topOffIcon = reg.registerIcon("respawn_anchor_top_off");
		bottomIcon = reg.registerIcon("respawn_anchor_bottom");
		sideIcons = new IIcon[MAX_CHARGES + 1];
		for (int i = 0; i <= MAX_CHARGES; i++) {
			sideIcons[i] = reg.registerIcon("respawn_anchor_side" + i);
		}
	}
}
