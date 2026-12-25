package ganymedes01.etfuturum.combat;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;
import ganymedes01.etfuturum.configuration.configs.ConfigSounds;
import ganymedes01.etfuturum.core.handlers.SweepAttackHandler;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.network.CombatRulesMessage;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * Attacks that come before the last one has recharged are weaker. The server decides that and tells the clients when they join, because they
 * have to know if a hit ends their sprint and what to write in the tooltips of weapons.
 */
public final class AttackCooldown {

	public static final AttackCooldown INSTANCE = new AttackCooldown();

	private static volatile boolean enabledOnClient;

	private AttackCooldown() {
	}

	/**
	 * @param enabled What the server said
	 */
	public static void setEnabledOnClient(boolean enabled) {
		enabledOnClient = enabled;
	}

	public static boolean isEnabledOnClient() {
		return enabledOnClient;
	}

	/**
	 * @return Null if the attacks of this player don't have to recharge
	 */
	public static AttackCharge getCharge(EntityPlayer player) {
		return ConfigMechanics.enableAttackCooldown && (player.worldObj == null || !player.worldObj.isRemote || enabledOnClient) ? AttackCharge.get(player) : null;
	}

	public static void tick(EntityPlayer player) {
		AttackCharge charge = AttackCharge.get(player);
		if (charge != null) {
			ItemStack held = player.getCurrentEquippedItem();
			boolean hasVariants = held != null && held.getHasSubtypes() && !held.isItemStackDamageable();
			charge.tick(held == null ? null : held.getItem(), hasVariants ? held.getItemDamage() : 0);
		}
	}

	/**
	 * Players tick with every movement packet, so who sends more of them would recharge faster.
	 */
	@SubscribeEvent
	@SuppressWarnings("unchecked")
	public void onServerTick(TickEvent.ServerTickEvent event) {
		if (event.phase == TickEvent.Phase.END && ConfigMechanics.enableAttackCooldown) {
			for (EntityPlayerMP player : (List<EntityPlayerMP>) MinecraftServer.getServer().getConfigurationManager().playerEntityList) {
				tick(player);
			}
		}
	}

	@SubscribeEvent
	public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
		//Again, because in single player another server may have changed it before
		WeaponDamage.apply(ConfigMechanics.enableModernWeaponDamage);
		if (event.player instanceof EntityPlayerMP player && !(player instanceof FakePlayer)) {
			EtFuturum.networkWrapper.sendTo(new CombatRulesMessage(ConfigMechanics.enableAttackCooldown, ConfigMechanics.enableModernWeaponDamage), player);
		}
	}

	/**
	 * The damage that weapons of some mods do themselves is not known before.
	 */
	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public void onHurt(LivingHurtEvent event) {
		if (event.source.getEntity() instanceof EntityPlayerMP player && event.source.getSourceOfDamage() == player) {
			AttackCharge charge = getCharge(player);
			if (charge != null && charge.isItemAttacking()) {
				charge.setItemHit();
				event.ammount *= AttackCharge.getDamageFactor(charge.getAttackStrength());
			}
		}
	}

	/**
	 * Around the damage of a normal attack.
	 *
	 * @param damage Hurts the target, and is true if that did something
	 */
	public static boolean hit(EntityPlayer player, Entity target, AttackCharge charge, BooleanSupplier damage) {
		//Being hurt can change all of this
		boolean full = AttackCharge.isFull(charge.getAttackStrength());
		String sound = full ? "strong" : "weak";
		if (full && player.isSprinting()) {
			playSound(player, "knockback");
		} else if (full && isCritical(player, target)) {
			sound = "crit";
		}
		if (!damage.getAsBoolean()) {
			playSound(player, "nodamage");
			return false;
		}
		//That one has its own
		if (!SweepAttackHandler.INSTANCE.willSweep(player, target)) {
			playSound(player, sound);
		}
		return true;
	}

	/**
	 * After an attack for which the item may have done the damage itself.
	 */
	public static void afterItemAttack(EntityPlayer player, AttackCharge charge) {
		if (charge.hasItemHit()) {
			playSound(player, AttackCharge.isFull(charge.getAttackStrength()) ? "strong" : "weak");
		}
	}

	private static boolean isCritical(EntityPlayer player, Entity target) {
		return player.fallDistance > 0 && !player.onGround && !player.isOnLadder() && !player.isInWater() && !player.isPotionActive(Potion.blindness) && player.ridingEntity == null
				&& target instanceof EntityLivingBase;
	}

	private static void playSound(EntityPlayer player, String sound) {
		if (ConfigSounds.combatSounds) {
			player.worldObj.playSoundEffect(player.posX, player.posY, player.posZ, Reference.MCAssetVer + ":entity.player.attack." + sound, 1, 1);
		}
	}
}
