package ganymedes01.etfuturum.items;

import ganymedes01.etfuturum.advancement.OverworldAdvancement;
import ganymedes01.etfuturum.blocks.BlockSuspicious;
import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.dispenser.DispenserBehaviourBrush;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.tileentities.TileEntitySuspicious;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.BlockGravel;
import net.minecraft.block.BlockSand;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Gets the item out of a {@link BlockSuspicious} while it is used.
 */
public class ItemBrush extends BaseItem {

	private static final int DURABILITY = 64;
	private static final int USE_DURATION = 200;
	public static final int STROKE_TIME = 10;
	private static final int STROKE_MIDDLE = 5;
	private static final int MIN_PARTICLES = 7;
	private static final int RANDOM_PARTICLES = 5;
	private static final double PARTICLE_SPEED = 3;

	public ItemBrush() {
		super("brush");
		setMaxStackSize(1);
		setMaxDamage(DURABILITY);
		if (ConfigBlocksItems.enableSuspiciousBlocks && ConfigEntities.enableArmadillos) {
			BlockDispenser.dispenseBehaviorRegistry.putObject(this, new DispenserBehaviourBrush());
		}
	}

	private MovingObjectPosition getTarget(World world, EntityPlayer player) {
		MovingObjectPosition target = getMovingObjectPositionFromPlayer(world, player, false);
		return target != null && target.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK ? target : null;
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		if (getTarget(world, player) != null) {
			player.setItemInUse(stack, getMaxItemUseDuration(stack));
		}
		return stack;
	}

	@Override
	public int getMaxItemUseDuration(ItemStack stack) {
		return USE_DURATION;
	}

	@Override
	public void onUsingTick(ItemStack stack, EntityPlayer player, int remaining) {
		World world = player.worldObj;
		MovingObjectPosition target = getTarget(world, player);
		if (target == null) {
			player.stopUsingItem();
			return;
		}
		if ((USE_DURATION - remaining + 1) % STROKE_TIME != STROKE_MIDDLE) {
			return;
		}
		int x = target.blockX;
		int y = target.blockY;
		int z = target.blockZ;
		Block block = world.getBlock(x, y, z);
		if (world.isRemote) {
			spawnParticles(world, target, block);
			return;
		}
		world.playSoundEffect(target.hitVec.xCoord, target.hitVec.yCoord, target.hitVec.zCoord, Reference.MCAssetVer + ":" + getSound(block), 1, 1);
		if (block instanceof BlockSuspicious suspicious && player.canPlayerEdit(x, y, z, target.sideHit, stack) && world.canMineBlock(player, x, y, z)) {
			VibrationManager.emit(world, VibrationEvent.BLOCK_CHANGE, x + 0.5D, y + 0.5D, z + 0.5D, player, block);
			boolean hasSherd = world.getTileEntity(x, y, z) instanceof TileEntitySuspicious tile && tile.hasSherd();
			if (suspicious.brush(world, x, y, z, target.sideHit)) {
				if (hasSherd) {
					OverworldAdvancement.SALVAGE_SHERD.award(player);
				}
				stack.damageItem(1, player);
				if (stack.stackSize <= 0) {
					player.destroyCurrentEquippedItem();
				}
			}
		}
	}

	private static String getSound(Block block) {
		if (block instanceof BlockSuspicious suspicious) {
			return suspicious.getBrushSound();
		}
		if (block instanceof BlockSand) {
			return "item.brush.brushing.sand";
		}
		return block instanceof BlockGravel ? "item.brush.brushing.gravel" : "item.brush.brushing.generic";
	}

	private static void spawnParticles(World world, MovingObjectPosition target, Block block) {
		if (block.getRenderType() < 0) {
			return;
		}
		ForgeDirection side = ForgeDirection.getOrientation(target.sideHit);
		String particle = "blockcrack_" + Block.getIdFromBlock(block) + "_" + world.getBlockMetadata(target.blockX, target.blockY, target.blockZ);
		for (int i = MIN_PARTICLES + world.rand.nextInt(RANDOM_PARTICLES); i > 0; i--) {
			world.spawnParticle(particle, target.hitVec.xCoord + side.offsetX * 0.05D, target.hitVec.yCoord + side.offsetY * 0.05D, target.hitVec.zCoord + side.offsetZ * 0.05D,
					getSpeed(world, side.offsetX), getSpeed(world, side.offsetY), getSpeed(world, side.offsetZ));
		}
	}

	private static double getSpeed(World world, int offset) {
		return offset == 0 ? (world.rand.nextDouble() - 0.5D) * PARTICLE_SPEED : offset * world.rand.nextDouble();
	}
}
