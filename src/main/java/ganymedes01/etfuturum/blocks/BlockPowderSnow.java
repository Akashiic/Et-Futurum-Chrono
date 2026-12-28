package ganymedes01.etfuturum.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.client.model.quad.FurnitureModels;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.ducks.IStuckEntity;
import ganymedes01.etfuturum.entities.EntityEndermite;
import ganymedes01.etfuturum.entities.EntityFox;
import ganymedes01.etfuturum.entities.EntityFrostbite;
import ganymedes01.etfuturum.entities.EntityPolarBear;
import ganymedes01.etfuturum.entities.EntityRabbit;
import ganymedes01.etfuturum.entities.EntityStrider;
import ganymedes01.etfuturum.entities.EntitySulfurCube;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.entity.monster.EntitySilverfish;
import net.minecraft.entity.monster.EntitySnowman;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.List;
import java.util.Random;

/**
 * Entities sink into it and freeze, unless they wear something made of leather.
 */
public class BlockPowderSnow extends BlockQuadModel {

	public static final int TICKS_TO_FREEZE = 140;
	private static final int DAMAGE_INTERVAL = 40;
	private static final int THAW_SPEED = 2;
	/** The server only moves players when their game tells it to, so there can be some ticks between two collisions. */
	private static final int MAX_DELAY = 10;
	private static final float SOLID_FALL_DISTANCE = 2.5F;
	private static final double HORIZONTAL_SPEED = 0.9D;
	private static final double VERTICAL_SPEED = 1.5D;
	private static final double SINK_SPEED = -0.04D; //0.12 blocks per tick together with the gravity
	private static final double CLIMB_SPEED = 0.2D;
	private static final float[][] LANDING_BOXES = {{0, 0, 0, 16, 14.4F, 16}};
	private static final String FROZEN_TICKS_TAG = "etfuturum_frozen_ticks";
	private static final String LAST_FROZEN_TAG = "etfuturum_last_frozen";
	private static final String LAST_INSIDE_TAG = "etfuturum_last_in_powder_snow";
	private static final float EFFECT_DAMAGE = 1.5F;
	public static final DamageSource FREEZE = new DamageSource("etfuturum.freeze").setDamageBypassesArmor();
	/** One for each combination of sides that are visible, with a bit for each {@link ForgeDirection}. */
	private static final QuadModel[] MODELS = createModels();

	public BlockPowderSnow() {
		super(MaterialNotSolid.POWDER_SNOW, "powder_snow", "powder_snow");
		setHardness(0.25F);
		setLightOpacity(1);
		setBlockSound(ModSounds.soundPowderSnow);
		setCreativeTab(null);
	}

	private static QuadModel[] createModels() {
		QuadModel[] models = new QuadModel[1 << 6];
		for (int sides = 0; sides < models.length; sides++) {
			models[sides] = new QuadModel();
			for (QuadModel.Quad quad : FurnitureModels.POWDER_SNOW.getQuads()) {
				if ((sides & 1 << getSide(quad)) != 0) {
					models[sides].add(quad);
				}
			}
		}
		return models;
	}

	private static int getSide(QuadModel.Quad quad) {
		double x = 0;
		double y = 0;
		double z = 0;
		for (int i = 0; i < 4; i++) {
			x += quad.getX(i) / 4;
			y += quad.getY(i) / 4;
			z += quad.getZ(i) / 4;
		}
		for (ForgeDirection direction : ForgeDirection.VALID_DIRECTIONS) {
			if ((x - 8) * direction.offsetX + (y - 8) * direction.offsetY + (z - 8) * direction.offsetZ > 7.9D) {
				return direction.ordinal();
			}
		}
		throw new IllegalStateException("There is a face inside of the powder snow");
	}

	/**
	 * @return For how long the entity was in the snow, it is less if it left it for some time
	 */
	public static int getFrozenTicks(Entity entity) {
		NBTTagCompound data = entity.getEntityData();
		long elapsed = Math.max(entity.worldObj.getTotalWorldTime() - data.getLong(LAST_FROZEN_TAG) - MAX_DELAY, 0);
		return (int) Math.max(data.getInteger(FROZEN_TICKS_TAG) - THAW_SPEED * elapsed, 0);
	}

	public static boolean isImmune(EntityLivingBase entity) {
		return entity instanceof EntitySnowman || entity instanceof EntityPolarBear || entity.getCreatureAttribute() == EnumCreatureAttribute.UNDEAD;
	}

	public static boolean canFreeze(EntityLivingBase entity) {
		if (isImmune(entity) || entity instanceof EntityPlayer player && player.capabilities.isCreativeMode) {
			return false;
		}
		if (entity instanceof EntitySulfurCube cube && cube.hasBlock()) {
			return false;
		}
		return !hasWarmArmor(entity);
	}

	public static boolean hasWarmArmor(EntityLivingBase entity) {
		for (int slot = 1; slot <= 4; slot++) {
			ItemStack armor = entity.getEquipmentInSlot(slot);
			if (armor != null && armor.getItem() instanceof ItemArmor itemArmor && itemArmor.getArmorMaterial() == ItemArmor.ArmorMaterial.CLOTH) {
				return true;
			}
		}
		return false;
	}

	/**
	 * @return If it touched powder snow in this tick or in the one before, no matter if it can freeze
	 */
	public static boolean isInside(Entity entity) {
		NBTTagCompound data = entity.getEntityData();
		return data.hasKey(LAST_INSIDE_TAG) && entity.worldObj.getTotalWorldTime() - data.getLong(LAST_INSIDE_TAG) <= 1;
	}

	private static boolean canWalkOn(Entity entity) {
		if (!(entity instanceof EntityLivingBase living)) {
			return false;
		}
		if (entity instanceof EntityFrostbite || entity instanceof EntityRabbit || entity instanceof EntityFox || entity instanceof EntityEndermite || entity instanceof EntitySilverfish) {
			return true;
		}
		ItemStack boots = living.getEquipmentInSlot(1);
		return boots != null && boots.getItem() == Items.leather_boots;
	}

	/**
	 * Lets the entity freeze by one more tick, without powder snow.
	 */
	public static void freezeByEffect(EntityLivingBase entity) {
		if (!entity.isBurning() && canFreeze(entity)) {
			freeze(entity, true, EFFECT_DAMAGE);
		}
	}

	/**
	 * Counts only once in each tick.
	 *
	 * @param freezes If false, it thaws at once
	 */
	private static void freeze(Entity entity, boolean freezes, float damage) {
		NBTTagCompound data = entity.getEntityData();
		long time = entity.worldObj.getTotalWorldTime();
		long lastTime = data.getLong(LAST_FROZEN_TAG);
		if (time == lastTime) {
			return;
		}
		int added = time > lastTime && time - lastTime <= MAX_DELAY ? (int) (time - lastTime) : 1;
		int ticks = freezes ? Math.min(getFrozenTicks(entity) + added, TICKS_TO_FREEZE) : 0;
		data.setInteger(FROZEN_TICKS_TAG, ticks);
		data.setLong(LAST_FROZEN_TAG, time);
		if (ticks >= TICKS_TO_FREEZE && !entity.worldObj.isRemote && time / DAMAGE_INTERVAL != lastTime / DAMAGE_INTERVAL) {
			entity.attackEntityFrom(FREEZE, entity instanceof EntityBlaze || entity instanceof EntityMagmaCube || entity instanceof EntityStrider ? damage * 5 : damage);
		}
	}

	private boolean areFeetInside(World world, Entity entity) {
		return world.getBlock(MathHelper.floor_double(entity.posX), MathHelper.floor_double(entity.boundingBox.minY + 0.001D), MathHelper.floor_double(entity.posZ)) == this;
	}

	@Override
	public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
		if (entity.isBurning() && !world.isRemote && (entity instanceof EntityPlayer || world.getGameRules().getGameRuleBooleanValue("mobGriefing"))) {
			entity.extinguish();
			world.playAuxSFX(2001, x, y, z, getIdFromBlock(this));
			world.setBlockToAir(x, y, z);
			return;
		}
		if (entity instanceof EntityPlayer player && player.capabilities.isFlying) {
			return;
		}
		entity.getEntityData().setLong(LAST_INSIDE_TAG, world.getTotalWorldTime());
		freeze(entity, entity instanceof EntityLivingBase living && canFreeze(living), 1);
		if (entity instanceof EntityFrostbite frostbite) {
			entity.fallDistance = 0;
			if (entity.isCollidedHorizontally || frostbite.isJumping) {
				entity.motionY = CLIMB_SPEED;
			}
			return;
		}
		if (!(entity instanceof EntityLivingBase) || areFeetInside(world, entity)) {
			entity.fallDistance = 0;
			if (ConfigFunctions.enableModernEntityPhysics) {
				((IStuckEntity) entity).etfuturum$slowDown(HORIZONTAL_SPEED, VERTICAL_SPEED);
				if (canWalkOn(entity) && (entity.isCollidedHorizontally || ((EntityLivingBase) entity).isJumping)) {
					entity.motionY = CLIMB_SPEED;
				}
				return;
			}
			entity.motionX *= HORIZONTAL_SPEED;
			entity.motionZ *= HORIZONTAL_SPEED;
			if (entity instanceof EntityLivingBase living) {
				entity.motionX = 0;
				entity.motionZ = 0;
				entity.motionY = canWalkOn(entity) && (entity.isCollidedHorizontally || living.isJumping) ? CLIMB_SPEED : SINK_SPEED;
			} else {
				entity.motionY = Math.max(entity.motionY, SINK_SPEED);
			}
		}
	}

	@Override
	public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB mask, List<AxisAlignedBB> list, Entity entity) {
		float[][] boxes = null;
		if (entity == null) {
			return;
		}
		if (entity.fallDistance > SOLID_FALL_DISTANCE) {
			boxes = LANDING_BOXES;
		} else if (entity instanceof EntityFallingBlock || canWalkOn(entity) && !entity.isSneaking() && entity.boundingBox.minY >= y + 1 - 1.0E-5D) {
			boxes = FULL_CUBE;
		}
		if (boxes != null) {
			AxisAlignedBB box = AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + boxes[0][4] / 16, z + 1);
			if (mask.intersectsWith(box)) {
				list.add(box);
			}
		}
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
		return null;
	}

	@Override
	public void onFallenUpon(World world, int x, int y, int z, Entity entity, float fallDistance) {
		entity.fallDistance = 0;
	}

	@Override
	public boolean isSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side) {
		return false;
	}

	@Override
	public Item getItemDropped(int meta, Random random, int fortune) {
		return null;
	}

	@Override
	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
		return ModItems.POWDER_SNOW_BUCKET.newItemStack();
	}

	@Override
	protected float[][] getBoxes(IBlockAccess world, int x, int y, int z) {
		return FULL_CUBE;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		int sides = 0;
		for (ForgeDirection direction : ForgeDirection.VALID_DIRECTIONS) {
			Block neighbor = world.getBlock(x + direction.offsetX, y + direction.offsetY, z + direction.offsetZ);
			if (neighbor != this && !neighbor.isOpaqueCube()) {
				sides |= 1 << direction.ordinal();
			}
		}
		return MODELS[sides];
	}

	@Override
	@SideOnly(Side.CLIENT)
	public String getItemIconName() {
		return null;
	}

	@Override
	public boolean getBlocksMovement(IBlockAccess world, int x, int y, int z) {
		return false;
	}
}
