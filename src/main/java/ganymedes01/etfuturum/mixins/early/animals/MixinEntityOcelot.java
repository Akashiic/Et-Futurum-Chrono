package ganymedes01.etfuturum.mixins.early.animals;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import ganymedes01.etfuturum.entities.EntityTurtle;
import ganymedes01.etfuturum.entities.ai.EntityAICustomNearestAttackableTarget;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAITargetNonTamed;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityOcelot.class)
public abstract class MixinEntityOcelot extends EntityTameable {

	@Unique
	private static final int etfuturum$HUNT_CHANCE = 3;
	/** The metadata of cod is 0, and the one of tropical fish 2. */
	@Unique
	private static final int etfuturum$SALMON = 1;

	protected MixinEntityOcelot(World world) {
		super(world);
	}

	@Unique
	private boolean etfuturum$isModern() {
		return (Class<?>) getClass() == EntityOcelot.class;
	}

	@Inject(method = "<init>", at = @At("RETURN"))
	private void huntMore(World world, CallbackInfo ci) {
		if (!etfuturum$isModern()) {
			return;
		}
		for (Object entry : targetTasks.taskEntries.toArray()) {
			if (((EntityAITasks.EntityAITaskEntry) entry).action instanceof EntityAITargetNonTamed task) {
				targetTasks.removeTask(task);
			}
		}
		targetTasks.addTask(1, new EntityAINearestAttackableTarget(this, EntityChicken.class, etfuturum$HUNT_CHANCE, false) {
			@Override
			public boolean shouldExecute() {
				return !isTamed() && super.shouldExecute();
			}
		});
		targetTasks.addTask(1, new EntityAICustomNearestAttackableTarget(this, EntityTurtle.class, etfuturum$HUNT_CHANCE, false, false,
				turtle -> !isTamed() && ((EntityTurtle) turtle).isChild() && !turtle.isInWater()));
	}

	/**
	 * All but the first of a group are kittens instead.
	 */
	@ModifyExpressionValue(method = "onSpawnWithEgg", at = @At(value = "INVOKE", target = "Ljava/util/Random;nextInt(I)I"))
	private int bringNoKittens(int original) {
		return etfuturum$isModern() ? 1 : original;
	}

	@ModifyReturnValue(method = "isBreedingItem", at = @At("RETURN"))
	private boolean refuseSmallFish(boolean isFood, ItemStack stack) {
		return isFood && (stack.getItemDamage() <= etfuturum$SALMON || !etfuturum$isModern());
	}

	@ModifyReturnValue(method = "getSoundVolume", at = @At("RETURN"))
	private float speakUp(float volume) {
		return etfuturum$isModern() ? 1 : volume;
	}
}
