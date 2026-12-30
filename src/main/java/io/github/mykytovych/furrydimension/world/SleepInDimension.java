package io.github.mykytovych.furrydimension.world;

import io.github.mykytovych.furrydimension.FurryDimension;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.SleepFinishedTimeEvent;

/**
 * Lets the night pass when everybody sleeps in the furry dimension. The time and the weather belong to the Overworld, and the
 * game ignores changes of them from other dimensions.
 */
@EventBusSubscriber(modid = FurryDimension.MOD_ID)
final class SleepInDimension {
    private SleepInDimension() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void onSleepFinished(SleepFinishedTimeEvent event) {
        if (event.getLevel() instanceof ServerLevel level && level.dimension() == ModDimensions.FURRY_DIMENSION) {
            ServerLevel overworld = level.getServer().overworld();
            overworld.setDayTime(event.getNewTime());
            if (overworld.isRaining() && level.getGameRules().getBoolean(GameRules.RULE_WEATHER_CYCLE)) {
                overworld.setWeatherParameters(0, 0, false, false);
            }
        }
    }
}
