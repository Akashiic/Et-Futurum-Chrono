package ganymedes01.etfuturum.client.skins;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.client.model.ModelPlayer;
import ganymedes01.etfuturum.client.options.ModernOption;
import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;
import ganymedes01.etfuturum.core.utils.SkinOptions;
import ganymedes01.etfuturum.network.SkinOptionsMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.common.MinecraftForge;

/**
 * Hides the layers that players don't want to be seen, and tells the server about the choice of this one.
 */
public final class ClientSkinOptions {

	/** What the server knows, and the connection that it was told with */
	private int sentOptions;
	private NetHandlerPlayClient connection;

	private ClientSkinOptions() {
	}

	public static void register() {
		ClientSkinOptions options = new ClientSkinOptions();
		FMLCommonHandler.instance().bus().register(options);
		MinecraftForge.EVENT_BUS.register(options);
	}

	private static int getOwn() {
		return (ModernOption.MAIN_HAND.isOn() ? 0 : SkinOptions.LEFT_HANDED)
				| getHidden(ModernOption.JACKET, SkinOptions.NO_JACKET)
				| getHidden(ModernOption.LEFT_SLEEVE, SkinOptions.NO_LEFT_SLEEVE)
				| getHidden(ModernOption.RIGHT_SLEEVE, SkinOptions.NO_RIGHT_SLEEVE)
				| getHidden(ModernOption.LEFT_PANTS, SkinOptions.NO_LEFT_PANTS)
				| getHidden(ModernOption.RIGHT_PANTS, SkinOptions.NO_RIGHT_PANTS)
				| getHidden(ModernOption.HAT, SkinOptions.NO_HAT);
	}

	private static int getHidden(ModernOption option, int flag) {
		return option.isOn() ? 0 : flag;
	}

	/**
	 * The server doesn't tell players about themselves after they have changed the dimension.
	 */
	private static int get(EntityPlayer player) {
		return player == Minecraft.getMinecraft().thePlayer ? getOwn() : SkinOptions.get(player);
	}

	/**
	 * Both hands are needed for that, because it exchanges them.
	 */
	public static boolean isLeftHanded(EntityPlayer player) {
		return ConfigMechanics.enableOffhand && (get(player) & SkinOptions.LEFT_HANDED) != 0;
	}

	@SubscribeEvent
	public void onClientTick(TickEvent.ClientTickEvent event) {
		EntityClientPlayerMP player = Minecraft.getMinecraft().thePlayer;
		if (event.phase == TickEvent.Phase.START || player == null) {
			return;
		}
		if (player.sendQueue != connection) {
			connection = player.sendQueue;
			sentOptions = 0;
		}
		int options = getOwn();
		if (options != sentOptions) {
			sentOptions = options;
			EtFuturum.networkWrapper.sendToServer(new SkinOptionsMessage(options));
		}
	}

	@SubscribeEvent
	public void onRenderPlayer(RenderPlayerEvent.Pre event) {
		hideLayers(event.renderer.modelBipedMain, event.entityPlayer);
	}

	public static void hideLayers(ModelBiped model, EntityPlayer player) {
		int options = get(player);
		model.bipedHeadwear.isHidden = (options & SkinOptions.NO_HAT) != 0;
		if (model instanceof ModelPlayer modern) {
			modern.bipedBodyWear.isHidden = (options & SkinOptions.NO_JACKET) != 0;
			modern.bipedLeftArmwear.isHidden = (options & SkinOptions.NO_LEFT_SLEEVE) != 0;
			modern.bipedRightArmwear.isHidden = (options & SkinOptions.NO_RIGHT_SLEEVE) != 0;
			modern.bipedLeftLegwear.isHidden = (options & SkinOptions.NO_LEFT_PANTS) != 0;
			modern.bipedRightLegwear.isHidden = (options & SkinOptions.NO_RIGHT_PANTS) != 0;
		}
	}
}
