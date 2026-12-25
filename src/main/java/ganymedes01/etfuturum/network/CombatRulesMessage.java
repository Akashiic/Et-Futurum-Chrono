package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;

/**
 * What the server has decided about fights.
 */
public class CombatRulesMessage implements IMessage {

	public boolean attackCooldown;
	public boolean modernWeaponDamage;

	public CombatRulesMessage() {
	}

	public CombatRulesMessage(boolean attackCooldown, boolean modernWeaponDamage) {
		this.attackCooldown = attackCooldown;
		this.modernWeaponDamage = modernWeaponDamage;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		attackCooldown = buf.readBoolean();
		modernWeaponDamage = buf.readBoolean();
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeBoolean(attackCooldown);
		buf.writeBoolean(modernWeaponDamage);
	}
}
