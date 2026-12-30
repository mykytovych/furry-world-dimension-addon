package io.github.mykytovych.furrydimension.item;

import io.github.mykytovych.furrydimension.ServerConfig;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/** After a good cry everything is better: bad effects are gone, wounds heal, and nobody drowns for a while. */
public class ComfortingTearItem extends Item {
    private static final int TICKS_PER_SECOND = 20;

    public ComfortingTearItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel serverLevel) {
            List.copyOf(player.getActiveEffects()).stream().map(MobEffectInstance::getEffect)
                    .filter(effect -> effect.value().getCategory() == MobEffectCategory.HARMFUL).forEach(player::removeEffect);
            player.clearFire();
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, ServerConfig.TEAR_HEALING.get() * TICKS_PER_SECOND, 1));
            player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, ServerConfig.TEAR_BREATHING.get() * TICKS_PER_SECOND));
            level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.0F, 0.8F);
            serverLevel.sendParticles(ParticleTypes.SPLASH, player.getX(), player.getY(0.8), player.getZ(), 40, 0.4, 0.4, 0.4, 0.1);
            player.getCooldowns().addCooldown(stack, ServerConfig.TEAR_COOLDOWN.get() * TICKS_PER_SECOND);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("item.furry_dimension.comforting_tear.description").withStyle(ChatFormatting.GRAY));
    }
}
