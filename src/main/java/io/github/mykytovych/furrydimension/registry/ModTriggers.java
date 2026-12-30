package io.github.mykytovych.furrydimension.registry;

import io.github.mykytovych.furrydimension.FurryDimension;
import net.minecraft.advancements.triggers.CriterionTrigger;
import net.minecraft.advancements.triggers.PlayerTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Things players do in the dimension that vanilla advancements cannot notice. */
public final class ModTriggers {
    public static final DeferredRegister<CriterionTrigger<?>> TYPES = DeferredRegister.create(Registries.TRIGGER_TYPE, FurryDimension.MOD_ID);

    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> OPEN_PORTAL = TYPES.register("open_portal", PlayerTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> OPEN_TEMPLE = TYPES.register("open_temple", PlayerTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> FREE_CAPTIVE = TYPES.register("free_captive", PlayerTrigger::new);

    private ModTriggers() {
    }
}
