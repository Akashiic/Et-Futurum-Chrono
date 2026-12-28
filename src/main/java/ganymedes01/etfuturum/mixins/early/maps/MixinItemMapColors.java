package ganymedes01.etfuturum.mixins.early.maps;

import com.google.common.collect.HashMultiset;
import com.google.common.collect.LinkedHashMultiset;
import com.google.common.collect.Multiset;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.world.map.ModernMapColors;
import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemMap;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.storage.MapData;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Maps show the colors of newer versions, and find them in the same way.
 */
@Mixin(ItemMap.class)
public class MixinItemMapColors {

	/** The colors of the area of one pixel, in the order in which they were found */
	@Unique
	private final Multiset<Object> etfuturum$found = LinkedHashMultiset.create();
	@Unique
	private int etfuturum$changedColumn;

	@Inject(method = "updateMapData", at = @At("HEAD"))
	private void start(World world, Entity entity, MapData data, CallbackInfo ci) {
		etfuturum$changedColumn = Integer.MIN_VALUE;
	}

	@WrapOperation(method = "updateMapData", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;getMapColor(I)Lnet/minecraft/block/material/MapColor;"))
	private MapColor getModernColor(Block block, int meta, Operation<MapColor> original) {
		return ModernMapColors.get(block, meta);
	}

	/** The void is shown like bedrock */
	@WrapOperation(method = "updateMapData", at = @At(value = "INVOKE", target = "Lcom/google/common/collect/HashMultiset;add(Ljava/lang/Object;)Z", remap = false))
	private boolean addColor(HashMultiset<Object> colors, Object color, Operation<Boolean> original, @Local(ordinal = 0) Block block) {
		Object shown = block == Blocks.air ? ModernMapColors.get(Blocks.bedrock, 0) : color;
		etfuturum$found.add(shown);
		return original.call(colors, shown);
	}

	@WrapOperation(method = "updateMapData", at = @At(value = "INVOKE", target = "Lcom/google/common/collect/HashMultiset;add(Ljava/lang/Object;I)I", remap = false))
	private int addColors(HashMultiset<Object> colors, Object color, int count, Operation<Integer> original) {
		etfuturum$found.add(color, count);
		return original.call(colors, color, count);
	}

	/** In 1.7.10 it is random which color wins when there is as much of another one. In newer versions the first one does. */
	@ModifyExpressionValue(method = "updateMapData", at = @At(value = "INVOKE", target = "Lcom/google/common/collect/Iterables;getFirst(Ljava/lang/Iterable;Ljava/lang/Object;)Ljava/lang/Object;", remap = false))
	private Object getFirstColor(Object color) {
		int most = 0;
		for (Multiset.Entry<Object> entry : etfuturum$found.entrySet()) {
			if (entry.getCount() > most) {
				most = entry.getCount();
				color = entry.getElement();
			}
		}
		etfuturum$found.clear();
		return color;
	}

	@WrapOperation(method = "updateMapData", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/chunk/Chunk;getHeightValue(II)I"))
	private int getSurface(Chunk chunk, int x, int z, Operation<Integer> original) {
		return ModernMapColors.getSurface(chunk, x, z, original.call(chunk, x, z));
	}

	/** The columns after one that has changed are drawn right away, so a new map is filled at once */
	@ModifyExpressionValue(method = "updateMapData", at = @At(value = "FIELD", target = "Lnet/minecraft/world/storage/MapData$MapInfo;field_82569_d:I", opcode = Opcodes.GETFIELD, ordinal = 1))
	private int continueColumns(int step, @Local(ordinal = 6) int column) {
		return etfuturum$changedColumn == column - 1 ? column : step;
	}

	@WrapOperation(method = "updateMapData", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/storage/MapData;setColumnDirty(III)V"))
	private void rememberColumn(MapData data, int column, int first, int last, Operation<Void> original) {
		etfuturum$changedColumn = column;
		original.call(data, column, first, last);
	}
}
