package ganymedes01.etfuturum.client.combat;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent;
import ganymedes01.etfuturum.combat.AttackCooldown;
import ganymedes01.etfuturum.combat.WeaponDamage;
import net.minecraft.client.Minecraft;

/**
 * The client does what the server says about fights, and what this version does until then.
 */
public final class CombatRules {

	public static final CombatRules INSTANCE = new CombatRules();

	private CombatRules() {
	}

	@SubscribeEvent
	public void onConnect(FMLNetworkEvent.ClientConnectedToServerEvent event) {
		set(false, false);
	}

	/**
	 * Can be called from the network thread.
	 */
	public static void set(boolean attackCooldown, boolean modernWeaponDamage) {
		Minecraft.getMinecraft().func_152344_a/*addScheduledTask*/(() -> {
			AttackCooldown.setEnabledOnClient(attackCooldown);
			//In single player, the server has the same items
			if (!Minecraft.getMinecraft().isIntegratedServerRunning()) {
				WeaponDamage.apply(modernWeaponDamage);
			}
		});
	}
}
