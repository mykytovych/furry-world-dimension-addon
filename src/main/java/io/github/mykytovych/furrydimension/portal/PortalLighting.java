package io.github.mykytovych.furrydimension.portal;

import io.github.mykytovych.furrydimension.FurryDimension;
import io.github.mykytovych.furrydimension.registry.ModTriggers;
import io.github.mykytovych.furrydimension.world.ModDimensions;
import io.github.mykytovych.furryworld.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** A piece of UwUnite opens a portal in a frame of Owonite blocks. */
@EventBusSubscriber(modid = FurryDimension.MOD_ID)
final class PortalLighting {
    private PortalLighting() {
    }

    @SubscribeEvent
    static void onUseItem(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        if (event.getFace() == null || !event.getItemStack().is(ModItems.UWUNITE.get()) || !PortalFrame.isFrame(level.getBlockState(event.getPos()))
                || level.dimension() != Level.OVERWORLD && level.dimension() != ModDimensions.FURRY_DIMENSION) {
            return;
        }
        BlockPos inside = event.getPos().relative(event.getFace());
        PortalFrame.find(level, inside).filter(frame -> !frame.isOpen(level)).ifPresent(frame -> {
            if (level instanceof ServerLevel serverLevel) {
                frame.open(level);
                if (event.getEntity() instanceof ServerPlayer player) {
                    ModTriggers.OPEN_PORTAL.get().trigger(player);
                }
                event.getItemStack().consume(1, event.getEntity());
                level.playSound(null, inside, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1.0F, 1.2F);
                serverLevel.sendParticles(ParticleTypes.HEART, inside.getX() + 0.5, inside.getY() + 0.5, inside.getZ() + 0.5, 12, 0.8, 0.8, 0.8, 0.0);
            }
            event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide()));
            event.setCanceled(true);
        });
    }
}
