package ganymedes01.etfuturum.compat.netherlicious;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.compat.netherlicious.LegacyTable.Rule;
import ganymedes01.etfuturum.compat.netherlicious.LegacyTable.Target;
import ganymedes01.etfuturum.compat.netherlicious.LegacyTable.Type;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import java.util.List;

/**
 * Items that only exist until the migration finds them. {@link NetherliciousMigration} explains why they are needed.
 */
final class LegacyItems {

	private static final String NAME = "item.etfuturum.netherlicious_legacy.name";

	private LegacyItems() {
	}

	static void convert(ItemStack stack, Rule rule) {
		int damage = stack.getItemDamage();
		Target target = rule.getTarget(damage);
		if (target.type == Type.LEGACY || !NetherliciousMigration.isResolved()) {
			return;
		}
		if (target.type == Type.NONE) {
			stack.func_150996_a/*setItem*/(null);
			return;
		}
		stack.func_150996_a/*setItem*/(NetherliciousMigration.getItem(target));
		stack.setItemDamage(target.type == Type.EGG ? NetherliciousMigration.getEggDamage(target) : rule.getMeta(target, damage));
	}

	private static void convertInInventory(ItemStack stack, World world, Entity entity, int slot) {
		if (world.isRemote || !(entity instanceof EntityPlayer player)) {
			return;
		}
		((ILegacyItem) stack.getItem()).convert(stack);
		if (stack.getItem() == null && slot < player.inventory.mainInventory.length && player.inventory.mainInventory[slot] == stack) {
			player.inventory.mainInventory[slot] = null;
		}
	}

	static class LegacyItem extends Item implements ILegacyItem {

		private final Rule rule;

		LegacyItem(Rule rule) {
			this.rule = rule;
			setHasSubtypes(true);
			setTextureName("minecraft:clay_ball");
		}

		@Override
		public void convert(ItemStack stack) {
			LegacyItems.convert(stack, rule);
		}

		@Override
		public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean isHeld) {
			convertInInventory(stack, world, entity, slot);
		}

		@Override
		public String getItemStackDisplayName(ItemStack stack) {
			return StatCollector.translateToLocal(NAME);
		}

		@Override
		@SideOnly(Side.CLIENT)
		@SuppressWarnings("rawtypes")
		public void getSubItems(Item item, CreativeTabs tab, List list) {
		}
	}

	/** Public for the constructor to be found when it is registered. */
	public static class LegacyItemBlock extends ItemBlock implements ILegacyItem {

		private final Rule rule;

		public LegacyItemBlock(Block block) {
			super(block);
			rule = ((LegacyBlock) block).getItemRule();
			setHasSubtypes(true);
		}

		@Override
		public int getMetadata(int damage) {
			return Rule.limitMeta(damage);
		}

		@Override
		public void convert(ItemStack stack) {
			LegacyItems.convert(stack, rule);
		}

		@Override
		public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean isHeld) {
			convertInInventory(stack, world, entity, slot);
		}

		@Override
		public String getItemStackDisplayName(ItemStack stack) {
			return StatCollector.translateToLocal(NAME);
		}

		@Override
		@SideOnly(Side.CLIENT)
		@SuppressWarnings("rawtypes")
		public void getSubItems(Item item, CreativeTabs tab, List list) {
		}
	}

	/**
	 * An item without a use and without an equivalent, one for each damage value. The ones that have no name are converted.
	 */
	static class LegacyMaterial extends LegacyItem {

		private final String[] names;
		private final String[] textures;
		private final int[] colors;
		@SideOnly(Side.CLIENT)
		private IIcon[] icons;

		LegacyMaterial(Rule rule, String[] names, String[] textures, int... colors) {
			super(rule);
			this.names = names;
			this.textures = textures;
			this.colors = colors;
		}

		private int getIndex(int damage) {
			return Math.min(damage, names.length - 1);
		}

		@Override
		public String getItemStackDisplayName(ItemStack stack) {
			String name = names[getIndex(stack.getItemDamage())];
			return name == null ? super.getItemStackDisplayName(stack) : StatCollector.translateToLocal("item.etfuturum.netherlicious_" + name + ".name");
		}

		@Override
		@SideOnly(Side.CLIENT)
		public int getColorFromItemStack(ItemStack stack, int pass) {
			return colors[getIndex(stack.getItemDamage())];
		}

		@Override
		@SideOnly(Side.CLIENT)
		public IIcon getIconFromDamage(int damage) {
			return icons[getIndex(damage)];
		}

		@Override
		@SideOnly(Side.CLIENT)
		public void registerIcons(IIconRegister register) {
			icons = new IIcon[textures.length];
			for (int i = 0; i < icons.length; i++) {
				icons[i] = register.registerIcon(textures[i]);
			}
		}

		@Override
		@SideOnly(Side.CLIENT)
		@SuppressWarnings({"rawtypes", "unchecked"})
		public void getSubItems(Item item, CreativeTabs tab, List list) {
			for (int i = 0; i < names.length; i++) {
				if (names[i] != null) {
					list.add(new ItemStack(item, 1, i));
				}
			}
		}
	}
}
