package ganymedes01.etfuturum.client.renderer.entity;

import com.google.common.collect.ImmutableMap;
import ganymedes01.etfuturum.client.model.ModelBabyDonkey;
import ganymedes01.etfuturum.client.model.ModelEquine;
import ganymedes01.etfuturum.client.model.ModelFoal;
import ganymedes01.etfuturum.client.renderer.TintedTextures;
import ganymedes01.etfuturum.items.ItemHorseArmor;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelHorse;
import net.minecraft.client.renderer.entity.RenderHorse;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.util.Map;

/**
 * Renders the horses of Minecraft, donkeys, mules and undead horses. Kinds and armor that other mods add look like in this version.
 */
public class ModernHorseRenderer extends RenderHorse {

	private static final int HORSE = 0, DONKEY = 1, MULE = 2;
	private static final int ARMOR_PASS = 0, SADDLE_PASS = 1, ARMOR_OVERLAY_PASS = 2;
	private static final int ARMOR_LAYER = 2;
	private static final String PREFIX = "horse_modern_";
	private static final String[] COLORS = {"white", "creamy", "chestnut", "brown", "black", "gray", "darkbrown"};
	private static final String[] MARKINGS = {null, "markings_white", "markings_whitefield", "markings_whitedots", "markings_blackdots"};
	private static final String[] KINDS = {null, "donkey", "mule", "zombie", "skeleton"};
	private static final float[] SCALES = {1.1F, 0.87F, 0.92F, 1, 1};
	private static final ResourceLocation[] SADDLES = {getTexture("saddle"), getTexture("donkey_saddle"), getTexture("mule_saddle"), getTexture("zombie_saddle"), getTexture("skeleton_saddle")};
	private static final Map<String, ResourceLocation> ARMOR = ImmutableMap.of(
			"textures/entity/horse/armor/horse_armor_iron.png", getTexture("armor_iron"),
			"textures/entity/horse/armor/horse_armor_gold.png", getTexture("armor_gold"),
			"textures/entity/horse/armor/horse_armor_diamond.png", getTexture("armor_diamond"));
	private static final Map<ItemHorseArmor.Type, ResourceLocation> NEW_ARMOR = ImmutableMap.of(
			ItemHorseArmor.Type.LEATHER, getTexture("armor_leather"),
			ItemHorseArmor.Type.COPPER, getTexture("armor_copper"),
			ItemHorseArmor.Type.NETHERITE, getTexture("armor_netherite"));
	private static final ResourceLocation LEATHER_OVERLAY = getTexture("armor_leather_overlay");
	private static final int ARMOR_DATA = 22;

	private final ModelBase vanillaModel = mainModel;
	private final ModelBase horseModel = ModelEquine.createHorse();
	private final ModelBase donkeyModel = ModelEquine.createDonkey();
	private final ModelBase foalModel = new ModelFoal();
	private final ModelBase babyDonkeyModel = new ModelBabyDonkey();
	private final ModelBase armorModel = ModelEquine.createArmor();
	private final ModelBase saddleModel = ModelEquine.createSaddle();

	public ModernHorseRenderer() {
		super(new ModelHorse(), 0.75F);
	}

	private static ResourceLocation getTexture(String name) {
		return new ResourceLocation("textures/entity/" + PREFIX + name + ".png");
	}

	private static boolean isModern(EntityHorse horse) {
		int type = horse.getHorseType();
		if (type < 0 || type >= KINDS.length) {
			return false;
		}
		String armor = horse.getVariantTexturePaths()[ARMOR_LAYER];
		return armor == null || ARMOR.containsKey(armor);
	}

	private static boolean isDonkey(EntityHorse horse) {
		return horse.getHorseType() == DONKEY || horse.getHorseType() == MULE;
	}

	private ModelBase getModel(EntityHorse horse) {
		if (!isModern(horse)) {
			return vanillaModel;
		} else if (horse.isChild()) {
			return isDonkey(horse) ? babyDonkeyModel : foalModel;
		}
		return isDonkey(horse) ? donkeyModel : horseModel;
	}

	@Override
	public void doRender(EntityLiving horse, double x, double y, double z, float yaw, float partialTicks) {
		mainModel = getModel((EntityHorse) horse);
		super.doRender(horse, x, y, z, yaw, partialTicks);
	}

	@Override
	protected void preRenderCallback(EntityHorse horse, float partialTicks) {
		if (!isModern(horse)) {
			super.preRenderCallback(horse, partialTicks);
		} else if (!horse.isChild()) {
			float scale = SCALES[horse.getHorseType()];
			GL11.glScalef(scale, scale, scale);
		}
	}

	@Override
	protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
		EntityHorse horse = (EntityHorse) entity;
		if (horse.isChild() || !isModern(horse)) {
			return -1;
		}
		ItemHorseArmor.Type newArmor = ItemHorseArmor.Type.fromIndex(horse.func_110241_cb());
		GL11.glColor3f(1, 1, 1);
		if (pass == ARMOR_PASS) {
			String armor = horse.getVariantTexturePaths()[ARMOR_LAYER];
			if (armor != null) {
				bindTexture(newArmor == null ? ARMOR.get(armor) : NEW_ARMOR.get(newArmor));
				if (newArmor == ItemHorseArmor.Type.LEATHER) {
					int color = horse.getDataWatcher().getWatchableObjectInt(ARMOR_DATA) >>> 8;
					TintedTextures.dye(color);
				}
				setRenderPassModel(armorModel);
				return 1;
			}
		} else if (pass == SADDLE_PASS && horse.isHorseSaddled()) {
			bindTexture(SADDLES[horse.getHorseType()]);
			setRenderPassModel(saddleModel);
			return 1;
		} else if (pass == ARMOR_OVERLAY_PASS && newArmor == ItemHorseArmor.Type.LEATHER) {
			bindTexture(LEATHER_OVERLAY);
			setRenderPassModel(armorModel);
			return 1;
		}
		return -1;
	}

	@Override
	protected ResourceLocation getEntityTexture(EntityHorse horse) {
		if (!isModern(horse)) {
			return super.getEntityTexture(horse);
		}
		String suffix = horse.isChild() ? "_baby" : "";
		int type = horse.getHorseType();
		if (type != HORSE) {
			return LayeredTextures.get(PREFIX + KINDS[type] + suffix, null);
		}
		int variant = horse.getHorseVariant();
		String markings = MARKINGS[((variant & 0xFF00) >> 8) % MARKINGS.length];
		return LayeredTextures.get(PREFIX + COLORS[(variant & 0xFF) % COLORS.length] + suffix, markings == null ? null : PREFIX + markings + suffix);
	}
}
