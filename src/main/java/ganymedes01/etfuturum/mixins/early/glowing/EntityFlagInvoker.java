package ganymedes01.etfuturum.mixins.early.glowing;

import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * The flags are synced with all players who see the entity. ASJCore changes their type, so they are not read from the data
 * watcher directly.
 */
@Mixin(Entity.class)
public interface EntityFlagInvoker {

	@Invoker("getFlag")
	boolean etfuturum$getFlag(int flag);

	@Invoker("setFlag")
	void etfuturum$setFlag(int flag, boolean value);
}
