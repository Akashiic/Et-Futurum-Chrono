package ganymedes01.etfuturum.entities;

import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.ArrayList;

public class EntityBrownMooshroom extends EntityMooshroom {

	private static final int MOOSHROOM_ID = 96;

	public EntityBrownMooshroom(World world) {
		super(world);
	}

	@Override
	public boolean interact(EntityPlayer player) {
		return Mooshrooms.interact(this, player) || super.interact(player);
	}

	@Override
	public boolean canMateWith(EntityAnimal other) {
		return Mooshrooms.canMate(this, other);
	}

	@Override
	public EntityMooshroom createChild(EntityAgeable mate) {
		return Mooshrooms.createChild(this, mate instanceof EntityMooshroom mooshroom ? mooshroom : this);
	}

	@Override
	public ArrayList<ItemStack> onSheared(ItemStack shears, IBlockAccess world, int x, int y, int z, int fortune) {
		return Mooshrooms.shear(this, Blocks.brown_mushroom);
	}

	/**
	 * It has no egg of its own.
	 */
	@Override
	public ItemStack getPickedResult(MovingObjectPosition target) {
		return new ItemStack(Items.spawn_egg, 1, MOOSHROOM_ID);
	}
}
