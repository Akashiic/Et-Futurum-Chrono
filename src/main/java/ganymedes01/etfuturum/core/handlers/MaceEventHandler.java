package ganymedes01.etfuturum.core.handlers;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.ModEnchantments;
import ganymedes01.etfuturum.advancement.OverworldAdvancement;
import ganymedes01.etfuturum.combat.ModernArmor;
import ganymedes01.etfuturum.elytra.IElytraPlayer;
import ganymedes01.etfuturum.entities.WindBurst;
import ganymedes01.etfuturum.items.ItemMace;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.network.SmashMessage;
import ganymedes01.etfuturum.spectator.SpectatorMode;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;

import java.util.List;
import java.util.UUID;

/**
 * What maces do.
 */
public final class MaceEventHandler {

	public static final MaceEventHandler INSTANCE = new MaceEventHandler();

	private static final UUID SMASH_ID = UUID.fromString("0a4b0c0e-9b0b-4c5c-8f0e-6e2a53b5d7a1");

	private static final float MIN_FALL = 1.5F;
	private static final float HEAVY_FALL = 5;
	private static final float OVERKILL_DAMAGE = 100;
	private static final double KNOCKBACK_RADIUS = 3.5D;
	private static final double KNOCKBACK = 0.7D;
	private static final double PARTICLE_RANGE = 32;
	private static final double DENSITY_DAMAGE = 0.5D;
	private static final float ARMOR_POINTS = 25;
	private static final float BREACH_EFFECT = 0.15F;
	private static final float BURST_RADIUS = 3.5F;
	private static final double[] BURST_KNOCKBACK = {1.2D, 1.75D, 2.2D};

	private MaceEventHandler() {
	}

	public static boolean canSmash(EntityPlayer player) {
		return player.fallDistance > MIN_FALL && !(player instanceof IElytraPlayer elytraPlayer && elytraPlayer.etfu$isElytraFlying());
	}

	private static int getLevel(Enchantment enchantment, ItemStack stack) {
		return enchantment == null ? 0 : EnchantmentHelper.getEnchantmentLevel(enchantment.effectId, stack);
	}

	private static double getSmashDamage(float fall, ItemStack mace) {
		double damage;
		if (fall <= 3) {
			damage = 4 * fall;
		} else if (fall <= 8) {
			damage = 12 + 2 * (fall - 3);
		} else {
			damage = 14 + fall;
		}
		return damage + getLevel(ModEnchantments.density, mace) * DENSITY_DAMAGE * fall;
	}

	/**
	 * Critical hits also multiply the damage of the fall, so it has to be there before the attack starts.
	 */
	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onAttack(AttackEntityEvent event) {
		EntityPlayer player = event.entityPlayer;
		if (player.worldObj.isRemote) {
			return;
		}
		removeSmashDamage(player);
		ItemStack held = player.getHeldItem();
		if (held != null && held.getItem() instanceof ItemMace && canSmash(player)) {
			player.getEntityAttribute(SharedMonsterAttributes.attackDamage).applyModifier(new AttributeModifier(SMASH_ID, "Smash attack", getSmashDamage(player.fallDistance, held), 0).setSaved(false));
		}
	}

	/**
	 * @return What the fall has added to the damage of the attack that is about to happen
	 */
	public static double getSmashDamage(EntityPlayer player) {
		AttributeModifier modifier = player.getEntityAttribute(SharedMonsterAttributes.attackDamage).getModifier(SMASH_ID);
		return modifier == null ? 0 : modifier.getAmount();
	}

	private static void removeSmashDamage(EntityPlayer player) {
		IAttributeInstance attribute = player.getEntityAttribute(SharedMonsterAttributes.attackDamage);
		AttributeModifier modifier = attribute.getModifier(SMASH_ID);
		if (modifier != null) {
			attribute.removeModifier(modifier);
		}
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
	public void onDamage(LivingAttackEvent event) {
		if (event.source.getSourceOfDamage() instanceof EntityPlayerMP player) {
			removeSmashDamage(player);
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onHurt(LivingHurtEvent event) {
		if (!(event.source.getSourceOfDamage() instanceof EntityLivingBase attacker) || attacker != event.source.getEntity()) {
			return;
		}
		ItemStack held = attacker.getHeldItem();
		if (held == null || !(held.getItem() instanceof ItemMace)) {
			return;
		}
		int breach = getLevel(ModEnchantments.breach, held);
		float armor = Math.min(event.entityLiving.getTotalArmorValue(), ARMOR_POINTS - 1) / ARMOR_POINTS;
		if (breach > 0 && armor > 0 && !event.source.isUnblockable() && !ModernArmor.appliesTo(event.entityLiving)) {
			//The armor takes its full part of this later
			event.ammount *= (1 - Math.max(0, armor - BREACH_EFFECT * breach)) / (1 - armor);
		}
		if (attacker instanceof EntityPlayer player && canSmash(player) && event.source.damageType.equals("player")) {
			//For the death message, every attack has its own source
			event.source.damageType = "mace_smash";
			if (event.ammount >= OVERKILL_DAMAGE) {
				OverworldAdvancement.OVEROVERKILL.award(player);
			}
		}
	}

	/**
	 * Comes after the damage.
	 */
	public static void smash(EntityPlayerMP player, EntityLivingBase target, ItemStack mace) {
		World world = player.worldObj;
		player.motionY = 0.01D;
		sendMotion(player);
		FallImpulseHandler.start(player, true);

		boolean heavy = player.fallDistance > HEAVY_FALL;
		String sound = target.onGround ? heavy ? "smash_ground_heavy" : "smash_ground" : "smash_air";
		world.playSoundAtEntity(player, Reference.MCAssetVer + ":item.mace." + sound, 1, 1);
		showParticles(target);
		pushOthers(player, target, heavy);

		int burst = getLevel(ModEnchantments.windBurst, mace);
		if (burst > 0) {
			WindBurst.create(world, null, player.posX, player.boundingBox.minY, player.posZ, BURST_RADIUS, BURST_KNOCKBACK[Math.min(burst, BURST_KNOCKBACK.length) - 1], true, true,
					Reference.MCAssetVer + ":entity.wind_charge.wind_burst");
		}
		player.fallDistance = 0;
	}

	private static void sendMotion(EntityPlayerMP player) {
		if (player.playerNetServerHandler != null) {
			player.playerNetServerHandler.sendPacket(new S12PacketEntityVelocity(player));
		}
	}

	private static void showParticles(EntityLivingBase target) {
		int x = MathHelper.floor_double(target.posX);
		int y = MathHelper.floor_double(target.boundingBox.minY - 0.2D);
		int z = MathHelper.floor_double(target.posZ);
		Block block = target.worldObj.getBlock(x, y, z);
		if (block.getMaterial() != Material.air) {
			EtFuturum.networkWrapper.sendToAllAround(new SmashMessage(x, y, z), new NetworkRegistry.TargetPoint(target.dimension, x, y, z, PARTICLE_RANGE));
		}
	}

	@SuppressWarnings("unchecked")
	private static void pushOthers(EntityPlayer player, EntityLivingBase target, boolean heavy) {
		for (EntityLivingBase nearby : (List<EntityLivingBase>) player.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, target.boundingBox.expand(KNOCKBACK_RADIUS, KNOCKBACK_RADIUS, KNOCKBACK_RADIUS))) {
			if (nearby == player || nearby == target || !canPush(player, target, nearby)) {
				continue;
			}
			Vec3 way = Vec3.createVectorHelper(nearby.posX - target.posX, nearby.boundingBox.minY - target.boundingBox.minY, nearby.posZ - target.posZ);
			double power = (KNOCKBACK_RADIUS - way.lengthVector()) * KNOCKBACK * (heavy ? 2 : 1) * (1 - nearby.getEntityAttribute(SharedMonsterAttributes.knockbackResistance).getAttributeValue());
			if (power <= 0) {
				continue;
			}
			way = way.normalize();
			nearby.addVelocity(way.xCoord * power, KNOCKBACK, way.zCoord * power);
			if (nearby instanceof EntityPlayerMP other) {
				sendMotion(other);
			} else {
				nearby.velocityChanged = true;
			}
		}
	}

	private static boolean canPush(EntityPlayer player, EntityLivingBase target, EntityLivingBase nearby) {
		if (nearby instanceof EntityPlayer other && (other.capabilities.isFlying || SpectatorMode.isSpectator(other))) {
			return false;
		}
		return !player.isOnSameTeam(nearby) && !(nearby instanceof IEntityOwnable pet && pet.getOwner() == target);
	}
}
