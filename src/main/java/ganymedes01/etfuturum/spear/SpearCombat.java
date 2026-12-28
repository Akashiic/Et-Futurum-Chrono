package ganymedes01.etfuturum.spear;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.advancement.OverworldAdvancement;
import ganymedes01.etfuturum.combat.ExtraKnockback;
import ganymedes01.etfuturum.elytra.IElytraPlayer;
import ganymedes01.etfuturum.entities.EntityDrowned;
import ganymedes01.etfuturum.entities.EntityReach;
import ganymedes01.etfuturum.entities.ai.EntityAISpearAttack;
import ganymedes01.etfuturum.items.ItemSpear;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.network.SpearHitMessage;
import ganymedes01.etfuturum.spectator.SpectatorMode;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.boss.EntityDragonPart;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * What spears do. They don't use the normal attack: a jab hits everyone in a line, and so does a spear that is held forward.
 */
public final class SpearCombat {

	public static final SpearCombat INSTANCE = new SpearCombat();

	private static final double MIN_REACH = 2;
	private static final double MAX_REACH = 4.5D;
	private static final double MAX_CREATIVE_REACH = 6.5D;
	private static final double MOB_REACH = 0.5D;
	private static final double MOB_SPEED = 0.2D;
	private static final float HITBOX_MARGIN = 0.125F;
	private static final float KNOCKBACK_PER_LEVEL = 0.5F;
	private static final float EXHAUSTION = 0.1F;
	private static final double LUNGE_SPEED = 0.458D;
	private static final float LUNGE_EXHAUSTION = 4;
	private static final int LUNGE_FOOD = 7;
	private static final int LUNGE_SOUNDS = 3;
	private static final int TICKS_PER_SECOND = 20;
	private static final int KEBAB_MOBS = 5;

	private SpearCombat() {
	}

	@SubscribeEvent
	public void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase == TickEvent.Phase.START) {
			SpearState.get(event.player).updatePlayer(event.player);
		}
	}

	/**
	 * Counts for how long mobs hold their spear forward, for the animation.
	 */
	@SubscribeEvent
	public void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
		EntityLivingBase entity = event.entityLiving;
		if (!entity.worldObj.isRemote || entity instanceof EntityPlayer) {
			return;
		}
		if (ItemSpear.isSpear(entity.getHeldItem()) && entity.isEating()) {
			SpearState state = SpearState.get(entity);
			state.setUseTicks(state.getUseTicks() + 1);
		} else {
			SpearState state = SpearState.peek(entity);
			if (state != null) {
				state.setUseTicks(0);
			}
		}
	}

	@SubscribeEvent
	public void onJoinWorld(EntityJoinWorldEvent event) {
		if (!event.world.isRemote && event.entity instanceof EntityZombie zombie && !(zombie instanceof EntityPigZombie) && !(zombie instanceof EntityDrowned)) {
			zombie.tasks.addTask(1, new EntityAISpearAttack(zombie, 1));
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onHurt(LivingHurtEvent event) {
		if (event.source.getSourceOfDamage() instanceof EntityLivingBase attacker && attacker == event.source.getEntity() && ItemSpear.isSpear(attacker.getHeldItem())
				&& (event.source.damageType.equals("player") || event.source.damageType.equals("mob"))) {
			//For the death message, every attack has its own source
			event.source.damageType = "spear";
		}
	}

	/**
	 * @param tolerance Ticks by which it may come too early
	 */
	public static boolean canJab(EntityPlayer player, int tolerance) {
		return ItemSpear.isSpear(player.getHeldItem()) && !player.isUsingItem() && player.isEntityAlive() && !SpectatorMode.isSpectator(player) && SpearState.get(player).canJab(tolerance);
	}

	/**
	 * The client only does the sounds and the lunge, as it decides about the movement of the player.
	 */
	public static void jab(EntityPlayer player) {
		ItemStack stack = player.getHeldItem();
		ItemSpear spear = (ItemSpear) stack.getItem();
		SpearState.get(player).startCooldown(spear.getType());
		if (!player.worldObj.isRemote) {
			float damage = (float) player.getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue();
			boolean hit = false;
			for (Entity target : findTargets(player, Vec3.createVectorHelper(0, 0, 0))) {
				hit |= stab(player, target, stack, damage, true, true, false);
			}
			if (hit) {
				player.worldObj.playSoundAtEntity(player, spear.getSound("hit"), 1, 1);
			}
		}
		if (stack.stackSize > 0) {
			lunge(player, stack);
		}
		player.playSound(spear.getSound("attack"), 1, 1);
		removeIfBroken(player, stack);
	}

	private static void lunge(EntityPlayer player, ItemStack stack) {
		int level = ItemSpear.getLungeLevel(stack);
		if (level <= 0 || player.isRiding() || player.isInWater() || player instanceof IElytraPlayer elytraPlayer && elytraPlayer.etfu$isElytraFlying()
				|| !player.capabilities.isCreativeMode && player.getFoodStats().getFoodLevel() < LUNGE_FOOD) {
			return;
		}
		if (player.worldObj.isRemote) {
			Vec3 look = getLook(player);
			player.motionX += look.xCoord * LUNGE_SPEED * level;
			player.motionZ += look.zCoord * LUNGE_SPEED * level;
		} else {
			stack.damageItem(1, player);
			player.addExhaustion(LUNGE_EXHAUSTION * level);
		}
		player.playSound(Reference.MCAssetVer + ":item.spear.lunge_" + Math.min(level, LUNGE_SOUNDS), 1, 1);
	}

	public static void startCharge(EntityLivingBase attacker) {
		if (!attacker.worldObj.isRemote && !(attacker instanceof EntityPlayer)) {
			SpearState.get(attacker).startCharge();
		} else {
			SpearState.get(attacker).forgetStabbed();
		}
	}

	/**
	 * Has to be called on every tick in which the spear is held forward.
	 */
	public static void charge(EntityLivingBase attacker, ItemStack stack, int ticks) {
		SpearType type = ((ItemSpear) stack.getItem()).getType();
		SpearState state = SpearState.get(attacker);
		boolean isPlayer = attacker instanceof EntityPlayer;
		if (!isPlayer) {
			state.updateMotion(getRoot(attacker));
		}
		ticks -= type.delayTicks;
		if (ticks < 0 || ticks > type.damageTicks) {
			return;
		}
		Vec3 look = getLook(attacker);
		Vec3 motion = isPlayer && attacker.isRiding() ? getMotion(getRoot(attacker)) : state.getMotion();
		double speed = look.dotProduct(motion) * TICKS_PER_SECOND;
		double factor = isPlayer ? 1 : MOB_SPEED;
		double baseDamage = attacker.getEntityAttribute(SharedMonsterAttributes.attackDamage).getBaseValue();
		boolean hit = false;
		for (Entity target : findTargets(attacker, motion)) {
			Entity whole = target instanceof EntityDragonPart part && part.entityDragonObj instanceof Entity dragon ? dragon : target;
			if (!state.stab(whole, attacker.ticksExisted)) {
				continue;
			}
			double relativeSpeed = Math.max(0, speed - look.dotProduct(getMotion(whole)) * TICKS_PER_SECOND);
			boolean dismounts = ticks <= type.dismountTicks && speed >= type.dismountSpeed * factor;
			boolean knocksBack = ticks <= type.knockbackTicks && speed >= SpearType.KNOCKBACK_SPEED * factor;
			boolean damages = relativeSpeed >= SpearType.DAMAGE_SPEED * factor;
			if (dismounts || knocksBack || damages) {
				float damage = (float) baseDamage + MathHelper.floor_double(relativeSpeed * type.damageMultiplier);
				hit |= stab(attacker, target, stack, damage, damages, knocksBack, dismounts);
			}
		}
		if (hit) {
			if (attacker instanceof EntityPlayer player && state.countStabbedMobs() >= KEBAB_MOBS) {
				OverworldAdvancement.SPEAR_MANY_MOBS.award(player);
			}
			((WorldServer) attacker.worldObj).getEntityTracker().func_151248_b/*sendToTrackingAndSelf*/(attacker, EtFuturum.networkWrapper.getPacketFrom(new SpearHitMessage(attacker.getEntityId())));
		}
		if (attacker instanceof EntityPlayer player) {
			removeIfBroken(player, stack);
		}
	}

	private static void removeIfBroken(EntityPlayer player, ItemStack stack) {
		if (!player.worldObj.isRemote && stack.stackSize <= 0 && player.getHeldItem() == stack) {
			player.clearItemInUse();
			player.destroyCurrentEquippedItem();
		}
	}

	private static Entity getRoot(Entity entity) {
		while (entity.ridingEntity != null) {
			entity = entity.ridingEntity;
		}
		return entity;
	}

	/**
	 * @return Blocks per tick
	 */
	private static Vec3 getMotion(Entity entity) {
		Entity root = getRoot(entity);
		if (root instanceof EntityPlayer player) {
			//The server only knows where they have been
			return SpearState.get(player).getMotion();
		}
		return Vec3.createVectorHelper(root.posX - root.prevPosX, root.posY - root.prevPosY, root.posZ - root.prevPosZ);
	}

	private static Vec3 getLook(EntityLivingBase entity) {
		float yaw = (float) Math.toRadians(entity instanceof EntityPlayer ? entity.rotationYaw : entity.rotationYawHead);
		float pitch = (float) Math.toRadians(entity.rotationPitch);
		return Vec3.createVectorHelper(-MathHelper.sin(yaw) * MathHelper.cos(pitch), -MathHelper.sin(pitch), MathHelper.cos(yaw) * MathHelper.cos(pitch));
	}

	private static Vec3 along(Vec3 start, Vec3 look, double distance) {
		return start.addVector(look.xCoord * distance, look.yCoord * distance, look.zCoord * distance);
	}

	/**
	 * @param motion Fast attackers reach further
	 */
	@SuppressWarnings("unchecked")
	private static List<Entity> findTargets(EntityLivingBase attacker, Vec3 motion) {
		World world = attacker.worldObj;
		double minReach = MIN_REACH;
		double maxReach = MAX_REACH;
		if (!(attacker instanceof EntityPlayer player)) {
			minReach *= MOB_REACH;
			maxReach *= MOB_REACH;
		} else if (player.capabilities.isCreativeMode) {
			minReach = 0;
			maxReach = MAX_CREATIVE_REACH;
		}
		Vec3 look = getLook(attacker);
		Vec3 eyes = Vec3.createVectorHelper(attacker.posX, attacker.posY + attacker.getEyeHeight(), attacker.posZ);
		Vec3 from = along(eyes, look, minReach);
		Vec3 to = along(eyes, look, maxReach + Math.max(0, look.dotProduct(motion)));
		List<Entity> targets = new ArrayList<>();
		//It changes the first vector
		MovingObjectPosition block = world.func_147447_a/*rayTraceBlocks*/(eyes.addVector(0, 0, 0), to.addVector(0, 0, 0), false, true, false);
		if (block != null) {
			to = block.hitVec;
			if (eyes.squareDistanceTo(to) < eyes.squareDistanceTo(from)) {
				return targets;
			}
		}
		AxisAlignedBB area = AxisAlignedBB.getBoundingBox(Math.min(from.xCoord, to.xCoord), Math.min(from.yCoord, to.yCoord), Math.min(from.zCoord, to.zCoord),
				Math.max(from.xCoord, to.xCoord), Math.max(from.yCoord, to.yCoord), Math.max(from.zCoord, to.zCoord)).expand(1, 1, 1);
		Entity root = getRoot(attacker);
		for (Entity target : (List<Entity>) world.getEntitiesWithinAABBExcludingEntity(attacker, area)) {
			if (!target.canBeCollidedWith() || !target.isEntityAlive() || getRoot(target) == root || target instanceof EntityPlayer other && !canHurt(attacker, other)) {
				continue;
			}
			float margin = EntityReach.getBorder(target.getCollisionBorderSize()) + HITBOX_MARGIN;
			AxisAlignedBB box = target.boundingBox.expand(margin, margin, margin);
			if (box.isVecInside(from) || box.calculateIntercept(from, to) != null) {
				targets.add(target);
			}
		}
		return targets;
	}

	private static boolean canHurt(EntityLivingBase attacker, EntityPlayer target) {
		return !target.capabilities.disableDamage && !SpectatorMode.isSpectator(target) && (!(attacker instanceof EntityPlayer player) || player.canAttackPlayer(target));
	}

	/**
	 * @return If anything happened to the target
	 */
	private static boolean stab(EntityLivingBase attacker, Entity target, ItemStack stack, float damage, boolean damages, boolean knocksBack, boolean dismounts) {
		EntityPlayer player = attacker instanceof EntityPlayer user ? user : null;
		if (stack.stackSize <= 0 || !target.canAttackWithItem() || player != null && MinecraftForge.EVENT_BUS.post(new AttackEntityEvent(player, target))) {
			return false;
		}
		EntityLivingBase living = target instanceof EntityLivingBase entity ? entity : null;
		float bonus = living == null ? 0 : EnchantmentHelper.getEnchantmentModifierLiving(attacker, living);
		float health = living == null ? 0 : living.getHealth();
		double motionX = target.motionX;
		double motionY = target.motionY;
		double motionZ = target.motionZ;
		boolean hurt = false;
		if (damages) {
			int fire = EnchantmentHelper.getFireAspectModifier(attacker);
			//So that what it drops is cooked
			boolean ignites = living != null && fire > 0 && !target.isBurning();
			if (ignites) {
				target.setFire(1);
			}
			hurt = target.attackEntityFrom(player == null ? DamageSource.causeMobDamage(attacker) : DamageSource.causePlayerDamage(player), damage + bonus);
			if (hurt && fire > 0) {
				target.setFire(fire * 4);
			} else if (ignites) {
				target.extinguish();
			}
			//Being hurt pushes back in this version, but slow spears should not
			target.motionX = motionX;
			target.motionY = motionY;
			target.motionZ = motionZ;
		}
		if (knocksBack) {
			knockBack(attacker, target, living);
		}
		boolean dismounted = dismounts && target.isRiding();
		if (dismounted) {
			target.mountEntity(null);
		}
		if (!hurt && !knocksBack && !dismounted) {
			return false;
		}
		attacker.setLastAttacker(target);
		if (living != null) {
			if (player == null) {
				stack.getItem().hitEntity(stack, living, attacker);
			} else {
				stack.hitEntity(living, player);
			}
			if (hurt) {
				EnchantmentHelper.func_151384_a/*applyThornEnchantments*/(living, attacker);
			}
		}
		if (hurt) {
			EnchantmentHelper.func_151385_b/*applyArthropodEnchantments*/(attacker, target);
		}
		if (player != null) {
			if (bonus > 0) {
				player.onEnchantmentCritical(target);
			}
			if (living != null) {
				player.addStat(StatList.damageDealtStat, Math.round((health - living.getHealth()) * 10));
			}
			player.addExhaustion(EXHAUSTION);
		}
		return true;
	}

	private static void knockBack(EntityLivingBase attacker, Entity target, EntityLivingBase living) {
		if (living != null) {
			living.knockBack(attacker, 0, attacker.posX - target.posX, attacker.posZ - target.posZ);
		}
		int level = living == null ? 0 : EnchantmentHelper.getKnockbackModifier(attacker, living);
		if (level > 0) {
			ExtraKnockback.push(attacker, target, level * KNOCKBACK_PER_LEVEL);
		}
		target.velocityChanged = true;
	}
}
