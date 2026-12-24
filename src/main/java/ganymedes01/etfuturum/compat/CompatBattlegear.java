package ganymedes01.etfuturum.compat;

import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.entities.EntitySpectralArrow;
import ganymedes01.etfuturum.entities.EntityTippedArrow;
import ganymedes01.etfuturum.items.ItemArrowTipped;
import ganymedes01.etfuturum.items.ItemSpectralArrow;
import mods.battlegear2.api.quiver.IArrowFireHandler;
import mods.battlegear2.api.quiver.QuiverArrowRegistry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class CompatBattlegear {
    public static void init() {
        boolean tippedArrowHandlerRegistered = QuiverArrowRegistry.addArrowFireHandler(new IArrowFireHandler() {
            @Override
            public boolean canFireArrow(ItemStack itemStack, World world, EntityPlayer entityPlayer, float charge) {
                return itemStack.getItem() instanceof ItemArrowTipped;
            }

            @Override
            public EntityArrow getFiredArrow(ItemStack tippedArrow, World world, EntityPlayer player, float charge) {
                if(!(tippedArrow.getItem() instanceof ItemArrowTipped)) return null;

                EntityTippedArrow arrowEntity = new EntityTippedArrow(world, player, charge);
                arrowEntity.setArrow(tippedArrow);
                return arrowEntity;
            }
        });

        if(tippedArrowHandlerRegistered) {
            QuiverArrowRegistry.addArrowToRegistry(ModItems.TIPPED_ARROW.get(), null);
        }

        boolean spectralArrowHandlerRegistered = ModItems.SPECTRAL_ARROW.isEnabled() && QuiverArrowRegistry.addArrowFireHandler(new IArrowFireHandler() {
            @Override
            public boolean canFireArrow(ItemStack stack, World world, EntityPlayer player, float charge) {
                return stack.getItem() instanceof ItemSpectralArrow;
            }

            @Override
            public EntityArrow getFiredArrow(ItemStack stack, World world, EntityPlayer player, float charge) {
                return stack.getItem() instanceof ItemSpectralArrow ? new EntitySpectralArrow(world, player, charge) : null;
            }
        });

        if (spectralArrowHandlerRegistered) {
            QuiverArrowRegistry.addArrowToRegistry(ModItems.SPECTRAL_ARROW.get(), null);
        }
    }
}
