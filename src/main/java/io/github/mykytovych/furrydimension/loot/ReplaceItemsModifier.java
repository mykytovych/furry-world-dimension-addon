package io.github.mykytovych.furrydimension.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

/** Swaps items in the loot of others for local ones. The counts stay. */
public class ReplaceItemsModifier extends LootModifier {
    public static final MapCodec<ReplaceItemsModifier> CODEC = RecordCodecBuilder.mapCodec(instance -> codecStart(instance)
            .and(Codec.unboundedMap(BuiltInRegistries.ITEM.byNameCodec(), BuiltInRegistries.ITEM.byNameCodec()).fieldOf("items")
                    .forGetter(modifier -> modifier.items))
            .apply(instance, ReplaceItemsModifier::new));

    private final Map<Item, Item> items;

    public ReplaceItemsModifier(Optional<Holder<LootItemCondition>> condition, int priority, Map<Item, Item> items) {
        super(condition, priority);
        this.items = items;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        loot.replaceAll(stack -> items.containsKey(stack.getItem()) ? new ItemStack(items.get(stack.getItem()), stack.getCount()) : stack);
        return loot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
