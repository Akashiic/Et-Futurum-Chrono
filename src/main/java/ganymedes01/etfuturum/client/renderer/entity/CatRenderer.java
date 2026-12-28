package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelCat;
import ganymedes01.etfuturum.client.renderer.TintedTextures;
import ganymedes01.etfuturum.entities.EntityCat;
import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.util.EnumMap;
import java.util.Map;

public class CatRenderer extends AnimatedMobRenderer<EntityCat> {

	private static final Map<EntityCat.Variant, ResourceLocation> TEXTURES = new EnumMap<>(EntityCat.Variant.class);
	private static final Map<EntityCat.Variant, ResourceLocation> BABY_TEXTURES = new EnumMap<>(EntityCat.Variant.class);
	private static final ResourceLocation COLLAR_TEXTURE = getTexture("cat_collar");
	private static final ResourceLocation BABY_COLLAR_TEXTURE = getTexture("cat_baby_collar");
	private static final float SCALE = 0.8F;

	static {
		for (EntityCat.Variant variant : EntityCat.Variant.VALUES) {
			TEXTURES.put(variant, getTexture("cat_" + variant.getName()));
			BABY_TEXTURES.put(variant, getTexture("cat_baby_" + variant.getName()));
		}
	}

	private final ModelBase collarModel = new ModelCat<EntityCat>(false, true);
	private final ModelBase babyCollarModel = new ModelCat<EntityCat>(true, true);

	public CatRenderer() {
		super(new ModelCat<EntityCat>(false, false), new ModelCat<EntityCat>(true, false), 0.4F);
	}

	@Override
	public void doRender(EntityLiving cat, double x, double y, double z, float yaw, float partialTicks) {
		setRenderPassModel(cat.isChild() ? babyCollarModel : collarModel);
		super.doRender(cat, x, y, z, yaw, partialTicks);
	}

	@Override
	protected void preRenderCallback(EntityLivingBase cat, float partialTicks) {
		if (!cat.isChild()) {
			GL11.glScalef(SCALE, SCALE, SCALE);
		}
	}

	@Override
	protected void rotateCorpse(EntityLivingBase entity, float age, float yaw, float partialTicks) {
		super.rotateCorpse(entity, age, yaw, partialTicks);
		EntityCat cat = (EntityCat) entity;
		float lying = cat.getLyingAmount(partialTicks);
		if (lying > 0) {
			GL11.glTranslatef(0.4F * lying, 0.15F * lying, 0.1F * lying);
			GL11.glRotatef(90 * lying, 0, 0, 1);
			if (cat.isNextToSleeper()) {
				GL11.glTranslatef(0.15F * lying, 0, 0);
			}
		}
	}

	@Override
	protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
		EntityCat cat = (EntityCat) entity;
		if (pass != 0 || !cat.isTamed() || cat.isInvisible()) {
			return -1;
		}
		bindTexture(cat.isChild() ? BABY_COLLAR_TEXTURE : COLLAR_TEXTURE);
		float[] color = EntitySheep.fleeceColorTable[cat.getCollarColor()];
		TintedTextures.dye(color[0], color[1], color[2]);
		return 1;
	}

	@Override
	protected ResourceLocation getMobTexture(EntityCat cat) {
		return (cat.isChild() ? BABY_TEXTURES : TEXTURES).get(cat.getVariant());
	}
}
