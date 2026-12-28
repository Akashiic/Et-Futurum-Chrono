package ganymedes01.etfuturum.core.handlers;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.ModEnchantments;
import ganymedes01.etfuturum.combat.AttackCharge;
import ganymedes01.etfuturum.combat.AttackCooldown;
import ganymedes01.etfuturum.core.utils.NamedParticles;
import ganymedes01.etfuturum.entities.EntityArmourStand;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.potion.Potion;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.player.AttackEntityEvent;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Swords hit everyone next to the target.
 */
public final class SweepAttackHandler {

	public static final SweepAttackHandler INSTANCE = new SweepAttackHandler();

	/** Without the attack cooldown. This is how long a sword takes to recharge with it, and only a recharged one sweeps. */
	private static final int RECHARGE_TIME = 11;
	private static final double MAX_DISTANCE_SQ = 9;
	/** How much of each block counts for the walked distance. */
	private static final float WALK_STEP = 0.6F;
	/** Who walks still sweeps, but not who runs or flies. */
	private static final float MAX_SPEED = 2.5F;

	private final Map<EntityPlayer, Attack> attacks = new WeakHashMap<>();

	private SweepAttackHandler() {
	}

	/**
	 * Sprinting and falling change during the attack, so this looks at them before it starts.
	 */
	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onAttack(AttackEntityEvent event) {
		EntityPlayer player = event.entityPlayer;
		if (player.worldObj.isRemote) {
			return;
		}
		Attack last = attacks.get(player);
		long time = player.worldObj.getTotalWorldTime();
		AttackCharge charge = AttackCooldown.getCharge(player);
		boolean recharged = charge != null ? AttackCharge.isFull(charge.getAttackStrength()) : last == null || Math.abs(time - last.time) >= RECHARGE_TIME;
		attacks.put(player, new Attack(time, recharged && canSweep(player, event.target) ? event.target.getEntityId() : -1));
	}

	private static boolean canSweep(EntityPlayer player, Entity target) {
		ItemStack held = player.getCurrentEquippedItem();
		return held != null && held.getItem() instanceof ItemSword && player.onGround && !player.isSprinting() && !isCritical(player, target)
				&& (player.distanceWalkedModified - player.prevDistanceWalkedModified) / WALK_STEP < player.getAIMoveSpeed() * MAX_SPEED;
	}

	private static boolean isCritical(EntityPlayer player, Entity target) {
		return player.fallDistance > 0 && !player.onGround && !player.isOnLadder() && !player.isInWater() && !player.isPotionActive(Potion.blindness) && player.ridingEntity == null
				&& target instanceof EntityLivingBase;
	}

	/**
	 * @return If this attack hits the others too, once the target was hurt
	 */
	public boolean willSweep(EntityPlayer player, Entity target) {
		Attack attack = attacks.get(player);
		return attack != null && attack.target == target.getEntityId();
	}

	/**
	 * Runs once the target was hurt.
	 */
	@SuppressWarnings("unchecked")
	public void afterAttack(EntityPlayer player, Entity target) {
		if (player.worldObj.isRemote || !willSweep(player, target)) {
			return;
		}
		attacks.get(player).target = -1;
		player.worldObj.playSoundAtEntity(player, Reference.MCAssetVer + ":entity.player.attack.sweep", 1, 1);

		ItemStack sword = player.getCurrentEquippedItem();
		int level = ModEnchantments.sweepingEdge == null ? 0 : EnchantmentHelper.getEnchantmentLevel(ModEnchantments.sweepingEdge.effectId, sword);
		AttackCharge charge = AttackCooldown.getCharge(player);
		float strength = charge == null ? 1 : charge.getAttackStrength();
		float damage = 1 + level / (level + 1F) * (float) player.getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue() * AttackCharge.getDamageFactor(strength);
		int fire = EnchantmentHelper.getFireAspectModifier(player);
		float lookX = -MathHelper.sin(player.rotationYaw * (float) Math.PI / 180);
		float lookZ = MathHelper.cos(player.rotationYaw * (float) Math.PI / 180);

		for (EntityLivingBase nearby : (List<EntityLivingBase>) player.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, target.boundingBox.expand(1, 0.25D, 1))) {
			if (nearby == player || nearby == target || player.isOnSameTeam(nearby) || nearby instanceof EntityArmourStand || player.getDistanceSqToEntity(nearby) >= MAX_DISTANCE_SQ) {
				continue;
			}
			float bonus = EnchantmentHelper.getEnchantmentModifierLiving(player, nearby);
			if (nearby.attackEntityFrom(DamageSource.causePlayerDamage(player), (damage + bonus) * strength)) {
				nearby.knockBack(player, damage, -lookX, -lookZ);
				if (fire > 0) {
					nearby.setFire(fire * 4);
				}
				EnchantmentHelper.func_151384_a(nearby, player);
				EnchantmentHelper.func_151385_b(player, nearby);
			}
		}
		if (player.worldObj instanceof WorldServer world) {
			world.func_147487_a/*spawnParticle*/(NamedParticles.SWEEP_ATTACK, player.posX + lookX, player.boundingBox.minY + player.height / 2, player.posZ + lookZ, 1, 0, 0, 0, 0);
		}
	}

	private static final class Attack {

		private final long time;
		private int target;

		private Attack(long time, int target) {
			this.time = time;
			this.target = target;
		}
	}
}
