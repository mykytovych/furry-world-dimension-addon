package io.github.mykytovych.furrydimension.entity;

import io.github.mykytovych.furrydimension.ServerConfig;
import io.github.mykytovych.furryworld.entity.WolfEntity;
import io.github.mykytovych.furryworld.registry.ModEntities;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;

/** The leader of the barbarians. He guards his den, runs into his enemies and calls the pack when he gets hurt. */
public class ChieftainEntity extends WolfEntity {
    private static final String DEN_KEY = "Den";
    private static final String HOWLS_KEY = "Howls";
    private static final int TICKS_PER_SECOND = 20;
    /** He calls the pack after losing one third of his health and once more after two thirds. */
    private static final int HOWLS = 2;
    private static final int DEN_RADIUS = 14;
    /** Who runs away this far from the den is safe. */
    private static final int CHASE_RADIUS = 32;
    private static final int PACK_SPREAD = 5;
    private static final int PACK_ATTEMPTS = 20;

    private final ServerBossEvent bossBar = new ServerBossEvent(getDisplayName(), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_6);
    /** The place he guards. */
    @Nullable
    private BlockPos den;
    private int howls;

    public ChieftainEntity(EntityType<? extends ChieftainEntity> type, Level level) {
        super(type, level);
        xpReward = 50;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 120.0)
                .add(Attributes.ARMOR, 6.0)
                .add(Attributes.ATTACK_DAMAGE, 8.0)
                .add(Attributes.ATTACK_KNOCKBACK, 1.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.7)
                .add(Attributes.STEP_HEIGHT, 1.0)
                .add(Attributes.MOVEMENT_SPEED, 0.27);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(0, new ChargeGoal(this));
        goalSelector.addGoal(2, new MoveTowardsRestrictionGoal(this, 0.8));
    }

    @Override
    public void onAddedToLevel() {
        super.onAddedToLevel();
        if (!level().isClientSide()) {
            boolean healthy = getHealth() >= getMaxHealth();
            getAttribute(Attributes.MAX_HEALTH).setBaseValue(ServerConfig.CHIEFTAIN_HEALTH.get());
            getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(ServerConfig.CHIEFTAIN_DAMAGE.get());
            if (healthy) {
                setHealth(getMaxHealth());
            }
            if (den == null) {
                den = blockPosition();
            }
            restrictTo(den, DEN_RADIUS);
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        bossBar.setProgress(getHealth() / getMaxHealth());
        if (tickCount % TICKS_PER_SECOND != 0) {
            return;
        }
        updateBossBar();
        if (getTarget() != null && den != null && !den.closerToCenterThan(getTarget().position(), CHASE_RADIUS)) {
            setTarget(null);
        }
        if (getTarget() == null) {
            heal(1.0F);
        } else if (howls < HOWLS && getHealth() < getMaxHealth() * (HOWLS - howls) / (HOWLS + 1.0F)) {
            howls++;
            callPack();
        }
    }

    /** Only players in the den see the bar, not those who walk above it. */
    private void updateBossBar() {
        List<ServerPlayer> nearby = ((ServerLevel) level()).getPlayers(player -> getTarget() != null && player.isAlive() && closerThan(player, CHASE_RADIUS));
        List.copyOf(bossBar.getPlayers()).stream().filter(player -> !nearby.contains(player)).forEach(bossBar::removePlayer);
        nearby.forEach(bossBar::addPlayer);
    }

    private void callPack() {
        ServerLevel level = (ServerLevel) level();
        playSound(SoundEvents.WOLF_HOWL, 3.0F, 0.6F);
        level.sendParticles(ParticleTypes.ANGRY_VILLAGER, getX(), getEyeY() + 0.6, getZ(), 8, 0.6, 0.4, 0.6, 0.0);
        for (int i = 0; i < ServerConfig.CHIEFTAIN_PACK_SIZE.get(); i++) {
            WolfEntity wolf = ModEntities.WOLF.get().create(level);
            BlockPos pos = findPlace(level, wolf);
            wolf.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, getRandom().nextFloat() * 360.0F, 0.0F);
            wolf.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.REINFORCEMENT, null);
            wolf.setTarget(getTarget());
            level.addFreshEntity(wolf);
            level.sendParticles(ParticleTypes.POOF, wolf.getX(), wolf.getY(0.5), wolf.getZ(), 12, 0.3, 0.5, 0.3, 0.02);
        }
    }

    private BlockPos findPlace(ServerLevel level, WolfEntity wolf) {
        for (int attempt = 0; attempt < PACK_ATTEMPTS; attempt++) {
            BlockPos pos = blockPosition().offset(Mth.nextInt(getRandom(), -PACK_SPREAD, PACK_SPREAD), 0, Mth.nextInt(getRandom(), -PACK_SPREAD, PACK_SPREAD));
            if (level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)
                    && level.noCollision(wolf, wolf.getBoundingBox().move(pos.getBottomCenter().subtract(wolf.position())))) {
                return pos;
            }
        }
        return blockPosition();
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        bossBar.removeAllPlayers();
    }

    @Override
    public void setCustomName(@Nullable Component name) {
        super.setCustomName(name);
        bossBar.setName(getDisplayName());
    }

    /** He is not one of many: he stays even when nobody is around. */
    @Override
    public boolean requiresCustomPersistence() {
        return true;
    }

    @Override
    public boolean canUsePortal(boolean allowPassengers) {
        return false;
    }

    @Override
    protected ResourceKey<LootTable> getDefaultLootTable() {
        return getType().getDefaultLootTable();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt(HOWLS_KEY, howls);
        if (den != null) {
            tag.put(DEN_KEY, NbtUtils.writeBlockPos(den));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        howls = tag.getInt(HOWLS_KEY);
        den = NbtUtils.readBlockPos(tag, DEN_KEY).orElse(null);
        bossBar.setName(getDisplayName());
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.7F;
    }
}
