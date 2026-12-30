package io.github.mykytovych.furrydimension.item;

import io.github.mykytovych.furrydimension.ServerConfig;
import io.github.mykytovych.furrydimension.entity.ChieftainEntity;
import io.github.mykytovych.furryworld.entity.WolfEntity;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/** The horn of the chieftain. When barbarians hear it, they lose heart: they become slow and weak and can be seen through walls. */
public class ChieftainHornItem extends Item {
    private static final int TICKS_PER_SECOND = 20;

    public ChieftainHornItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            level.playSound(null, player.blockPosition(), SoundEvents.RAID_HORN.value(), SoundSource.PLAYERS, 48.0F, 1.3F);
            int duration = ServerConfig.HORN_DURATION.get() * TICKS_PER_SECOND;
            for (WolfEntity wolf : level.getEntitiesOfClass(WolfEntity.class, player.getBoundingBox().inflate(ServerConfig.HORN_RADIUS.get()),
                    wolf -> !(wolf instanceof ChieftainEntity))) {
                wolf.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, duration, 1), player);
                wolf.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, duration, 1), player);
                wolf.addEffect(new MobEffectInstance(MobEffects.GLOWING, duration), player);
            }
            player.getCooldowns().addCooldown(stack, ServerConfig.HORN_COOLDOWN.get() * TICKS_PER_SECOND);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("item.furry_dimension.chieftain_horn.description").withStyle(ChatFormatting.GRAY));
    }
}
