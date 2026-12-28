package ganymedes01.etfuturum.mixins.early.squidink;

import ganymedes01.etfuturum.configuration.configs.ConfigMixins;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * Squids of other mods stay as they are.
 */
@Mixin(EntitySquid.class)
public abstract class MixinEntitySquid extends EntityWaterMob {

	@Unique
	private static final byte etfuturum$STATE_INK = 20;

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
}
