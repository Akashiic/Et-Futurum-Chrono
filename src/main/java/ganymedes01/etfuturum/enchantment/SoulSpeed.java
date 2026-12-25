package ganymedes01.etfuturum.enchantment;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModEnchantments;
import ganymedes01.etfuturum.configuration.configs.ConfigEnchantsPotions;
import ganymedes01.etfuturum.core.utils.NamedParticles;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.WorldServer;

import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Makes walking on soul sand and soul soil faster, which wears the boots out.
 */
public class SoulSpeed extends Enchantment {

	private static final UUID SPEED_ID = UUID.fromString("87f46a96-686f-4796-b035-22e16ee9e038");
	private static final double SPEED = 0.0405D;
	private static final double SPEED_PER_LEVEL = 0.0105D;
	private static final float DAMAGE_CHANCE = 0.04F;
	private static final int PARTICLE_TIME = 5;
	private static final float SOUND_CHANCE = 0.35F;
	/** How far below the feet the block is that they walk on. */
	private static final double GROUND_DEPTH = 0.5D;

	/** Where those who have boots with it were in the last tick, only on the server. */
	private static final Map<EntityLivingBase, double[]> LAST_POSITIONS = new WeakHashMap<>();

	public SoulSpeed() {
		super(ConfigEnchantsPotions.soulSpeedID, 1, EnumEnchantmentType.armor_feet);
		setName("soul_speed");
	}

	private static int getLevel(EntityLivingBase entity) {
		return ModEnchantments.soulSpeed == null ? 0 : EnchantmentHelper.getEnchantmentLevel(ModEnchantments.soulSpeed.effectId, entity.getEquipmentInSlot(1));
	}

	private static boolean canUse(EntityLivingBase entity) {
		return !entity.isRiding() && !(entity instanceof EntityPlayer player && player.capabilities.isFlying);
	}

	/**
	 * @return If soul sand doesn't slow them down
	 */
	public static boolean ignoresSoulSand(EntityLivingBase entity) {
		return canUse(entity) && getLevel(entity) > 0;
	}

	private static boolean isOnSoulBlock(EntityLivingBase entity) {
		Block block = entity.worldObj.getBlock(MathHelper.floor_double(entity.posX), MathHelper.floor_double(entity.boundingBox.minY - GROUND_DEPTH), MathHelper.floor_double(entity.posZ));
		return block == Blocks.soul_sand || ModBlocks.SOUL_SOIL.isEnabled() && block == ModBlocks.SOUL_SOIL.get();
	}

	/**
	 * Only for the server, the client is told about the speed.
	 */
	public static void onLivingUpdate(EntityLivingBase entity) {
		int level = getLevel(entity);
		double[] last = LAST_POSITIONS.get(entity);
		if (level <= 0 && last == null) {
			return;
		}
		IAttributeInstance speed = entity.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
		AttributeModifier active = speed.getModifier(SPEED_ID);
		boolean onSoulBlock = level > 0 && canUse(entity) && isOnSoulBlock(entity);
		//It lasts until they land on something else
		double bonus = onSoulBlock || level > 0 && active != null && canUse(entity) && !entity.onGround ? SPEED + SPEED_PER_LEVEL * (level - 1) : 0;
		if (active != null && active.getAmount() != bonus) {
			speed.removeModifier(active);
			active = null;
		}
		if (active == null && bonus > 0) {
			speed.applyModifier(new AttributeModifier(SPEED_ID, "Soul speed", bonus, 0).setSaved(false));
		}
		if (level <= 0) {
			LAST_POSITIONS.remove(entity);
			return;
		}
		if (last != null && onSoulBlock && entity.onGround && (last[0] != entity.posX || last[2] != entity.posZ)) {
			walk(entity, last);
		}
		LAST_POSITIONS.put(entity, new double[]{entity.posX, entity.posY, entity.posZ});
	}

	private static void walk(EntityLivingBase entity, double[] last) {
		boolean newBlock = MathHelper.floor_double(last[0]) != MathHelper.floor_double(entity.posX) || MathHelper.floor_double(last[1]) != MathHelper.floor_double(entity.posY)
				|| MathHelper.floor_double(last[2]) != MathHelper.floor_double(entity.posZ);
		if (newBlock && entity.getRNG().nextFloat() < DAMAGE_CHANCE) {
			ItemStack boots = entity.getEquipmentInSlot(1);
			boots.damageItem(1, entity);
			if (boots.stackSize <= 0) {
				entity.setCurrentItemOrArmor(1, null);
			}
		}
		if (entity.ticksExisted % PARTICLE_TIME == 0) {
			double x = entity.posX + (entity.getRNG().nextDouble() - 0.5D) * entity.width;
			double z = entity.posZ + (entity.getRNG().nextDouble() - 0.5D) * entity.width;
			((WorldServer) entity.worldObj).func_147487_a/*spawnParticle*/(NamedParticles.SOUL, x, entity.boundingBox.minY + 0.1D, z, 1, 0, 0, 0, 0);
			if (entity.getRNG().nextFloat() < SOUND_CHANCE) {
				entity.worldObj.playSoundAtEntity(entity, Reference.MCAssetVer + ":particle.soul_escape", 0.6F, 0.6F + entity.getRNG().nextFloat() * 0.4F);
			}
		}
	}

	@Override
	public int getMinEnchantability(int level) {
		return level * 10;
	}

	@Override
	public int getMaxEnchantability(int level) {
		return getMinEnchantability(level) + 15;
	}

	@Override
	public int getMaxLevel() {
		return 3;
	}

	@Override
	public boolean canApplyAtEnchantingTable(ItemStack stack) {
		return false;
	}

	@Override
	public boolean isAllowedOnBooks() {
		return false;
	}
}
