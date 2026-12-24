package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.items.ItemSmithingTemplate;
import ganymedes01.etfuturum.network.ElderGuardianCurseMessage;
import ganymedes01.etfuturum.trim.TrimPattern;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;

/**
 * Makes everybody around it dig slowly, and stays near the place where it was first.
 */
public class EntityElderGuardian extends EntityGuardian {

	public static final float SCALE = 2.35F;
	private static final int CURSE_INTERVAL = 1200;
	private static final double CURSE_RADIUS = 50;
	private static final int CURSE_DURATION = 6000;
	private static final int CURSE_AMPLIFIER = 2;
	private static final int HOME_RADIUS = 16;
	private static final int WET_SPONGE = 1;
	private static final int TEMPLATE_CHANCE = 5;

	public EntityElderGuardian(World world) {
		super(world);
		setSize(0.85F * SCALE, 0.85F * SCALE);
		func_110163_bv/*enablePersistence*/();
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(8);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.3D);
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(80);
	}

	@Override
	protected boolean isElder() {
		return true;
	}

	@Override
	public int getBeamDuration() {
		return 60;
	}

	@Override
	protected int getSwimInterval() {
		return 400;
	}

	@Override
	protected boolean canDespawn() {
		return false;
	}

	@Override
	protected void updateAITick() {
		super.updateAITick();
		if ((ticksExisted + getEntityId()) % CURSE_INTERVAL == 0) {
			cursePlayers();
		}
		if (!hasHome()) {
			setHomeArea(MathHelper.floor_double(posX), MathHelper.floor_double(boundingBox.minY), MathHelper.floor_double(posZ), HOME_RADIUS);
		}
	}

	private void cursePlayers() {
		for (EntityPlayer player : (List<EntityPlayer>) worldObj.playerEntities) {
			if (player instanceof EntityPlayerMP playerMP && !playerMP.theItemInWorldManager.isCreative() && player.isEntityAlive()
					&& player.getDistanceSqToEntity(this) < CURSE_RADIUS * CURSE_RADIUS && needsCurse(player)) {
				player.addPotionEffect(new PotionEffect(Potion.digSlowdown.id, CURSE_DURATION, CURSE_AMPLIFIER));
				EtFuturum.networkWrapper.sendTo(new ElderGuardianCurseMessage(), playerMP);
			}
		}
	}

	private static boolean needsCurse(EntityPlayer player) {
		PotionEffect effect = player.getActivePotionEffect(Potion.digSlowdown);
		return effect == null || effect.getAmplifier() < CURSE_AMPLIFIER || effect.getDuration() < CURSE_INTERVAL;
	}

	@Override
	protected int getFishWeight() {
		return 3;
	}

	@Override
	protected void dropFewItems(boolean hitByPlayer, int looting) {
		super.dropFewItems(hitByPlayer, looting);
		if (hitByPlayer && ModBlocks.SPONGE.isEnabled()) {
			entityDropItem(new ItemStack(ModBlocks.SPONGE.get(), 1, WET_SPONGE), 0);
		}
		if (ModItems.SMITHING_TEMPLATE.isEnabled() && rand.nextInt(TEMPLATE_CHANCE) == 0) {
			entityDropItem(ItemSmithingTemplate.newStack(TrimPattern.TIDE, 1), 0);
		}
	}

	@Override
	protected String getSoundName() {
		return "elder_guardian";
	}
}
