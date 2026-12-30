package io.github.mykytovych.furrydimension.entity;

import java.util.EnumSet;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

/** He stops, growls and then runs straight ahead. Players who watch him have time to step aside. */
class ChargeGoal extends Goal {
    private static final double MIN_DISTANCE = 5.0;
    private static final double MAX_DISTANCE = 14.0;
    private static final int GROWL_TICKS = 18;
    private static final int RUN_TICKS = 14;
    private static final int COOLDOWN_TICKS = 120;
    private static final double SPEED = 0.85;
    private static final double KNOCKBACK = 1.2;

    private final ChieftainEntity chieftain;
    private Vec3 direction = Vec3.ZERO;
    private int ticks;
    private int nextTick;

    ChargeGoal(ChieftainEntity chieftain) {
        this.chieftain = chieftain;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = chieftain.getTarget();
        return target != null && target.isAlive() && chieftain.tickCount >= nextTick && chieftain.onGround()
                && !chieftain.closerThan(target, MIN_DISTANCE) && chieftain.closerThan(target, MAX_DISTANCE) && chieftain.hasLineOfSight(target);
    }

    @Override
    public boolean canContinueToUse() {
        return ticks < GROWL_TICKS + RUN_TICKS;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        ticks = 0;
        chieftain.getNavigation().stop();
        chieftain.playSound(SoundEvents.RAVAGER_ROAR, 1.2F, 1.3F);
    }

    @Override
    public void stop() {
        nextTick = chieftain.tickCount + COOLDOWN_TICKS;
    }

    @Override
    public void tick() {
        ticks++;
        LivingEntity target = chieftain.getTarget();
        if (ticks <= GROWL_TICKS) {
            if (target != null) {
                chieftain.getLookControl().setLookAt(target, 30.0F, 30.0F);
                direction = target.position().subtract(chieftain.position()).multiply(1.0, 0.0, 1.0).normalize();
            }
            sendDust(3);
            return;
        }
        chieftain.setDeltaMovement(direction.x * SPEED, chieftain.getDeltaMovement().y, direction.z * SPEED);
        sendDust(5);
        for (LivingEntity victim : chieftain.level().getEntitiesOfClass(LivingEntity.class, chieftain.getBoundingBox().inflate(0.5),
                entity -> entity == target && entity.isAlive())) {
            chieftain.doHurtTarget((ServerLevel) chieftain.level(), victim);
            victim.knockback(KNOCKBACK, -direction.x, -direction.z, chieftain.damageSources().mobAttack(chieftain), 0.0F);
            ticks = GROWL_TICKS + RUN_TICKS;
        }
        if (chieftain.horizontalCollision) {
            ticks = GROWL_TICKS + RUN_TICKS;
        }
    }

    private void sendDust(int count) {
        ((ServerLevel) chieftain.level()).sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, chieftain.getX(), chieftain.getY() + 0.1, chieftain.getZ(),
                count, 0.4, 0.05, 0.4, 0.01);
    }
}
