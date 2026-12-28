package ganymedes01.etfuturum.advancement;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.api.event.DragonSummonedEvent;
import ganymedes01.etfuturum.api.event.EnterEndGatewayEvent;
import ganymedes01.etfuturum.potion.ModPotions;
import net.minecraft.entity.Entity;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Checks when players get the advancements of the End. The one for its cities comes from the mod that generates them, with
 * {@link ganymedes01.etfuturum.api.AdvancementAPI}.
 */
public class EndAdvancementHandler {

	public static final EndAdvancementHandler INSTANCE = new EndAdvancementHandler();

	private static final int END = 1;
	private static final int CHECK_INTERVAL = 20;
	private static final double LEVITATION_HEIGHT = 50;

	/** How high players were when they started to levitate */
	private final Map<EntityPlayer, Double> levitationStarts = new WeakHashMap<>();

	private EndAdvancementHandler() {
	}

	@SubscribeEvent
	public void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.side != Side.SERVER || event.phase != TickEvent.Phase.END || !(event.player instanceof EntityPlayerMP player)) {
			return;
		}
		checkLevitation(player);
		if ((player.ticksExisted + player.getEntityId()) % CHECK_INTERVAL == 0) {
			checkInventory(player);
		}
	}

	private void checkLevitation(EntityPlayerMP player) {
		if (ModPotions.levitation == null) {
			return;
		}
		if (!player.isPotionActive(ModPotions.levitation)) {
			if (!levitationStarts.isEmpty()) {
				levitationStarts.remove(player);
			}
			return;
		}
		Double start = levitationStarts.putIfAbsent(player, player.posY);
		if (start != null && Math.abs(player.posY - start) >= LEVITATION_HEIGHT) {
			EndAdvancement.LEVITATE.award(player);
		}
	}

	private static void checkInventory(EntityPlayerMP player) {
		boolean egg = EndAdvancement.DRAGON_EGG.isMissing(player);
		boolean breath = EndAdvancement.DRAGON_BREATH.isMissing(player) && ModItems.DRAGON_BREATH.isEnabled();
		boolean elytra = EndAdvancement.ELYTRA.isMissing(player) && ModItems.ELYTRA.isEnabled();
		if (!egg && !breath && !elytra) {
			return;
		}
		Item eggItem = Item.getItemFromBlock(Blocks.dragon_egg);
		for (int slot = 0; slot < player.inventory.getSizeInventory(); slot++) {
			ItemStack stack = player.inventory.getStackInSlot(slot);
			if (stack == null) {
				continue;
			}
			Item item = stack.getItem();
			if (egg && item == eggItem) {
				EndAdvancement.DRAGON_EGG.award(player);
			} else if (breath && item == ModItems.DRAGON_BREATH.get()) {
				EndAdvancement.DRAGON_BREATH.award(player);
			} else if (elytra && item == ModItems.ELYTRA.get()) {
				EndAdvancement.ELYTRA.award(player);
			}
		}
	}

	@SubscribeEvent
	public void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
		if (event.toDim == END) {
			EndAdvancement.ROOT.award(event.player);
		}
	}

	/**
	 * Whoever hurt it last gets it, also if something else was its end.
	 */
	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onDeath(LivingDeathEvent event) {
		if (!(event.entityLiving instanceof EntityDragon) || event.entityLiving.worldObj.isRemote) {
			return;
		}
		Entity killer = event.source.getEntity() instanceof EntityPlayer ? event.source.getEntity() : event.entityLiving.func_94060_bK/*getKillCredit*/();
		if (killer instanceof EntityPlayer) {
			EndAdvancement.KILL_DRAGON.award((EntityPlayer) killer);
		}
	}

	@SubscribeEvent
	public void onDragonSummoned(DragonSummonedEvent event) {
		event.players.forEach(EndAdvancement.RESPAWN_DRAGON::award);
	}

	@SubscribeEvent
	public void onEnterGateway(EnterEndGatewayEvent event) {
		EndAdvancement.ENTER_END_GATEWAY.award(event.player);
	}
}
