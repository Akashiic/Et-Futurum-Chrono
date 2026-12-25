package ganymedes01.etfuturum.combat;

import net.minecraft.entity.player.EntityPlayer;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * How far the attack of a player has recharged. It counts the ticks since the last attack, miss or change of the held item, and the attack
 * speed says how many of them are needed, see {@link AttackSpeeds}.
 */
public final class AttackCharge {

	/** Implemented by all players. */
	public interface Holder {

		AttackCharge etfu$getAttackCharge();
	}

	/** For how many ticks after the arm was swung the attack may still arrive, they are sent together. */
	private static final int SWING_WINDOW = 2;
	private static final int NONE = -1;
	private static final float FULL = 0.9F;

	/** An attack can cause another one. */
	private final Deque<Attack> attacks = new ArrayDeque<>();
	private int ticks;
	private boolean ticked;
	private Object item;
	private int variant;
	private int ticksBeforeSwing = NONE;

	/**
	 * @return Null if attacks don't recharge in this game
	 */
	public static AttackCharge get(EntityPlayer player) {
		return player instanceof Holder holder ? holder.etfu$getAttackCharge() : null;
	}

	/**
	 * @return Ticks until an attack is recharged
	 */
	public static float getDelay(double attackSpeed) {
		return (float) (20 / attackSpeed);
	}

	/**
	 * @return The part of the damage of the weapon that is left. Enchantments use the strength itself.
	 */
	public static float getDamageFactor(float strength) {
		return 0.2F + strength * strength * 0.8F;
	}

	/**
	 * @return If the attack can be critical, sweep, or knock back because of sprinting
	 */
	public static boolean isFull(float strength) {
		return strength > FULL;
	}

	/**
	 * Has to be called once in every tick.
	 *
	 * @param held        Null if the hand is empty. Another one starts from zero.
	 * @param heldVariant Metadata of the item, if that makes it another item in newer versions
	 */
	public void tick(Object held, int heldVariant) {
		ticked = true;
		attacks.clear();
		ticks++;
		if (held != item || heldVariant != variant) {
			item = held;
			variant = heldVariant;
			reset();
		}
	}

	public void reset() {
		ticks = 0;
		ticksBeforeSwing = NONE;
	}

	public float getStrength(float partialTicks, float delay) {
		return getStrength(ticks, partialTicks, delay);
	}

	private static float getStrength(int ticks, float partialTicks, float delay) {
		return Math.max(0, Math.min(1, (ticks + partialTicks) / delay));
	}

	/**
	 * Swinging the arm starts from zero. The client of this version sends that before the attack that belongs to it and not after it like newer
	 * ones, so the attack has to know what was there before.
	 */
	public void swing() {
		int before = ticks;
		reset();
		ticksBeforeSwing = before;
	}

	/**
	 * Until {@link #endAttack()}, the attack has the strength of this moment.
	 */
	public void beginAttack(float delay, boolean restart) {
		//Fake players of machines never tick, they have nothing to wait for
		float strength = 1;
		if (ticked) {
			strength = getStrength(ticksBeforeSwing != NONE && ticks <= SWING_WINDOW ? ticksBeforeSwing + ticks : ticks, 0.5F, delay);
		}
		attacks.push(new Attack(strength));
		if (restart) {
			reset();
		}
	}

	public void endAttack() {
		attacks.poll();
	}

	public boolean isAttacking() {
		return !attacks.isEmpty();
	}

	/**
	 * @return Strength of the current attack, 1 if there is none
	 */
	public float getAttackStrength() {
		Attack attack = attacks.peek();
		return attack == null ? 1 : attack.strength;
	}

	/**
	 * Weapons of some mods do the damage themselves when they are used to attack.
	 */
	public void setItemAttacking(boolean itemAttacking) {
		Attack attack = attacks.peek();
		if (attack != null) {
			attack.itemAttacking = itemAttacking;
		}
	}

	public boolean isItemAttacking() {
		Attack attack = attacks.peek();
		return attack != null && attack.itemAttacking;
	}

	public void setItemHit() {
		Attack attack = attacks.peek();
		if (attack != null) {
			attack.itemHit = true;
		}
	}

	public boolean hasItemHit() {
		Attack attack = attacks.peek();
		return attack != null && attack.itemHit;
	}

	private static final class Attack {

		private final float strength;
		private boolean itemAttacking;
		private boolean itemHit;

		private Attack(float strength) {
			this.strength = strength;
		}
	}
}
