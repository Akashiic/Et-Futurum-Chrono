package ganymedes01.etfuturum.core.handlers;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.enchantment.Curse;
import ganymedes01.etfuturum.enchantment.SoulSpeed;
import ganymedes01.etfuturum.entities.WindBurst;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.potion.ModPotions;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntitySilverfish;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import java.util.Random;

/**
 * What effects and enchantments do when something happens to those who have them.
 */
public final class EffectHandler {

	public static final EffectHandler INSTANCE = new EffectHandler();

	private static final float INFESTED_CHANCE = 0.1F;
	private static final double SILVERFISH_SPEED = 0.3D;
	private static final int OOZING_SLIMES = 2;
	private static final int MAX_SLIMES = 24;
	private static final int SLIME_SIZE = 2;
	private static final int WEAVING_TRIES = 15;
	/** The tick before the game removes who died. */
	private static final int LAST_DEATH_TICK = 19;

	private EffectHandler() {
	}

	public void register() {
		MinecraftForge.EVENT_BUS.register(this);
	}

	private static boolean has(EntityLivingBase entity, Potion potion) {
		return potion != null && entity.isPotionActive(potion);
	}

	@SubscribeEvent
	public void onUpdate(LivingUpdateEvent event) {
		EntityLivingBase entity = event.entityLiving;
		if (entity.worldObj.isRemote) {
			return;
		}
		SoulSpeed.onLivingUpdate(entity);
		if (entity.deathTime == LAST_DEATH_TICK && entity.getHealth() <= 0) {
			onRemoved(entity);
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onHurt(LivingHurtEvent event) {
		EntityLivingBase entity = event.entityLiving;
		Random rand = entity.getRNG();
		if (entity.worldObj.isRemote || event.ammount <= 0 || !has(entity, ModPotions.infested) || rand.nextFloat() > INFESTED_CHANCE) {
			return;
		}
		for (int i = rand.nextInt(2); i >= 0; i--) {
			EntitySilverfish silverfish = new EntitySilverfish(entity.worldObj);
			silverfish.setLocationAndAngles(entity.posX, entity.boundingBox.minY + entity.height / 2, entity.posZ, rand.nextFloat() * 360, 0);
			Vec3 look = entity.getLookVec();
			if (look == null) {
				look = Vec3.createVectorHelper(-MathHelper.sin(entity.rotationYaw * (float) Math.PI / 180), 0, MathHelper.cos(entity.rotationYaw * (float) Math.PI / 180));
			}
			look.rotateAroundY((rand.nextFloat() - 0.5F) * (float) Math.PI);
			silverfish.motionX = look.xCoord * SILVERFISH_SPEED;
			silverfish.motionY = look.yCoord * SILVERFISH_SPEED * 1.5D;
			silverfish.motionZ = look.zCoord * SILVERFISH_SPEED;
			entity.worldObj.spawnEntityInWorld(silverfish);
			silverfish.playSound("mob.silverfish.hit", 1, 1);
		}
	}

	/**
	 * Before graves of other mods and the like get the items.
	 */
	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public void onDrops(LivingDropsEvent event) {
		event.drops.removeIf(item -> Curse.vanishes(item.getEntityItem()));
	}

	/**
	 * Some effects do something when who has them disappears after dying. Only for the server.
	 */
	public static void onRemoved(EntityLivingBase entity) {
		if (has(entity, ModPotions.oozing)) {
			spawnSlimes(entity);
		}
		if (has(entity, ModPotions.weaving) && (entity instanceof EntityPlayer || entity.worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing"))) {
			placeCobwebs(entity);
		}
		if (has(entity, ModPotions.windCharged)) {
			WindBurst.create(entity.worldObj, entity, entity.posX, entity.boundingBox.minY + entity.height / 2, entity.posZ, 3 + entity.getRNG().nextFloat() * 2, 1, true, true,
					Reference.MCAssetVer + ":entity.breeze.wind_burst");
		}
	}

	private static void spawnSlimes(EntityLivingBase entity) {
		int nearby = 0;
		for (Object slime : entity.worldObj.getEntitiesWithinAABB(EntitySlime.class, entity.boundingBox.expand(2, 2, 2))) {
			if (slime != entity && slime.getClass() == EntitySlime.class) {
				nearby++;
			}
		}
		for (int i = Math.min(OOZING_SLIMES, MAX_SLIMES - nearby); i > 0; i--) {
			EntitySlime slime = new EntitySlime(entity.worldObj);
			NBTTagCompound tag = new NBTTagCompound();
			slime.writeEntityToNBT(tag);
			tag.setInteger("Size", SLIME_SIZE - 1);
			slime.readEntityFromNBT(tag);
			slime.setLocationAndAngles(entity.posX, entity.boundingBox.minY + 0.5D, entity.posZ, entity.getRNG().nextFloat() * 360, 0);
			entity.worldObj.spawnEntityInWorld(slime);
		}
	}

	private static void placeCobwebs(EntityLivingBase entity) {
		World world = entity.worldObj;
		Random rand = entity.getRNG();
		int left = 2 + rand.nextInt(2);
		for (int i = 0; i < WEAVING_TRIES && left > 0; i++) {
			int x = MathHelper.floor_double(entity.posX) + rand.nextInt(3) - 1;
			int y = MathHelper.floor_double(entity.boundingBox.minY) + rand.nextInt(3) - 1;
			int z = MathHelper.floor_double(entity.posZ) + rand.nextInt(3) - 1;
			if (world.getBlock(x, y, z) != Blocks.web && world.getBlock(x, y, z).isReplaceable(world, x, y, z) && World.doesBlockHaveSolidTopSurface(world, x, y - 1, z)) {
				world.setBlock(x, y, z, Blocks.web);
				left--;
			}
		}
	}
}
