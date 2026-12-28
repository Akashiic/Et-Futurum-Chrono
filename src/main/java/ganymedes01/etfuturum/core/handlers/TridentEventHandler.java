package ganymedes01.etfuturum.core.handlers;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.combat.AttackCharge;
import ganymedes01.etfuturum.combat.AttackCooldown;
import ganymedes01.etfuturum.entities.EntityAbstractNautilus;
import ganymedes01.etfuturum.entities.EntityAxolotl;
import ganymedes01.etfuturum.entities.EntityDolphin;
import ganymedes01.etfuturum.entities.EntityFish;
import ganymedes01.etfuturum.entities.EntityGlowSquid;
import ganymedes01.etfuturum.entities.EntityGuardian;
import ganymedes01.etfuturum.entities.EntityTurtle;
import ganymedes01.etfuturum.items.ItemTrident;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.network.SpinAttackMessage;
import ganymedes01.etfuturum.storage.EtFuturumPlayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import java.util.List;

/**
 * What Riptide and Impaling do.
 */
public final class TridentEventHandler {

	public static final TridentEventHandler INSTANCE = new TridentEventHandler();

	private static final int SPIN_TICKS = 20;
	private static final double JUMP = 1.1999999D;

	private TridentEventHandler() {
	}

	public static boolean isAquatic(EntityLivingBase entity) {
		return entity instanceof EntityWaterMob || entity instanceof EntityFish || entity instanceof EntityGlowSquid || entity instanceof EntityAxolotl || entity instanceof EntityDolphin
				|| entity instanceof EntityGuardian || entity instanceof EntityAbstractNautilus || entity instanceof EntityTurtle;
	}

	/**
	 * Thrown ones get it from the trident itself.
	 */
	@SubscribeEvent
	public void onHurt(LivingHurtEvent event) {
		if (event.source.getSourceOfDamage() instanceof EntityLivingBase attacker && attacker == event.source.getEntity()) {
			ItemStack held = attacker.getHeldItem();
			if (held != null && held.getItem() instanceof ItemTrident) {
				AttackCharge charge = attacker instanceof EntityPlayer player ? AttackCooldown.getCharge(player) : null;
				event.ammount += ItemTrident.getImpalingDamage(held, event.entityLiving) * (charge == null ? 1 : charge.getAttackStrength());
			}
		}
	}

	/**
	 * Throws the player forwards. Runs on both sides, the client decides about the movement.
	 */
	public void startSpinAttack(EntityPlayer player, int level) {
		if (player.worldObj.isRemote) {
			float yaw = (float) Math.toRadians(player.rotationYaw);
			float pitch = (float) Math.toRadians(player.rotationPitch);
			float speed = 1.5F + 0.75F * (level - 1);
			player.addVelocity(-MathHelper.sin(yaw) * MathHelper.cos(pitch) * speed, -MathHelper.sin(pitch) * speed, MathHelper.cos(yaw) * MathHelper.cos(pitch) * speed);
			if (player.onGround) {
				player.moveEntity(0, JUMP, 0);
			}
		} else {
			player.worldObj.playSoundAtEntity(player, Reference.MCAssetVer + ":item.trident.riptide_" + MathHelper.clamp_int(level, 1, 3), 1, 1);
			send(player, SPIN_TICKS, false);
		}
		EtFuturumPlayer.get(player).startSpinAttack(player, SPIN_TICKS);
	}

	private static void send(EntityPlayer player, int ticks, boolean hit) {
		((WorldServer) player.worldObj).getEntityTracker().func_151248_b/*sendToTrackersAndSelf*/(player, EtFuturum.networkWrapper.getPacketFrom(new SpinAttackMessage(player.getEntityId(), ticks, hit)));
	}

	@SubscribeEvent
	public void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase != TickEvent.Phase.END) {
			return;
		}
		EntityPlayer player = event.player;
		EtFuturumPlayer data = EtFuturumPlayer.get(player);
		if (!data.isSpinAttacking()) {
			return;
		}
		AxisAlignedBB path = data.updateSpinAttack(player);
		if (player.worldObj.isRemote) {
			if (player.isCollidedHorizontally) {
				data.stopSpinAttack();
			}
			return;
		}
		Entity target = findTarget(player, path);
		if (target != null) {
			player.attackTargetEntityWithCurrentItem(target);
			data.stopSpinAttack();
			send(player, 0, true);
		} else if (player.isCollidedHorizontally) {
			data.stopSpinAttack();
			send(player, 0, false);
		}
	}

	@SuppressWarnings("unchecked")
	private static Entity findTarget(EntityPlayer player, AxisAlignedBB path) {
		for (Entity entity : (List<Entity>) player.worldObj.getEntitiesWithinAABBExcludingEntity(player, path)) {
			if (entity instanceof EntityLivingBase && entity.isEntityAlive()) {
				return entity;
			}
		}
		return null;
	}
}
