package ganymedes01.etfuturum.mixins.early.animals;

import ganymedes01.etfuturum.entities.IPanicMemory;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(EntityCreature.class)
public abstract class MixinEntityCreature extends EntityLiving implements IPanicMemory {

	@Unique
	private int etfuturum$lastDanger = Integer.MIN_VALUE;
	@Unique
	private int etfuturum$lastDangerousPlace = Integer.MIN_VALUE;

	protected MixinEntityCreature(World world) {
		super(world);
	}

	@Override
	public void etfuturum$rememberDanger(boolean isEnvironment) {
		etfuturum$lastDanger = ticksExisted;
		etfuturum$lastDangerousPlace = isEnvironment ? ticksExisted : Integer.MIN_VALUE;
	}

	@Override
	public boolean etfuturum$remembersDanger(int ticks, boolean onlyEnvironment) {
		return ticksExisted - ticks <= (onlyEnvironment ? etfuturum$lastDangerousPlace : etfuturum$lastDanger);
	}
}
