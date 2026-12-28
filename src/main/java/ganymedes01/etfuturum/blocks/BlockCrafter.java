package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.advancement.OverworldAdvancementHandler;
import ganymedes01.etfuturum.client.model.quad.FurnitureModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.core.utils.HorizontalFacing;
import ganymedes01.etfuturum.lib.GUIIDs;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.tileentities.TileEntityCrafter;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.PositionImpl;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityHopper;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

/**
 * Crafts one item for each redstone signal. The metadata is the direction of the top for a front that points down, plus 4 for a front that points up.
 * With a horizontal front it is 8 plus the direction of the front.
 */
public class BlockCrafter extends BlockQuadModel {

	private static final int FRONT_DOWN = 0;
	private static final int FRONT_UP = 4;
	private static final int FRONT_HORIZONTAL = 8;
	private static final int ORIENTATIONS = 12;
	private static final int CRAFTING_DELAY = 4;
	private static final int DISPENSE_SPEED = 6;
	private static final double DISPENSE_DISTANCE = 0.7D;
	private static final double VERTICAL_LOOK = Math.sqrt(0.5D);
	private static final int EVENT_DISPENSE_SMOKE = 2000;

	public BlockCrafter() {
		super(Material.rock, "crafter", "crafter_bottom", "crafter_top", "crafter_north", "crafter_south", "crafter_west", "crafter_east",
				"crafter_top_triggered", "crafter_south_triggered", "crafter_west_triggered", "crafter_east_triggered",
				"crafter_top_crafting", "crafter_north_crafting", "crafter_west_crafting", "crafter_east_crafting");
		setHardness(1.5F);
		setResistance(5.85F);
		setHarvestLevel("pickaxe", 0);
		setBlockSound(Block.soundTypePiston);
	}

	private static TileEntityCrafter getTile(IBlockAccess world, int x, int y, int z) {
		return world.getTileEntity(x, y, z) instanceof TileEntityCrafter crafter ? crafter : null;
	}

	private static ForgeDirection getFront(int meta) {
		if (meta < FRONT_UP) {
			return ForgeDirection.DOWN;
		}
		return meta < FRONT_HORIZONTAL ? ForgeDirection.UP : HorizontalFacing.getDirection(meta);
	}

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		int facing = HorizontalFacing.getFacingTowards(placer);
		Vec3 look = placer.getLookVec();
		int meta;
		if (look.yCoord > VERTICAL_LOOK) {
			meta = FRONT_DOWN | facing;
		} else if (look.yCoord < -VERTICAL_LOOK) {
			meta = FRONT_UP | (facing + 2 & 3);
		} else {
			meta = FRONT_HORIZONTAL | facing;
		}
		world.setBlockMetadataWithNotify(x, y, z, meta, 3);
		updatePower(world, x, y, z);
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		updatePower(world, x, y, z);
	}

	private void updatePower(World world, int x, int y, int z) {
		TileEntityCrafter crafter = getTile(world, x, y, z);
		if (world.isRemote || crafter == null) {
			return;
		}
		boolean powered = world.isBlockIndirectlyGettingPowered(x, y, z);
		if (powered != crafter.isTriggered()) {
			crafter.setTriggered(powered);
			if (powered) {
				world.scheduleBlockUpdate(x, y, z, this, CRAFTING_DELAY);
			}
		}
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		TileEntityCrafter crafter = getTile(world, x, y, z);
		if (world.isRemote || crafter == null) {
			return;
		}
		ItemStack result = crafter.getResult();
		if (result == null || result.stackSize <= 0) {
			playSound(world, x, y, z, "fail");
			return;
		}
		InventoryCrafting grid = crafter.getGrid();
		crafter.consumeIngredients();
		OverworldAdvancementHandler.onCrafterUsed(world, x, y, z, result);
		crafter.startCrafting();
		ForgeDirection front = getFront(world.getBlockMetadata(x, y, z));
		dispense(world, x, y, z, front, result);
		for (int slot = 0; slot < grid.getSizeInventory(); slot++) {
			ItemStack ingredient = grid.getStackInSlot(slot);
			if (ingredient != null && ingredient.getItem().hasContainerItem(ingredient)) {
				ItemStack container = ingredient.getItem().getContainerItem(ingredient);
				if (container != null && !(container.isItemStackDamageable() && container.getItemDamage() > container.getMaxDamage())) {
					dispense(world, x, y, z, front, container.copy());
				}
			}
		}
	}

	private static void dispense(World world, int x, int y, int z, ForgeDirection front, ItemStack stack) {
		IInventory target = TileEntityHopper.func_145893_b/*getInventoryAtPosition*/(world, x + front.offsetX, y + front.offsetY, z + front.offsetZ);
		if (target != null) {
			int side = front.getOpposite().ordinal();
			if (target instanceof TileEntityCrafter) {
				while (stack.stackSize > 0) { //One at a time, so that the slots are filled evenly
					ItemStack single = stack.copy();
					single.stackSize = 1;
					if (TileEntityHopper.func_145889_a/*insertStack*/(target, single, side) != null) {
						break;
					}
					stack.stackSize--;
				}
			} else {
				stack = TileEntityHopper.func_145889_a/*insertStack*/(target, stack, side);
			}
			target.markDirty();
		}
		if (stack != null && stack.stackSize > 0) {
			double centerX = x + 0.5D + front.offsetX * DISPENSE_DISTANCE;
			double centerY = y + 0.5D + front.offsetY * DISPENSE_DISTANCE;
			double centerZ = z + 0.5D + front.offsetZ * DISPENSE_DISTANCE;
			BehaviorDefaultDispenseItem.doDispense(world, stack, DISPENSE_SPEED, EnumFacing.getFront(front.ordinal()), new PositionImpl(centerX, centerY, centerZ));
			playSound(world, x, y, z, "craft");
			world.playAuxSFX(EVENT_DISPENSE_SMOKE, x, y, z, front.offsetX + 1 + (front.offsetZ + 1) * 3);
		}
	}

	private static void playSound(World world, int x, int y, int z, String name) {
		world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":block.crafter." + name, 1, 1);
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		if (!world.isRemote) {
			player.openGui(EtFuturum.instance, GUIIDs.CRAFTER, world, x, y, z);
		}
		return true;
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
		if (world.getBlock(x, y, z) != this) {
			TileEntityCrafter crafter = getTile(world, x, y, z);
			if (crafter != null) {
				crafter.dropItems();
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
		TileEntityCrafter crafter = getTile(world, x, y, z);
		return crafter == null ? 0 : crafter.getRedstoneSignal();
	}

	@Override
	public int damageDropped(int meta) {
		return 0;
	}

	@Override
	public boolean hasTileEntity(int meta) {
		return true;
	}

	@Override
	public TileEntity createTileEntity(World world, int meta) {
		return new TileEntityCrafter();
	}

	@Override
	public boolean isOpaqueCube() {
		return true;
	}

	@Override
	public boolean renderAsNormalBlock() {
		return true;
	}

	@Override
	protected float[][] getBoxes(IBlockAccess world, int x, int y, int z) {
		return FULL_CUBE;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		TileEntityCrafter crafter = getTile(world, x, y, z);
		return FurnitureModels.CRAFTER[crafter == null ? 0 : crafter.getState()][world.getBlockMetadata(x, y, z) % ORIENTATIONS];
	}

	@Override
	public QuadModel getItemModel() {
		return FurnitureModels.CRAFTER[0][FRONT_HORIZONTAL];
	}
}
