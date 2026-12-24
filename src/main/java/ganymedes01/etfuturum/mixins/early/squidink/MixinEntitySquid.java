package ganymedes01.etfuturum.mixins.early.squidink;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.particle.CustomParticles;
import ganymedes01.etfuturum.configuration.configs.ConfigMixins;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/**
 * Squids of other mods stay as they are.
 */
@Mixin(EntitySquid.class)
public abstract class MixinEntitySquid extends EntityWaterMob {

	@Unique
	private static final byte etfuturum$STATE_INK = 20;
	@Unique
	private static final int etfuturum$INK_COLOR = 0xFF000000;

	@Shadow
	public float prevSquidPitch;

	public MixinEntitySquid(World world) {
		super(world);
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float damage) {
		if (!super.attackEntityFrom(source, damage)) {
			return false;
		}
		if (!worldObj.isRemote && (Class<?>) getClass() == EntitySquid.class && source.getEntity() instanceof EntityLivingBase) {
			if (ConfigMixins.newMobSounds) {
				playSound(Reference.MCAssetVer + ":entity.squid.squirt", getSoundVolume(), getSoundPitch());
			}
			worldObj.setEntityState(this, etfuturum$STATE_INK);
		}
		return true;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void handleHealthUpdate(byte state) {
		if (state == etfuturum$STATE_INK && (Class<?>) getClass() == EntitySquid.class) {
			CustomParticles.spawnSquidInk(this, prevSquidPitch, etfuturum$INK_COLOR);
		} else {
			super.handleHealthUpdate(state);
		}
	}
}
