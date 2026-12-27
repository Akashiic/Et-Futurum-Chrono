package ganymedes01.etfuturum.mixinplugin;

import com.gtnewhorizon.gtnhmixins.ILateMixinLoader;
import com.gtnewhorizon.gtnhmixins.LateMixin;
import ganymedes01.etfuturum.Tags;
import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;
import ganymedes01.etfuturum.configuration.configs.ConfigMixins;
import ganymedes01.etfuturum.configuration.configs.ConfigModCompat;
import org.spongepowered.asm.mixin.MixinEnvironment;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static ganymedes01.etfuturum.lib.Reference.MOD_ID;

@LateMixin
public class EtFuturumLateMixins implements ILateMixinLoader {
	@Override
	public String getMixinConfig() {
		return "mixins." + MOD_ID + ".late.json";
	}

	@Override
	public List<String> getMixins(Set<String> loadedMods) {
		List<String> mixins = new ArrayList<>();

		if (ConfigMixins.enableSpectatorMode) {
			if (loadedMods.contains("IronChest")) {
				mixins.add("spectator.MixinContainerIronChest");
			}
			if (loadedMods.contains("appliedenergistics2")) {
				mixins.add("spectator.MixinPacketInventoryAction");
			}
			if (loadedMods.contains("TConstruct")) {
				mixins.add("spectator.MixinArmorProxyClientTConstruct");
			}
			if (loadedMods.contains("Thaumcraft")) {
				mixins.add("spectator.MixinItemHoverHarnessThaumcraft");
			}
		}

		boolean removeChromatiCraftEnd = ConfigModCompat.removeChromatiCraftEnd && loadedMods.contains("ChromatiCraft");
		if (removeChromatiCraftEnd) {
			mixins.add("end.MixinEndOverhaulManager");
		}

		if (MixinEnvironment.getCurrentEnvironment().getSide() == MixinEnvironment.Side.CLIENT) {
			if (removeChromatiCraftEnd) {
				mixins.add("end.client.MixinEndOverhaulManager_Sky");
			}
			if (loadedMods.contains("aether_legacy")) {
				//The Aether works together with the second hand of Battlegear, for that it needs its own renderer
				if (ConfigModCompat.replaceAetherHand && !loadedMods.contains("battlegear2")) {
					mixins.add("hand.client.MixinAetherEntityRenderer");
					mixins.add("hand.client.MixinAetherItemRenderer");
				} else if (ConfigMechanics.enableOffhand) {
					mixins.add("offhand.client.MixinAetherItemRenderer");
				}
			}
			if (ConfigMechanics.enableOffhand && loadedMods.contains("inventorytweaks")) {
				mixins.add("offhand.client.MixinInvTweaksContainerManager");
			}
		}

		return mixins;
	}
}
