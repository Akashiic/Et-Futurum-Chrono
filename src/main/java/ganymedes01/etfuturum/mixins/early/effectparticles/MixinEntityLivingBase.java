package ganymedes01.etfuturum.mixins.early.effectparticles;

import ganymedes01.etfuturum.core.utils.NamedParticles;
import ganymedes01.etfuturum.potion.ModPotions;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collection;
import java.util.Random;

/**
 * 1.7.10 mixes the colors of all effects. Here every effect shows its own: the server sends the color of another one twice a second.
 * Hodgepodge replaces updatePotionEffects at the default priority, so this has to be applied after it.
 */
@Mixin(value = EntityLivingBase.class, priority = 1100)
public abstract class MixinEntityLivingBase extends Entity {

	@Unique
	private static final int ETFUTURUM$COLOR_WATCHER = 7;
	@Unique
	private static final int ETFUTURUM$COLOR_TIME = 10;

	@Shadow
	private boolean potionsNeedUpdate;

	@Unique
	private boolean etfuturum$colorChanged;

	private MixinEntityLivingBase(World world) {
		super(world);
	}

	@Shadow
	public abstract Collection<PotionEffect> getActivePotionEffects();

	@Inject(method = "updatePotionEffects", at = @At("HEAD"))
	private void rememberChange(CallbackInfo ci) {
		etfuturum$colorChanged = potionsNeedUpdate;
	}

	@Inject(method = "updatePotionEffects", at = @At("RETURN"))
	private void showOneEffect(CallbackInfo ci) {
		if (worldObj.isRemote || getActivePotionEffects().size() < 2 || !etfuturum$colorChanged && ticksExisted % ETFUTURUM$COLOR_TIME != 0
				|| dataWatcher.getWatchableObjectInt(ETFUTURUM$COLOR_WATCHER) <= 0) {
			return;
		}
		int color = 0;
		int visible = 0;
		for (PotionEffect effect : getActivePotionEffects()) {
			int id = effect.getPotionID();
			Potion potion = id >= 0 && id < Potion.potionTypes.length ? Potion.potionTypes[id] : null;
			if (potion != null && potion.getLiquidColor() > 0 && rand.nextInt(++visible) == 0) {
				color = potion.getLiquidColor();
			}
		}
		if (visible > 0) {
			dataWatcher.updateObject(ETFUTURUM$COLOR_WATCHER, color);
		}
	}

	@Redirect(method = "updatePotionEffects", at = @At(value = "INVOKE", target = "Ljava/util/Random;nextBoolean()Z"))
	private boolean spawnLessParticles(Random random) {
		return random.nextInt(4) == 0;
	}

	@Redirect(method = "updatePotionEffects", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;spawnParticle(Ljava/lang/String;DDDDDD)V"))
	private void spawnOwnParticle(World world, String name, double x, double y, double z, double red, double green, double blue) {
		int color = dataWatcher.getWatchableObjectInt(ETFUTURUM$COLOR_WATCHER);
		if (etfuturum$hasColor(ModPotions.trialOmen, color)) {
			name = NamedParticles.TRIAL_OMEN;
		} else if (etfuturum$hasColor(ModPotions.raidOmen, color)) {
			name = NamedParticles.RAID_OMEN;
		} else if (etfuturum$hasColor(ModPotions.freezing, color)) {
			name = NamedParticles.FREEZING;
		} else if (etfuturum$hasColor(ModPotions.infested, color)) {
			name = NamedParticles.INFESTED;
		} else if (etfuturum$hasColor(ModPotions.windCharged, color)) {
			name = NamedParticles.SMALL_GUST;
		} else if (etfuturum$hasColor(ModPotions.oozing, color)) {
			name = "slime";
		} else if (etfuturum$hasColor(ModPotions.weaving, color)) {
			//The numbers above are its color, but this one takes a speed
			world.spawnParticle("blockcrack_" + Block.getIdFromBlock(Blocks.web) + "_0", x, y, z, 0, 0, 0);
			return;
		}
		world.spawnParticle(name, x, y, z, red, green, blue);
	}

	/**
	 * The game calculates the color with floats, so it can be off by one.
	 */
	@Unique
	private static boolean etfuturum$hasColor(Potion potion, int color) {
		if (potion == null) {
			return false;
		}
		int own = potion.getLiquidColor();
		return Math.abs((own >> 16 & 255) - (color >> 16 & 255)) <= 1 && Math.abs((own >> 8 & 255) - (color >> 8 & 255)) <= 1 && Math.abs((own & 255) - (color & 255)) <= 1;
	}
}
