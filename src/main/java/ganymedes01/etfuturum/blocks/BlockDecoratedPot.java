package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.core.utils.HorizontalFacing;
import ganymedes01.etfuturum.entities.ProjectileHits;
import ganymedes01.etfuturum.items.ItemPotterySherd;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.tileentities.TileEntityDecoratedPot;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * Holds one stack of items and shows the patterns of the sherds it was made of. The metadata is the direction of the back. It is drawn by the
 * renderer of the tile entity because it can wobble.
 */
public class BlockDecoratedPot extends BlockQuadModel implements IProjectileTarget {

	private static final int INVISIBLE_RENDER_TYPE = -1;
	private static final float[][] BOXES = {{1, 0, 1, 15, 16, 15}};
	private static final QuadModel NO_MODEL = new QuadModel();

	@SideOnly(Side.CLIENT)
	private Map<String, IIcon> patternIcons;

	public BlockDecoratedPot() {
		super(Material.glass, "decorated_pot", "decorated_pot_side", "decorated_pot_base");
		setHardness(0);
		setBlockSound(ModSounds.soundDecoratedPot);
	}

	private static TileEntityDecoratedPot getTile(IBlockAccess world, int x, int y, int z) {
		return world.getTileEntity(x, y, z) instanceof TileEntityDecoratedPot pot ? pot : null;
	}

	private static boolean breaksPot(EntityPlayer player) {
		ItemStack tool = player.getHeldItem();
		return tool != null && (tool.getItem() instanceof ItemTool || tool.getItem() instanceof ItemSword || tool.getItem() instanceof ItemHoe || !tool.getItem().getToolClasses(tool).isEmpty())
				&& !EnchantmentHelper.getSilkTouchModifier(player);
	}

	private static void crack(World world, int x, int y, int z) {
		TileEntityDecoratedPot pot = getTile(world, x, y, z);
		if (pot != null) {
			pot.crack();
			playSound(world, x, y, z, "shatter", 1);
		}
	}

	private static void playSound(World world, int x, int y, int z, String name, float pitch) {
		world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":block.decorated_pot." + name, 1, pitch);
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		world.setBlockMetadataWithNotify(x, y, z, HorizontalFacing.getFacingTowards(placer) + 2 & 3, 3);
		TileEntityDecoratedPot pot = getTile(world, x, y, z);
		if (pot != null) {
			pot.setSherds(TileEntityDecoratedPot.readSherds(stack.getTagCompound()));
			if (!world.isRemote) {
				pot.markForSync();
			}
		}
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		TileEntityDecoratedPot pot = getTile(world, x, y, z);
		if (pot == null) {
			return false;
		}
		if (world.isRemote) {
			return true;
		}
		ItemStack held = player.getHeldItem();
		ItemStack content = pot.getStackInSlot(0);
		boolean fits = held != null && (content == null || content.isItemEqual(held) && ItemStack.areItemStackTagsEqual(content, held) && content.stackSize < content.getMaxStackSize());
		if (fits) {
			ItemStack inserted = held.copy();
			inserted.stackSize = content == null ? 1 : content.stackSize + 1;
			if (!player.capabilities.isCreativeMode && --held.stackSize <= 0) {
				player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
			}
			player.inventoryContainer.detectAndSendChanges();
			pot.setInventorySlotContents(0, inserted);
			playSound(world, x, y, z, "insert", 0.7F + 0.5F * inserted.stackSize / inserted.getMaxStackSize());
			world.func_147453_f/*updateNeighborsAboutBlockChange*/(x, y, z, this);
		} else {
			playSound(world, x, y, z, "insert_fail", 1);
		}
		world.addBlockEvent(x, y, z, this, TileEntityDecoratedPot.EVENT_WOBBLE, fits ? 1 : 0);
		VibrationManager.emit(world, VibrationEvent.BLOCK_CHANGE, x + 0.5D, y + 0.5D, z + 0.5D, player, this);
		return true;
	}

	@Override
	public boolean onBlockEventReceived(World world, int x, int y, int z, int id, int value) {
		TileEntity tile = world.getTileEntity(x, y, z);
		return tile != null && tile.receiveClientEvent(id, value);
	}

	@Override
	public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
		if (!world.isRemote && ProjectileHits.isUnhandledProjectile(entity) && getTile(world, x, y, z) != null) {
			shatter(world, x, y, z);
		}
	}

	@Override
	public void onProjectileHit(World world, int x, int y, int z, Entity projectile, MovingObjectPosition hit) {
		if (ProjectileHits.canBreakBlocks(projectile)) {
			shatter(world, x, y, z);
		}
	}

	private static void shatter(World world, int x, int y, int z) {
		crack(world, x, y, z);
		world.func_147480_a/*destroyBlock*/(x, y, z, true);
	}

	@Override
	public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest) {
		if (willHarvest) { //It is removed in harvestBlock, the drops need the tile entity
			if (!world.isRemote && breaksPot(player)) {
				crack(world, x, y, z);
			}
			return true;
		}
		return super.removedByPlayer(world, player, x, y, z, false);
	}

	@Override
	public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int meta) {
		super.harvestBlock(world, player, x, y, z, meta);
		world.setBlockToAir(x, y, z);
	}

	@Override
	protected boolean canSilkHarvest() {
		return false; //The normal drop is already the whole pot
	}

	@Override
	public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
		ArrayList<ItemStack> drops = new ArrayList<>();
		TileEntityDecoratedPot pot = getTile(world, x, y, z);
		if (pot != null && pot.isCracked()) {
			for (String sherd : pot.getSherds()) {
				drops.add(ItemPotterySherd.getItem(sherd));
			}
		} else {
			drops.add(getItem(pot));
		}
		return drops;
	}

	private ItemStack getItem(TileEntityDecoratedPot pot) {
		ItemStack stack = new ItemStack(this);
		return pot == null ? stack : TileEntityDecoratedPot.withSherds(stack, pot.getSherds());
	}

	@Override
	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
		return getItem(getTile(world, x, y, z));
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
		if (world.getBlock(x, y, z) != this) {
			TileEntityDecoratedPot pot = getTile(world, x, y, z);
			if (pot != null) {
				pot.dropItems();
			}
			world.func_147453_f/*updateNeighborsAboutBlockChange*/(x, y, z, block);
			super.breakBlock(world, x, y, z, block, meta);
		}
	}

	@Override
	public boolean hasComparatorInputOverride() {
		return true;
	}

	@Override
	public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
		return Container.calcRedstoneFromInventory(getTile(world, x, y, z));
	}

	@Override
	public int getMobilityFlag() {
		return 1; //Pistons break it
	}

	@Override
	public boolean hasTileEntity(int meta) {
		return true;
	}

	@Override
	public TileEntity createTileEntity(World world, int meta) {
		return new TileEntityDecoratedPot();
	}

	@Override
	protected float[][] getBoxes(IBlockAccess world, int x, int y, int z) {
		return BOXES;
	}

	@Override
	public int getRenderType() {
		return INVISIBLE_RENDER_TYPE;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		return NO_MODEL;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public String getItemIconName() {
		return null;
	}

	/**
	 * @return The texture of a side, the plain one if the pattern is unknown
	 */
	@SideOnly(Side.CLIENT)
	public IIcon getPatternIcon(String pattern) {
		return patternIcons.getOrDefault(pattern, blockIcon);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister reg) {
		super.registerBlockIcons(reg);
		patternIcons = new HashMap<>();
		for (String pattern : ItemPotterySherd.PATTERNS) {
			patternIcons.put(pattern, reg.registerIcon(pattern + "_pottery_pattern"));
		}
	}
}
