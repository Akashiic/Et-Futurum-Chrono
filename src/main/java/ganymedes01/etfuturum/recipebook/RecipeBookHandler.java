package ganymedes01.etfuturum.recipebook;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.network.GhostRecipeMessage;
import ganymedes01.etfuturum.network.RecipeBookSyncMessage;
import ganymedes01.etfuturum.storage.EtFuturumPlayer;
import gnu.trove.list.array.TIntArrayList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * The side of the recipe book that is on the server.
 */
public final class RecipeBookHandler {

	public static final RecipeBookHandler INSTANCE = new RecipeBookHandler();

	private static final int TICKS_BETWEEN_CHECKS = 5;

	/** What the clients ask for arrives on another thread. */
	private final Queue<Runnable> pending = new ConcurrentLinkedQueue<>();

	private int ticks;

	private RecipeBookHandler() {
	}

	@SubscribeEvent
	public void onLogin(PlayerLoggedInEvent event) {
		if (event.player instanceof EntityPlayerMP) {
			RecipeBook.get();
			PlayerRecipeBook book = getBook(event.player);
			findNewItems(event.player, book);
			EtFuturum.networkWrapper.sendTo(new RecipeBookSyncMessage(book.items.toArray(), book.settings, ConfigFunctions.recipeBookShowsEverything), (EntityPlayerMP) event.player);
		}
	}

	private static PlayerRecipeBook getBook(EntityPlayer player) {
		return EtFuturumPlayer.get(player).getRecipeBook();
	}

	private static void sendNewItems() {
		for (Object object : MinecraftServer.getServer().getConfigurationManager().playerEntityList) {
			EntityPlayerMP player = (EntityPlayerMP) object;
			TIntArrayList items = findNewItems(player, getBook(player));
			if (items != null) {
				EtFuturum.networkWrapper.sendTo(new RecipeBookSyncMessage(items.toArray()), player);
			}
		}
	}

	private static TIntArrayList findNewItems(EntityPlayer player, PlayerRecipeBook book) {
		TIntArrayList found = null;
		for (int i = -1; i < player.inventory.getSizeInventory(); i++) {
			ItemStack stack = i < 0 ? player.inventory.getItemStack() : player.inventory.getStackInSlot(i);
			if (stack != null && stack.getItem() != null && book.items.add(ItemKeys.get(stack))) {
				if (found == null) {
					found = new TIntArrayList();
				}
				found.add(ItemKeys.get(stack));
			}
		}
		return found;
	}

	@SubscribeEvent
	public void onServerTick(TickEvent.ServerTickEvent event) {
		if (event.phase == TickEvent.Phase.START) {
			Runnable action;
			while ((action = pending.poll()) != null) {
				action.run();
			}
		} else if (++ticks % TICKS_BETWEEN_CHECKS == 0) {
			sendNewItems();
		}
	}

	public void setSettings(EntityPlayerMP player, int settings) {
		pending.add(() -> getBook(player).settings = settings);
	}

	public void place(EntityPlayerMP player, int windowId, long id, boolean all) {
		pending.add(() -> {
			RecipeGrid grid = player.openContainer.windowId == windowId ? RecipeGrid.of(player.openContainer) : null;
			BookRecipe recipe = RecipeBook.get().getRecipe(id);
			if (grid == null || recipe == null || player.isDead || !grid.fits(recipe)
					|| !ConfigFunctions.recipeBookShowsEverything && !getBook(player).items.unlocks(recipe)) {
				return;
			}
			if (!RecipePlacer.place(player, grid, recipe, all)) {
				EtFuturum.networkWrapper.sendTo(new GhostRecipeMessage(windowId, id), player);
			}
			player.inventory.markDirty();
			player.openContainer.detectAndSendChanges();
		});
	}
}
