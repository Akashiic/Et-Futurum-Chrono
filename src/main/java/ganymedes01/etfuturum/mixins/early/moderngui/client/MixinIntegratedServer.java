package ganymedes01.etfuturum.mixins.early.moderngui.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.gui.worlds.LanServer;
import io.netty.channel.ChannelFuture;
import net.minecraft.client.multiplayer.ThreadLanServerPing;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.world.WorldSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.File;
import java.net.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

/** After BugTorch, whose fixed LAN port replaces the whole method that opens the world. */
@Mixin(value = IntegratedServer.class, priority = 1100)
public abstract class MixinIntegratedServer extends MinecraftServer implements LanServer {

	@Shadow
	private boolean isPublic;
	@Shadow
	private ThreadLanServerPing lanServerPing;

	@Unique
	private final Queue<Runnable> etfuturum$tasks = new ConcurrentLinkedQueue<>();
	/** 0 lets the game choose it */
	@Unique
	private int etfuturum$chosenPort;
	@Unique
	private int etfuturum$port;
	@Unique
	private ChannelFuture etfuturum$endpoint;
	@Unique
	private boolean etfuturum$canGuestsUseCommands;
	@Unique
	private boolean etfuturum$isGameModeForced = true;

	private MixinIntegratedServer(File anvilFile, Proxy proxy) {
		super(anvilFile, proxy);
	}

	@Shadow
	public abstract String shareToLAN(WorldSettings.GameType type, boolean allowCheats);

	@WrapOperation(method = "shareToLAN", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/HttpUtil;func_76181_a()I"), require = 0)
	private int choosePort(Operation<Integer> original) {
		return etfuturum$chosenPort > 0 ? etfuturum$chosenPort : original.call();
	}

	/**
	 * Also for the command that does it.
	 */
	@Inject(method = "shareToLAN", at = @At("RETURN"))
	private void rememberEndpoint(WorldSettings.GameType type, boolean allowCheats, CallbackInfoReturnable<String> cir) {
		if (cir.getReturnValue() != null) {
			List<ChannelFuture> endpoints = ((NetworkSystemAccessor) func_147137_ag/*getNetworkSystem*/()).getEndpoints();
			etfuturum$endpoint = endpoints.get(endpoints.size() - 1);
			etfuturum$port = Integer.parseInt(cir.getReturnValue());
			etfuturum$canGuestsUseCommands = allowCheats;
		}
	}

	@Inject(method = "tick", at = @At("HEAD"))
	private void runTasks(CallbackInfo ci) {
		Runnable task;
		while ((task = etfuturum$tasks.poll()) != null) {
			task.run();
		}
	}

	@Override
	public void etfuturum$schedule(Runnable task) {
		etfuturum$tasks.add(task);
	}

	@Override
	public boolean etfuturum$openToLan(int port) {
		etfuturum$chosenPort = port;
		String opened = shareToLAN(worldServers[0].getWorldInfo().getGameType(), etfuturum$canGuestsUseCommands);
		etfuturum$chosenPort = 0;
		if (opened == null) {
			return false;
		}
		etfuturum$setGuestRules(etfuturum$canGuestsUseCommands, etfuturum$isGameModeForced);
		return true;
	}

	@Override
	@SuppressWarnings("unchecked")
	public void etfuturum$closeLan() {
		if (etfuturum$endpoint != null) {
			etfuturum$endpoint.channel().close();
			((NetworkSystemAccessor) func_147137_ag/*getNetworkSystem*/()).getEndpoints().remove(etfuturum$endpoint);
			etfuturum$endpoint = null;
		}
		if (lanServerPing != null) {
			lanServerPing.interrupt();
			lanServerPing = null;
		}
		isPublic = false;
		for (EntityPlayerMP player : new ArrayList<EntityPlayerMP>(getConfigurationManager().playerEntityList)) {
			if (!player.getCommandSenderName().equalsIgnoreCase(getServerOwner())) {
				player.playerNetServerHandler.kickPlayerFromServer("Server closed");
			}
		}
	}

	@Override
	public int etfuturum$getLanPort() {
		return etfuturum$port;
	}

	@Override
	public boolean etfuturum$canGuestsUseCommands() {
		return etfuturum$canGuestsUseCommands;
	}

	@Override
	public boolean etfuturum$isGameModeForced() {
		return etfuturum$isGameModeForced;
	}

	@Override
	public void etfuturum$setGuestRules(boolean canUseCommands, boolean isGameModeForced) {
		etfuturum$canGuestsUseCommands = canUseCommands;
		etfuturum$isGameModeForced = isGameModeForced;
		getConfigurationManager().setCommandsAllowedForAll(canUseCommands);
		getConfigurationManager().func_152604_a/*setGameType*/(isGameModeForced ? worldServers[0].getWorldInfo().getGameType() : null);
	}
}
