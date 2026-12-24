package ganymedes01.etfuturum.potion;

import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.configuration.configs.ConfigEnchantsPotions;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;
import ganymedes01.etfuturum.core.utils.Logger;
import ganymedes01.etfuturum.mixins.early.glowing.PotionAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.BaseAttributeMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.play.server.S1DPacketEntityEffect;
import net.minecraft.network.play.server.S1EPacketRemoveEntityEffect;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class ModPotions extends Potion {

	/** What was at our IDs before. */
	private static final Map<Integer, Potion> REPLACED = new HashMap<>();

	private final ResourceLocation icon;

	protected ModPotions(String name, int id, boolean isBad, int color) {
		super(prepare(id), isBad, color);
		icon = new ResourceLocation("textures/mob_effect/" + name + ".png");
	}

	public static Potion levitation;
	public static Potion conduitPower;
	public static Potion badOmen;
	public static Potion trialOmen;
	public static Potion slowFalling;
	public static Potion dolphinsGrace;
	public static Potion darkness;
	public static Potion breathOfTheNautilus;
	public static Potion glowing;
	public static Potion freezing;
	public static Potion infested;
	public static Potion oozing;
	public static Potion weaving;
	public static Potion windCharged;
	public static Potion luck;
	public static Potion unluck;
	public static Potion raidOmen;
	public static Potion heroOfTheVillage;

	public static void init() {
		if (ConfigEntities.enableShulker) {
			levitation = new PotionLevitation("levitation", ConfigEnchantsPotions.levitationID, true, ConfigEnchantsPotions.modernEffectColors ? 0xCEFFFF : 0xFFFFFF);
		}
		if (ConfigBlocksItems.enableConduit) {
			conduitPower = new PotionConduitPower("conduit_power", ConfigEnchantsPotions.conduitPowerID);
		}
		if (ConfigBlocksItems.enableTrialChamberBlocks || ConfigMechanics.enableRaids) {
			badOmen = new PotionOmen("bad_omen", "bad_omen", ConfigEnchantsPotions.badOmenID, 0x0B6138);
		}
		if (ConfigMechanics.enableRaids) {
			raidOmen = new PotionOmen("raid_omen", "raid_omen_icon", ConfigEnchantsPotions.raidOmenID, 0xDE4058);
			heroOfTheVillage = new PotionHeroOfTheVillage("hero_of_the_village", ConfigEnchantsPotions.heroOfTheVillageID);
		}
		if (ConfigBlocksItems.enableTrialChamberBlocks) {
			trialOmen = new PotionOmen("trial_omen", "trial_omen_icon", ConfigEnchantsPotions.trialOmenID, 0x16A6A6);
		}
		if (ConfigEntities.enablePhantoms) {
			slowFalling = new PotionSlowFalling("slow_falling", ConfigEnchantsPotions.slowFallingID);
		}
		if (ConfigEntities.enableDolphins) {
			dolphinsGrace = new PotionDolphinsGrace("dolphins_grace", ConfigEnchantsPotions.dolphinsGraceID);
		}
		if (ConfigEntities.enableWardens) {
			darkness = new PotionDarkness("darkness", ConfigEnchantsPotions.darknessID);
		}
		if (ConfigEntities.enableNautilus) {
			breathOfTheNautilus = new PotionBreathOfTheNautilus("breath_of_the_nautilus", ConfigEnchantsPotions.breathOfTheNautilusID);
		}
		if (ConfigBlocksItems.enableSpectralArrows) {
			glowing = new PotionGlowing("glowing", ConfigEnchantsPotions.glowingID);
		}
		if (ConfigEntities.enableFrostbites) {
			freezing = new PotionFreezing("freezing", ConfigEnchantsPotions.freezingID);
		}
		if (ConfigEnchantsPotions.enableTrialEffects) {
			infested = new PotionMarker("infested", ConfigEnchantsPotions.infestedID, true, 0x8C9B8C, false);
			oozing = new PotionMarker("oozing", ConfigEnchantsPotions.oozingID, true, 0x99FFA3, false);
			weaving = new PotionMarker("weaving", ConfigEnchantsPotions.weavingID, true, 0x78695A, true);
			windCharged = new PotionMarker("wind_charged", ConfigEnchantsPotions.windChargedID, true, 0xBDC9FF, false);
		}
		if (ConfigEnchantsPotions.enableLuck) {
			luck = new PotionMarker("luck", ConfigEnchantsPotions.luckID, false, 0x59C106, false);
			unluck = new PotionMarker("unluck", ConfigEnchantsPotions.unluckID, true, 0xC0A44D, false);
		}
	}

	/**
	 * @return How much better, or worse if below 0, the effects make what someone fishes
	 */
	public static int getLuck(EntityLivingBase entity) {
		return getLevel(entity, luck) - getLevel(entity, unluck);
	}

	private static int getLevel(EntityLivingBase entity, Potion potion) {
		return potion != null && entity.isPotionActive(potion) ? entity.getActivePotionEffect(potion).getAmplifier() + 1 : 0;
	}

	/**
	 * Replaces the modifiers of vanilla, they have the same IDs so that the ones that were saved go away.
	 */
	public static void updateStrength() {
		Potion.damageBoost.func_111184_a(SharedMonsterAttributes.attackDamage, "648D7064-6A60-4F59-8ABE-C2C23A6DD7A9", 3, 0);
		Potion.weakness.func_111184_a(SharedMonsterAttributes.attackDamage, "22653B89-116E-49DC-9B6B-9971489B5BE5", -4, 0);
	}

	/**
	 * Makes room for the ID, if no mod that adds more of them is present.
	 */
	private static int prepare(int id) {
		if (id >= potionTypes.length) {
			PotionAccessor.etfuturum$setPotionTypes(Arrays.copyOf(potionTypes, id + 1));
		}
		if (potionTypes[id] != null) {
			REPLACED.put(id, potionTypes[id]);
		}
		return id;
	}

	/**
	 * Tells about conflicts, which the game doesn't notice: the last mod to register an ID gets it, and the other effect does nothing or turns into that one.
	 */
	public static void checkConflicts() {
		for (Potion potion : new Potion[]{levitation, conduitPower, badOmen, trialOmen, slowFalling, dolphinsGrace, darkness, breathOfTheNautilus, glowing, freezing,
				infested, oozing, weaving, windCharged, luck, unluck, raidOmen, heroOfTheVillage}) {
			if (potion == null) {
				continue;
			}
			int storedID = new PotionEffect(potion.id, 0).getPotionID();
			if (storedID != potion.id) {
				Logger.error("Potion ID " + potion.id + " of " + potion.getName() + " is too high, it turns into " + storedID + ". Use a lower one in the configs, on the server and on all clients!");
			}
			Potion other = potionTypes[potion.id] == potion ? REPLACED.get(potion.id) : potionTypes[potion.id];
			if (other != null) {
				Logger.error("Potion ID " + potion.id + " is used by both " + potion.getName() + " and " + other.getName() + " (" + other.getClass().getName() + "). Change one of them in the configs, on the server and on all clients!");
			}
		}
	}

	/**
	 * If true, the following potion which is an instance of EtFuturumPotion will have a packet sent to all players nearby.
	 * We do this because some effects like levitation require the client to actually know the effect is on the entity.
	 * Otherwise, artifacts of client side desyncing like jittering may occur.
	 */
	public boolean hasPacket() {
		return false;
	}


	/**
	 * Some effects might require the client to be notified that the potion effect updated.
	 * Let's send a packet to all entities within the standard entity tracking distance (80 blocks) notifying them of the potion change.
	 * Effects like levitation might have a clientside jitter or desync if the client isn't notified otherwise.
	 */
	@Override
	public void applyAttributesModifiersToEntity(EntityLivingBase entity, BaseAttributeMap attributeMap, int potency) {
		super.applyAttributesModifiersToEntity(entity, attributeMap, potency);
		if (shouldSync(entity)) {
			PotionEffect effect = entity.getActivePotionEffect(this);
			if (effect != null) { // this could only be null if non-vanilla code called this method at the wrong time
				MinecraftServer.getServer().getConfigurationManager().sendToAllNear(
						entity.posX, entity.posY, entity.posZ, 80, entity.dimension,
						new S1DPacketEntityEffect(entity.getEntityId(), effect));
			}
		}
	}

	/**
	 * This packet only cares about the ID, duration doesn't matter.
	 * The potion is removed from the map at this point, but the packet just uses the ID, so we don't need the map anyways.
	 * Sometimes the client can be desynced from the server and have a longer/stuck potion time,
	 * so this ensures our client-sensitive potions are taken care of properly.
	 */
	@Override
	public void removeAttributesModifiersFromEntity(EntityLivingBase entity, BaseAttributeMap attributeMap, int potency) {
		super.removeAttributesModifiersFromEntity(entity, attributeMap, potency);
		if (shouldSync(entity)) {
			MinecraftServer.getServer().getConfigurationManager().sendToAllNear(
					entity.posX, entity.posY, entity.posZ, 80, entity.dimension,
					new S1EPacketRemoveEntityEffect(entity.getEntityId(), new PotionEffect(id, 0)));
		}
	}

	/**
	 * The super type of this method is vanilla potion effects, most of them are hard-coded into one class.
	 * Empty method added with warning to prevent me accidentally messing up my potion by calling its parent.
	 */
	@Override
	public void performEffect(EntityLivingBase entity, int level) {
		System.err.println("super.performEffect called its super. This shouldn't be done.");
		System.err.println("Remove the super call from " + getClass());
		System.err.println("If you are seeing this, this is an Et Futurum Requiem bug.");
	}

	private boolean shouldSync(EntityLivingBase entity) {
		// EntityPlayer's potion effects are already synced in EntityPlayerMP.
		return hasPacket() && !(entity instanceof EntityPlayer);
	}

	@Override
	public boolean hasStatusIcon() {
		//This disables the default icon rendering.
		return false;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void renderInventoryEffect(int x, int y, PotionEffect effect, Minecraft mc) {
		//Render our own icon. The image has to be really big (256x256) or it renders wrong for some reason.
		mc.getTextureManager().bindTexture(icon);
		Gui.func_146110_a(x + 6, y + 7, 0, 0, 18, 18, 18, 18); // drawModalRectWithCustomSizedTexture

	}
}
