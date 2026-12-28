package ganymedes01.etfuturum.mixins.early.loot;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mobs drop their experience together with their items, not when their body disappears.
 */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase_Experience extends Entity {

	@Shadow
	protected int recentlyHit;

	@Shadow
	protected EntityPlayer attackingPlayer;

	@Unique
	private boolean etfuturum$hasDroppedExperience;

	private MixinEntityLivingBase_Experience(World world) {
		super(world);
	}

	@Shadow
	protected abstract int getExperiencePoints(EntityPlayer player);

	@Shadow
	protected abstract boolean func_146066_aG/*canDropLoot*/();

	@Inject(method = "onDeath", at = @At("TAIL"))
	private void dropExperience(DamageSource source, CallbackInfo ci) {
		if (worldObj.isRemote || etfuturum$hasDroppedExperience || (Object) this instanceof EntityPlayer || !ModernMobs.isKnown(this)) {
			return;
		}
		etfuturum$hasDroppedExperience = true;
		if (recentlyHit > 0 && func_146066_aG/*canDropLoot*/() && worldObj.getGameRules().getGameRuleBooleanValue("doMobLoot")) {
			int left = getExperiencePoints(attackingPlayer);
			while (left > 0) {
				int points = EntityXPOrb.getXPSplit(left);
				left -= points;
				worldObj.spawnEntityInWorld(new EntityXPOrb(worldObj, posX, posY, posZ, points));
			}
		}
	}

	@ModifyExpressionValue(method = "onDeathUpdate", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/EntityLivingBase;recentlyHit:I", opcode = Opcodes.GETFIELD))
	private int dropOnce(int time) {
		return etfuturum$hasDroppedExperience ? 0 : time;
	}
}
