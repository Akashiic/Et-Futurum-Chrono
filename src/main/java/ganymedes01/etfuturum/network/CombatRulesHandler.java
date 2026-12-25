package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.combat.CombatRules;

public class CombatRulesHandler implements IMessageHandler<CombatRulesMessage, IMessage> {

	@Override
	public IMessage onMessage(CombatRulesMessage message, MessageContext ctx) {
		handleMessage(message);
		return null;
	}

	@SideOnly(Side.CLIENT)
	private void handleMessage(CombatRulesMessage message) {
		CombatRules.set(message.attackCooldown, message.modernWeaponDamage);
	}
}
