package ganymedes01.etfuturum.items;

import ganymedes01.etfuturum.dispenser.DispenserBehaviourMobSpawnEgg;
import ganymedes01.etfuturum.entities.EntityCamel;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.BlockLiquid;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.MobSpawnerBaseLogic;
import net.minecraft.util.Facing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

/**
 * The spawn eggs of mobs that 1.7.10 has, but gives no egg to. The first ones are not mobs of their own there, only another type of horse or
 * skeleton, so they can't be a damage value of the egg of the game. The others would become part of what other mods choose random mobs from.
 */
public class ItemMobSpawnEgg extends BaseSubtypesItem {

	private static final Type[] TYPES = Type.values();
	private static final float WITHER_SKELETON_DAMAGE = 4;

	private enum Type {
		DONKEY("EntityHorse", 1),
		MULE("EntityHorse", 2),
		ZOMBIE_HORSE("EntityHorse", 3),
		SKELETON_HORSE("EntityHorse", 4),
		WITHER_SKELETON("Skeleton", 1),
		IRON_GOLEM("VillagerGolem", 0),
		SNOW_GOLEM("SnowMan", 0),
		WITHER("WitherBoss", 0),
		ENDER_DRAGON("EnderDragon", 0);

		private final String entity;
		private final int variant;

		Type(String entity, int variant) {
			this.entity = entity;
			this.variant = variant;
		}

		private boolean isHorse() {
			return ordinal() <= SKELETON_HORSE.ordinal();
		}
	}

	public ItemMobSpawnEgg() {
		super(getTextures());
		setCreativeTab(CreativeTabs.tabMisc);
		setUnlocalizedName("mob_spawn_egg");
		BlockDispenser.dispenseBehaviorRegistry.putObject(this, new DispenserBehaviourMobSpawnEgg());
	}

	@Override
	public String getUnlocalizedName(ItemStack stack) {
		return "item." + getNameDomain() + ".spawn_egg." + getType(stack).name().toLowerCase();
	}

	private static String[] getTextures() {
		String[] textures = new String[TYPES.length];
		for (int i = 0; i < textures.length; i++) {
			textures[i] = TYPES[i].name().toLowerCase() + "_spawn_egg";
		}
		return textures;
	}

	/**
	 * @return The name that the mob has in newer versions
	 */
	public static String getMob(ItemStack stack) {
		return getType(stack).name().toLowerCase();
	}

	private static Type getType(ItemStack stack) {
		return TYPES[stack.getItemDamage() % TYPES.length];
	}

	@Override
	public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
		if (!world.isRemote) {
			Block block = world.getBlock(x, y, z);
			//The render type of fences
			double offset = side == 1 && block.getRenderType() == 11 ? 0.5D : 0;
			use(stack, player, spawn(world, stack, x + Facing.offsetsXForSide[side] + 0.5D, y + Facing.offsetsYForSide[side] + offset, z + Facing.offsetsZForSide[side] + 0.5D));
		}
		return true;
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		if (!world.isRemote) {
			MovingObjectPosition hit = getMovingObjectPositionFromPlayer(world, player, true);
			if (hit != null && hit.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK && world.canMineBlock(player, hit.blockX, hit.blockY, hit.blockZ)
					&& player.canPlayerEdit(hit.blockX, hit.blockY, hit.blockZ, hit.sideHit, stack) && world.getBlock(hit.blockX, hit.blockY, hit.blockZ) instanceof BlockLiquid) {
				use(stack, player, spawn(world, stack, hit.blockX + 0.5D, hit.blockY, hit.blockZ + 0.5D));
			}
		}
		return stack;
	}

	private static void use(ItemStack stack, EntityPlayer player, Entity spawned) {
		if (spawned != null && !player.capabilities.isCreativeMode) {
			stack.stackSize--;
		}
	}

	/**
	 * Eggs used on a mob of the same type make a baby.
	 *
	 * @return Whether the egg is for the mob
	 */
	public static boolean spawnBaby(ItemStack stack, EntityPlayer player, Entity target) {
		Type type = getType(stack);
		if (!type.isHorse() || !(target instanceof EntityHorse horse) || target instanceof EntityCamel || horse.getHorseType() != type.variant) {
			return false;
		}
		if (!target.worldObj.isRemote) {
			EntityHorse baby = (EntityHorse) spawn(target.worldObj, stack, target.posX, target.posY, target.posZ);
			if (baby != null) {
				baby.setGrowingAge(-24000);
			}
			use(stack, player, baby);
		}
		return true;
	}

	/**
	 * @return null if the mob does not exist
	 */
	public static Entity spawn(World world, ItemStack stack, double x, double y, double z) {
		Type type = getType(stack);
		if (!(EntityList.createEntityByName(type.entity, world) instanceof EntityLiving mob)) {
			return null;
		}
		mob.setLocationAndAngles(x, y, z, MathHelper.wrapAngleTo180_float(world.rand.nextFloat() * 360), 0);
		mob.rotationYawHead = mob.rotationYaw;
		mob.renderYawOffset = mob.rotationYaw;
		IEntityLivingData data = type.isHorse() ? new EntityHorse.GroupData(type.variant, 0) : null;
		mob.onSpawnWithEgg(data);
		if (mob instanceof EntitySkeleton skeleton) {
			skeleton.setCurrentItemOrArmor(0, new ItemStack(Items.stone_sword));
			skeleton.setSkeletonType(type.variant);
			skeleton.setCombatTask();
			skeleton.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(WITHER_SKELETON_DAMAGE);
			skeleton.setHealth(skeleton.getMaxHealth());
		}
		if (stack.hasDisplayName()) {
			mob.setCustomNameTag(stack.getDisplayName());
		}
		world.spawnEntityInWorld(mob);
		mob.playLivingSound();
		return mob;
	}

	/**
	 * The name of the mob for {@link EntityList}, or null if the mob needs more than that.
	 */
	public static String getEntityName(ItemStack stack) {
		Type type = getType(stack);
		return type.variant == 0 ? type.entity : null;
	}

	/**
	 * @return Whether the spawner had another mob
	 */
	public static boolean setSpawner(ItemStack stack, MobSpawnerBaseLogic spawner) {
		Type type = getType(stack);
		NBTTagCompound properties = new NBTTagCompound();
		if (type.isHorse()) {
			properties.setInteger("Type", type.variant);
		} else if (type == Type.WITHER_SKELETON) {
			properties.setByte("SkeletonType", (byte) type.variant);
			NBTTagList equipment = new NBTTagList();
			equipment.appendTag(new ItemStack(Items.stone_sword).writeToNBT(new NBTTagCompound()));
			for (int i = 0; i < 4; i++) {
				equipment.appendTag(new NBTTagCompound());
			}
			properties.setTag("Equipment", equipment);
		}
		NBTTagCompound nbt = new NBTTagCompound();
		spawner.writeToNBT(nbt);
		if (nbt.getString("EntityId").equals(type.entity) && nbt.getCompoundTag("SpawnData").equals(properties)) {
			return false;
		}
		nbt.setString("EntityId", type.entity);
		nbt.removeTag("SpawnPotentials");
		nbt.removeTag("SpawnData");
		if (!properties.hasNoTags()) {
			nbt.setTag("SpawnData", properties);
		}
		spawner.readFromNBT(nbt);
		return true;
	}
}
