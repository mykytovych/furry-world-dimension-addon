package io.github.mykytovych.furrydimension.world;

import io.github.mykytovych.furrydimension.FurryDimension;
import io.github.mykytovych.furrydimension.ServerConfig;
import io.github.mykytovych.furrydimension.registry.ModTriggers;
import io.github.mykytovych.furryworld.entity.ResidentEntity;
import io.github.mykytovych.furryworld.entity.WolfEntity;
import io.github.mykytovych.furryworld.registry.ModBlocks;
import io.github.mykytovych.furryworld.world.Settlements;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Residents that barbarians keep tied up in a captured settlement. When the wolves are gone, a player can untie them. Then
 * they move into the empty houses, and the place becomes an ordinary settlement again.
 */
@EventBusSubscriber(modid = FurryDimension.MOD_ID)
public final class Captives {
    /** Set in the structure files. */
    private static final String CAPTIVE_KEY = "furry_dimension:captive";
    private static final int SETTLEMENT_RADIUS = 64;
    private static final int THANKS = 3;

    private Captives() {
    }

    public static boolean isCaptive(Entity entity) {
        return entity instanceof ResidentEntity<?> resident && resident.isNoAi() && resident.getPersistentData().getBoolean(CAPTIVE_KEY);
    }

    @SubscribeEvent
    static void onTalk(PlayerInteractEvent.EntityInteract event) {
        if (event.getEntity() instanceof ServerPlayer player && isCaptive(event.getTarget())) {
            if (event.getHand() == InteractionHand.MAIN_HAND && !player.isSpectator()) {
                player.displayClientMessage(untie(player, (ResidentEntity<?>) event.getTarget()), true);
            }
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    /** Frees the resident if nobody can stop it, and returns what he says. */
    private static Component untie(ServerPlayer player, ResidentEntity<?> resident) {
        ServerLevel level = player.serverLevel();
        AABB surroundings = resident.getBoundingBox().inflate(ServerConfig.CAPTIVE_GUARD_RADIUS.get());
        int wolves = level.getEntitiesOfClass(WolfEntity.class, surroundings, WolfEntity::isAlive).size();
        if (wolves > 0) {
            return Component.translatable("message.furry_dimension.captive.guarded", wolves);
        }
        resident.setNoAi(false);
        resident.getPersistentData().remove(CAPTIVE_KEY);
        level.playSound(null, resident.blockPosition(), SoundEvents.LEASH_KNOT_BREAK, SoundSource.NEUTRAL, 1.0F, 1.0F);
        level.sendParticles(ParticleTypes.HEART, resident.getX(), resident.getY(1.1), resident.getZ(), 5, 0.4, 0.3, 0.4, 0.0);
        Settlements.findNearest(level, resident.blockPosition(), SETTLEMENT_RADIUS).ifPresent(stand -> {
            resident.settleAt(stand);
            Settlements.changeReputation(player, stand, ServerConfig.CAPTIVE_REPUTATION.get());
        });
        ModTriggers.FREE_CAPTIVE.get().trigger(player);
        return Component.translatable("message.furry_dimension.captive.freed." + (1 + resident.getRandom().nextInt(THANKS)));
    }

    /** Nobody answers at the stand while the residents are tied up. */
    @SubscribeEvent
    static void onUseStand(PlayerInteractEvent.RightClickBlock event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getLevel().getBlockState(event.getPos()).is(ModBlocks.SETTLEMENT_STAND.get())
                && !findCaptives(player.serverLevel(), event.getPos()).isEmpty()) {
            player.displayClientMessage(Component.translatable("message.furry_dimension.captive.stand"), true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static List<ResidentEntity<?>> findCaptives(ServerLevel level, BlockPos stand) {
        return (List) level.getEntitiesOfClass(ResidentEntity.class, new AABB(stand).inflate(SETTLEMENT_RADIUS), Captives::isCaptive);
    }

    /** The wolves need them alive. */
    @SubscribeEvent
    static void onChooseTarget(LivingChangeTargetEvent event) {
        if (event.getNewAboutToBeSetTarget() != null && isCaptive(event.getNewAboutToBeSetTarget())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    static void onDamage(LivingIncomingDamageEvent event) {
        if (isCaptive(event.getEntity()) && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            event.setCanceled(true);
        }
    }
}
