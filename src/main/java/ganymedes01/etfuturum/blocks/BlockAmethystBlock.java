package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.entities.ProjectileHits;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class BlockAmethystBlock extends BaseBlock implements IProjectileTarget {

	public BlockAmethystBlock() {
		this(Material.rock);
	}

	public BlockAmethystBlock(Material material) {
		super(material);
		setHardness(1.5F);
		setResistance(1.5F);
		setBlockSound(ModSounds.soundAmethystBlock);
		setNames("amethyst_block");
	}

	@Override
	public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity ent) {
		if (!world.isRemote && ProjectileHits.isUnhandledProjectile(ent)) {
			playHitSounds(world, x, y, z);
		}
	}

	@Override
	public void onProjectileHit(World world, int x, int y, int z, Entity projectile, MovingObjectPosition hit) {
		playHitSounds(world, x, y, z);
	}

	private static void playHitSounds(World world, int x, int y, int z) {
		world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":block.amethyst_block.hit", 1.0F, 0.5F + world.rand.nextFloat() * 1.2F);
		world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":block.amethyst_block.chime", 1.0F, 0.5F + world.rand.nextFloat() * 1.2F);
	}
}
