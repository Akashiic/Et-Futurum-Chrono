package ganymedes01.etfuturum.client.offhand;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.ReflectionHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.core.utils.Logger;
import net.minecraft.client.Minecraft;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Inventory Tweaks fills the selected slot again when it gets empty. That would take a new stack out of the inventory whenever the item in it
 * goes to the off hand, so for a moment after the key was pressed it is told that the slot has always been like that.
 */
@SideOnly(Side.CLIENT)
public final class OffhandRefill {

	public static final OffhandRefill INSTANCE = new OffhandRefill();

	/** Enough for the answer of a server that is far away. */
	private static final int PAUSE_TICKS = 40;

	private Method getTweaks;
	private Field storedId;
	private Field storedDamage;
	private int pausedTicks;

	private OffhandRefill() {
	}

	/**
	 * @return If it is an Inventory Tweaks that can be told so
	 */
	public boolean find() {
		try {
			Class<?> tweaksClass = Class.forName("invtweaks.InvTweaks");
			getTweaks = tweaksClass.getMethod("getInstance");
			storedId = ReflectionHelper.findField(tweaksClass, "storedStackId");
			storedDamage = ReflectionHelper.findField(tweaksClass, "storedStackDamage");
			return true;
		} catch (ReflectiveOperationException | RuntimeException e) {
			Logger.warn("Inventory Tweaks may fill the selected slot again after the hands were swapped: " + e);
			return false;
		}
	}

	void pause() {
		pausedTicks = PAUSE_TICKS;
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public void onTick(TickEvent.ClientTickEvent event) {
		Minecraft mc = Minecraft.getMinecraft();
		if (event.phase != TickEvent.Phase.START || pausedTicks <= 0 || mc.thePlayer == null) {
			return;
		}
		pausedTicks--;
		ItemStack held = mc.thePlayer.inventory.getCurrentItem();
		try {
			//It doesn't exist yet when the mods are loaded
			Object tweaks = getTweaks.invoke(null);
			if (tweaks == null) {
				return;
			}
			storedId.set(tweaks, held == null ? null : Item.itemRegistry.getNameForObject(held.getItem()));
			storedDamage.setInt(tweaks, held == null ? 0 : held.getItemDamage());
		} catch (ReflectiveOperationException | RuntimeException e) {
			pausedTicks = 0;
		}
	}
}
