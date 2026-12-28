package ganymedes01.etfuturum.mixins.early.spiders;

import ganymedes01.etfuturum.entities.ModernMobs;
import ganymedes01.etfuturum.entities.ai.SpiderTasks;
import ganymedes01.etfuturum.entities.ai.WallClimbingPathNavigator;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Also for cave spiders.
 */
@Mixin(EntitySpider.class)
public abstract class MixinEntitySpider extends EntityMob {

	@Unique
	private static final double etfuturum$SPEED = 0.3D;
	/** Without tasks it had another meaning. */
	@Unique
	private static final double etfuturum$OLD_SPEED = 0.8D;

	protected MixinEntitySpider(World world) {
		super(world);
	}

	@Inject(method = "<init>", at = @At("RETURN"))
	private void addTasks(World world, CallbackInfo ci) {
		if (ModernMobs.isKnown(this)) {
			navigator = new WallClimbingPathNavigator(this, world);
			SpiderTasks.addTo((EntitySpider) (Object) this);
		}
	}

	@Inject(method = "applyEntityAttributes", at = @At("RETURN"))
	private void slowDown(CallbackInfo ci) {
		if (ModernMobs.isKnown(this)) {
			getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(etfuturum$SPEED);
		}
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		if (ModernMobs.isKnown(this)) {
			ModernMobs.updateSavedAttribute(this, SharedMonsterAttributes.movementSpeed, etfuturum$OLD_SPEED, etfuturum$SPEED);
		}
	}

	@Override
	public boolean isAIEnabled() {
		return ModernMobs.isKnown(this) || super.isAIEnabled();
	}
}
