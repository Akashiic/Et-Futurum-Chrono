package ganymedes01.etfuturum.dispenser;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.api.OffhandAPI;
import ganymedes01.etfuturum.blocks.BlockBeeHive;
import ganymedes01.etfuturum.compat.CompatWater;
import ganymedes01.etfuturum.blocks.BlockCampfire;
import ganymedes01.etfuturum.blocks.BlockCandleBase;
import ganymedes01.etfuturum.blocks.BlockRespawnAnchor;
import ganymedes01.etfuturum.blocks.BlockSeagrass;
import ganymedes01.etfuturum.blocks.IDegradable;
import ganymedes01.etfuturum.blocks.itemblocks.ItemBlockMobHead;
import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.core.utils.EquipmentSlots;
import ganymedes01.etfuturum.ducks.IModernSign;
import ganymedes01.etfuturum.entities.EntityArmourStand;
import ganymedes01.etfuturum.entities.EntityCrossbowFirework;
import ganymedes01.etfuturum.entities.EntityLlama;
import ganymedes01.etfuturum.entities.EntityStrider;
import ganymedes01.etfuturum.items.ItemArmorStand;
import ganymedes01.etfuturum.items.ItemShield;
import ganymedes01.etfuturum.items.equipment.ItemArmorElytra;
import ganymedes01.etfuturum.leash.LeashEventHandler;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.tileentities.TileEntityBeeHive;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.BlockTNT;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.IShearable;

import java.util.ArrayList;
import java.util.List;

/**
 * What dispensers can do since the versions after 1.7.10.
 */
public class ModernDispenserUses {

	private static final int FULL_HONEY_LEVEL = 5;
	private static final int SADDLE_SLOT = 0;
	private static final int ARMOR_SLOT = 1;

	private ModernDispenserUses() {
	}

	public static void registerAll() {
		List<Item> waxes = new ArrayList<>();
		List<Item> worn = new ArrayList<>();
		for (Object object : Item.itemRegistry) {
			Item item = (Item) object;
			if (item instanceof ItemShears) {
				new Shears().register(item);
			} else if (EntityHorse.func_146085_a/*isHorseArmor*/(item)) {
				new HorseArmor().register(item);
			} else if (item == ModItems.HONEYCOMB.get()) {
				waxes.add(item);
			} else if (item instanceof ItemArmor || item instanceof ItemArmorElytra || item instanceof ItemBlockMobHead || item instanceof ItemShield) {
				worn.add(item);
			}
		}
		for (Item item : worn) {
			new Equipment().register(item);
		}
		for (Item wax : waxes) {
			new Wax().register(wax);
		}
		new Saddle().register(Items.saddle);
		new LlamaCarpet().register(Item.getItemFromBlock(Blocks.carpet));
		new HorseChest().register(Item.getItemFromBlock(Blocks.chest));
		new Bottle().register(Items.glass_bottle);
		new WaterBottle().register(Items.potionitem);
		new GolemHead().register(Item.getItemFromBlock(Blocks.pumpkin));
		new Skull().register(Items.skull);
		new Lighter().register(Items.flint_and_steel);
		if (ModBlocks.SEAGRASS.isEnabled()) {
			new WaterBoneMeal().register(Items.dye);
		}
		if (ModItems.WOODEN_ARMORSTAND.isEnabled()) {
			new ArmorStand().register(ModItems.WOODEN_ARMORSTAND.get());
		}
		if (ConfigBlocksItems.enableCrossbow) {
			new Firework().register(Items.fireworks);
		}
		if (ConfigBlocksItems.enableNewBoats && ConfigBlocksItems.replaceOldBoats) {
			BlockDispenser.dispenseBehaviorRegistry.putObject(Items.boat, new DispenserBehaviourNewBoat());
		}
		if (ModBlocks.RESPAWN_ANCHOR.isEnabled()) {
			new AnchorCharge().register(Item.getItemFromBlock(Blocks.glowstone));
		}
	}

	private static class Shears extends DispenserUse {

		@Override
		protected boolean isKept(World world, int x, int y, int z, ItemStack stack) {
			return hasDefaultFallback();
		}

		@Override
		protected ItemStack use(World world, int x, int y, int z, IBlockSource source, ItemStack stack) {
			if (takeHoney(world, x, y, z)) {
				world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":block.beehive.shear", 1, 1);
				EntityItem combs = new EntityItem(world, x + 0.5D, y + 0.5D, z + 0.5D, ModItems.HONEYCOMB.newItemStack(3));
				world.spawnEntityInWorld(combs);
				return damage(world, stack);
			}
			for (Entity entity : getEntities(world, x, y, z, Entity.class)) {
				if (entity instanceof IShearable shearable && shearable.isShearable(stack, world, x, y, z)) {
					for (ItemStack drop : shearable.onSheared(stack, world, x, y, z, 0)) {
						EntityItem item = entity.entityDropItem(drop, 1);
						item.motionY += world.rand.nextFloat() * 0.05D;
						item.motionX += (world.rand.nextFloat() - world.rand.nextFloat()) * 0.1D;
						item.motionZ += (world.rand.nextFloat() - world.rand.nextFloat()) * 0.1D;
					}
					return damage(world, stack);
				}
			}
			if (ConfigFunctions.enableModernLeads) {
				for (Entity entity : getEntities(world, x, y, z, Entity.class)) {
					if (LeashEventHandler.cut(entity)) {
						return damage(world, stack);
					}
				}
			}
			return null;
		}
	}

	private static class HorseArmor extends DispenserUse {

		@Override
		protected ItemStack use(World world, int x, int y, int z, IBlockSource source, ItemStack stack) {
			for (EntityHorse horse : getEntities(world, x, y, z, EntityHorse.class)) {
				if (horse.isEntityAlive() && horse.isTame() && horse.func_110259_cr/*canWearArmor*/() && putOn(horse, ARMOR_SLOT, stack)) {
					return takeOne(stack);
				}
			}
			return null;
		}
	}

	private static class Saddle extends DispenserUse {

		@Override
		protected ItemStack use(World world, int x, int y, int z, IBlockSource source, ItemStack stack) {
			for (EntityHorse horse : getEntities(world, x, y, z, EntityHorse.class)) {
				if (horse.isEntityAlive() && horse.isTame() && horse.isAdultHorse() && putOn(horse, SADDLE_SLOT, stack)) {
					return takeOne(stack);
				}
			}
			for (EntityPig pig : getEntities(world, x, y, z, EntityPig.class)) {
				if (pig.isEntityAlive() && !pig.getSaddled() && !pig.isChild()) {
					pig.setSaddled(true);
					pig.playSound("mob.horse.leather", 1, 1);
					return takeOne(stack);
				}
			}
			for (EntityStrider strider : getEntities(world, x, y, z, EntityStrider.class)) {
				if (strider.isEntityAlive() && !strider.isSaddled() && !strider.isChild()) {
					strider.setSaddled(true);
					strider.playSound(Reference.MCAssetVer + ":entity.strider.saddle", 1, 1);
					return takeOne(stack);
				}
			}
			return null;
		}
	}

	private static class LlamaCarpet extends DispenserUse {

		@Override
		protected ItemStack use(World world, int x, int y, int z, IBlockSource source, ItemStack stack) {
			for (EntityLlama llama : getEntities(world, x, y, z, EntityLlama.class)) {
				if (llama.isEntityAlive() && llama.canWear(stack)) {
					llama.putOn(stack);
					return takeOne(stack);
				}
			}
			return null;
		}
	}

	private static class HorseChest extends LlamaCarpet {

		@Override
		protected ItemStack use(World world, int x, int y, int z, IBlockSource source, ItemStack stack) {
			for (EntityHorse horse : getEntities(world, x, y, z, EntityHorse.class)) {
				if (horse.isEntityAlive() && horse.isTame() && horse.isAdultHorse() && horse.func_110229_cs/*canWearChest*/() && !horse.isChested()) {
					horse.setChested(true);
					horse.func_110226_cD/*initHorseChest*/();
					horse.playSound("mob.chickenplop", 1, (world.rand.nextFloat() - world.rand.nextFloat()) * 0.2F + 1);
					return takeOne(stack);
				}
			}
			return super.use(world, x, y, z, source, stack);
		}
	}

	private static class Bottle extends DispenserUse {

		@Override
		protected ItemStack use(World world, int x, int y, int z, IBlockSource source, ItemStack stack) {
			ItemStack filled;
			if (ModItems.HONEY_BOTTLE.isEnabled() && takeHoney(world, x, y, z)) {
				filled = ModItems.HONEY_BOTTLE.newItemStack();
			} else if (CompatWater.isWater(world, x, y, z)) {
				filled = new ItemStack(Items.potionitem);
			} else {
				return null;
			}
			return replaceOne(source, stack, filled);
		}

		@Override
		protected void playSuccessSound(World world, int x, int y, int z, IBlockSource source) {
			world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":item.bottle.fill", 1, 1);
		}
	}

	private static class WaterBottle extends DispenserUse {

		@Override
		protected ItemStack use(World world, int x, int y, int z, IBlockSource source, ItemStack stack) {
			if (!ModBlocks.MUD.isEnabled() || stack.getItemDamage() != 0 || Items.potionitem.getEffects(stack) != null) {
				return null;
			}
			Block block = world.getBlock(x, y, z);
			if (!(block == Blocks.dirt && world.getBlockMetadata(x, y, z) != 2) && block != ModBlocks.COARSE_DIRT.get()) {
				return null;
			}
			world.setBlock(x, y, z, ModBlocks.MUD.get());
			world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":item.bottle.empty", 1, 1);
			return replaceOne(source, stack, new ItemStack(Items.glass_bottle));
		}
	}

	private static class WaterBoneMeal extends DispenserUse {

		private static final int BONE_MEAL = 15;
		private static final int GROWTH_PARTICLES = 2005;

		@Override
		protected ItemStack use(World world, int x, int y, int z, IBlockSource source, ItemStack stack) {
			if (stack.getItemDamage() != BONE_MEAL || !CompatWater.isFullWater(world, x, y, z)) {
				return null;
			}
			BlockSeagrass.growOnGround(world, world.rand, x, y, z);
			world.playAuxSFX(GROWTH_PARTICLES, x, y, z, 0);
			return takeOne(stack);
		}
	}

	private static class Wax extends DispenserUse {

		@Override
		protected ItemStack use(World world, int x, int y, int z, IBlockSource source, ItemStack stack) {
			TileEntity tile = world.getTileEntity(x, y, z);
			if (tile instanceof IModernSign sign && ConfigFunctions.enableModernSigns) {
				return sign.etfuturum$getContents().wax() ? takeOne(stack) : null;
			}
			return world.getBlock(x, y, z) instanceof IDegradable copper && copper.wax(world, x, y, z) ? takeOne(stack) : null;
		}
	}

	private static class AnchorCharge extends DispenserUse {

		@Override
		protected boolean isKept(World world, int x, int y, int z, ItemStack stack) {
			return world.getBlock(x, y, z) instanceof BlockRespawnAnchor;
		}

		@Override
		protected ItemStack use(World world, int x, int y, int z, IBlockSource source, ItemStack stack) {
			return world.getBlock(x, y, z) instanceof BlockRespawnAnchor anchor && anchor.charge(world, x, y, z, null) ? takeOne(stack) : null;
		}
	}

	/**
	 * Puts what can be worn on who stands in front, also on armor stands.
	 */
	private static class Equipment extends DispenserUse {

		private static final float ALWAYS_DROPPED = 2;

		@Override
		protected ItemStack use(World world, int x, int y, int z, IBlockSource source, ItemStack stack) {
			for (EntityLivingBase wearer : getEntities(world, x, y, z, EntityLivingBase.class)) {
				if (wearer.isEntityAlive() && equip(wearer, stack)) {
					return takeOne(stack);
				}
			}
			return null;
		}

		private static boolean equip(EntityLivingBase wearer, ItemStack stack) {
			ItemStack equipment = stack.copy();
			equipment.stackSize = 1;
			if (stack.getItem() instanceof ItemShield) {
				if (!(wearer instanceof EntityPlayer player) || !OffhandAPI.hasOffhand(player) || OffhandAPI.getOffhandItem(player) != null) {
					return false;
				}
				OffhandAPI.setOffhandItem(player, equipment);
				return true;
			}
			int slot = EquipmentSlots.getArmorSlot(stack, wearer);
			if (slot == EquipmentSlots.NONE || wearer.getEquipmentInSlot(slot) != null) {
				return false;
			}
			if (wearer instanceof EntityLiving mob) {
				if (!(mob instanceof EntityArmourStand)) {
					if (!mob.canPickUpLoot()) {
						return false;
					}
					mob.setEquipmentDropChance(slot, ALWAYS_DROPPED);
					mob.func_110163_bv/*enablePersistence*/();
				}
			} else if (!(wearer instanceof EntityPlayer)) {
				return false;
			}
			wearer.setCurrentItemOrArmor(slot, equipment);
			return true;
		}
	}

	private static class Skull extends Equipment {

		private static final int WITHER_SKELETON = 1;

		@Override
		protected boolean isKept(World world, int x, int y, int z, ItemStack stack) {
			return stack.getItemDamage() == WITHER_SKELETON;
		}

		@Override
		protected ItemStack use(World world, int x, int y, int z, IBlockSource source, ItemStack stack) {
			if (stack.getItemDamage() == WITHER_SKELETON && ConfigEntities.enableModernWither
					&& DispenserBehaviourWitherSpawning.placeSkull(world, x, y, z, BlockDispenser.func_149937_b/*getFacingDirection*/(source.getBlockMetadata()))) {
				return takeOne(stack);
			}
			return super.use(world, x, y, z, source, stack);
		}
	}

	private static class Lighter extends DispenserUse {

		@Override
		protected boolean isKept(World world, int x, int y, int z, ItemStack stack) {
			return true;
		}

		@Override
		protected ItemStack use(World world, int x, int y, int z, IBlockSource source, ItemStack stack) {
			return light(world, x, y, z) ? damage(world, stack) : null;
		}

		private static boolean light(World world, int x, int y, int z) {
			Block block = world.getBlock(x, y, z);
			if (block.isAir(world, x, y, z)) {
				//The fire goes out at once if it can't stay there, unless it has become a portal
				return world.setBlock(x, y, z, Blocks.fire) && !world.isAirBlock(x, y, z);
			}
			if (block instanceof BlockCampfire campfire) {
				return campfire.light(world, x, y, z);
			}
			if (block instanceof BlockCandleBase candle) {
				return candle.light(world, x, y, z);
			}
			if (block instanceof BlockTNT) {
				block.onBlockDestroyedByPlayer(world, x, y, z, 1);
				world.setBlockToAir(x, y, z);
				return true;
			}
			return false;
		}

		@Override
		protected void playSuccessSound(World world, int x, int y, int z, IBlockSource source) {
			world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "fire.ignite", 1, world.rand.nextFloat() * 0.4F + 0.8F);
		}
	}

	private static class ArmorStand extends DispenserUse {

		private static final float[] YAW = {0, 0, 180, 0, 90, -90};

		@Override
		protected ItemStack use(World world, int x, int y, int z, IBlockSource source, ItemStack stack) {
			ItemArmorStand.place(world, x, y, z, YAW[BlockDispenser.func_149937_b/*getFacingDirection*/(source.getBlockMetadata()).ordinal()], stack);
			return takeOne(stack);
		}
	}

	/**
	 * The rocket flies where the dispenser points to.
	 */
	private static class Firework extends DispenserUse {

		//Outside of the block of the dispenser
		private static final double DISTANCE = 0.50001D;
		private static final float SPEED = 0.5F;
		private static final float INACCURACY = 1;

		@Override
		protected ItemStack use(World world, int x, int y, int z, IBlockSource source, ItemStack stack) {
			EnumFacing facing = BlockDispenser.func_149937_b/*getFacingDirection*/(source.getBlockMetadata());
			Vec3 direction = Vec3.createVectorHelper(facing.getFrontOffsetX(), facing.getFrontOffsetY(), facing.getFrontOffsetZ());
			EntityCrossbowFirework rocket = new EntityCrossbowFirework(world, stack, source.getX() + direction.xCoord * DISTANCE, source.getY() + direction.yCoord * DISTANCE, source.getZ() + direction.zCoord * DISTANCE);
			rocket.setHeading(direction, SPEED, INACCURACY);
			world.spawnEntityInWorld(rocket);
			return takeOne(stack);
		}

		@Override
		protected void playSuccessSound(World world, int x, int y, int z, IBlockSource source) {
			world.playSoundEffect(source.getX(), source.getY(), source.getZ(), "fireworks.launch", 1, 1.2F);
		}
	}

	private static class GolemHead extends Equipment {

		@Override
		protected boolean isKept(World world, int x, int y, int z, ItemStack stack) {
			return true;
		}

		@Override
		protected ItemStack use(World world, int x, int y, int z, IBlockSource source, ItemStack stack) {
			if (!world.isAirBlock(x, y, z) || !isGolemBody(world, x, y - 1, z)) {
				return super.use(world, x, y, z, source, stack);
			}
			//The pumpkin builds the golem once it is there
			world.setBlock(x, y, z, Blocks.pumpkin, source.getBlockMetadata() & 3, 3);
			return takeOne(stack);
		}

		private static boolean isGolemBody(World world, int x, int y, int z) {
			Block body = world.getBlock(x, y, z);
			if (body == Blocks.snow) {
				return world.getBlock(x, y - 1, z) == Blocks.snow;
			}
			if (body == Blocks.iron_block) {
				return world.getBlock(x, y - 1, z) == Blocks.iron_block
						&& (world.getBlock(x - 1, y, z) == Blocks.iron_block && world.getBlock(x + 1, y, z) == Blocks.iron_block
						|| world.getBlock(x, y, z - 1) == Blocks.iron_block && world.getBlock(x, y, z + 1) == Blocks.iron_block);
			}
			return ConfigEntities.enableCopperGolems && ModBlocks.COPPER_BLOCK.isEnabled() && body == ModBlocks.COPPER_BLOCK.get();
		}
	}

	private static boolean putOn(EntityHorse horse, int slot, ItemStack stack) {
		if (horse.horseChest.getStackInSlot(slot) != null) {
			return false;
		}
		ItemStack equipment = stack.copy();
		equipment.stackSize = 1;
		horse.horseChest.setInventorySlotContents(slot, equipment);
		return true;
	}

	/**
	 * @return If the hive was full, it is empty then
	 */
	private static boolean takeHoney(World world, int x, int y, int z) {
		if (!(world.getTileEntity(x, y, z) instanceof TileEntityBeeHive hive) || hive.getHoneyLevel() < FULL_HONEY_LEVEL) {
			return false;
		}
		hive.setHoneyLevel(0);
		hive.angerBees(null, TileEntityBeeHive.State.BEE_RELEASED);
		BlockBeeHive.updateHiveState(world, x, y, z, false);
		return true;
	}
}
