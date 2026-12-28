package ganymedes01.etfuturum.mixins.early.loot;

import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The same as MixinEntityLivingBase_Experience for servers with Bukkit, where plugins have already decided how much it is.
 */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase_ExperienceWithBukkit extends Entity {

	@Dynamic("Added by CraftBukkit")
	@Shadow(remap = false)
	public int expToDrop;

	private MixinEntityLivingBase_ExperienceWithBukkit(World world) {
		super(world);
	}

	@Inject(method = "onDeath", at = @At("TAIL"))
	private void dropExperience(DamageSource source, CallbackInfo ci) {
		if (worldObj.isRemote || (Object) this instanceof EntityPlayer || !ModernMobs.isKnown(this)) {
			return;
		}
		while (expToDrop > 0) {
			int points = EntityXPOrb.getXPSplit(expToDrop);
			expToDrop -= points;
			worldObj.spawnEntityInWorld(new EntityXPOrb(worldObj, posX, posY, posZ, points));
		}
	}
}
