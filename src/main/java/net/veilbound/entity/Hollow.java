package net.veilbound.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.veilbound.effect.ModEffects;

/** Stands perfectly still whenever somebody looks at it. */
public class Hollow extends Monster {
    protected boolean watched = false;

    public Hollow(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 12;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 28.0)
                .add(Attributes.MOVEMENT_SPEED, 0.33)
                .add(Attributes.ATTACK_DAMAGE, 5.0)
                .add(Attributes.FOLLOW_RANGE, 40.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, false));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    protected boolean frozenByGaze() { return true; }
    protected boolean fearsDaylight() { return true; }

    @Override
    protected boolean isImmobile() {
        return watched || super.isImmobile();
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (watched) return false;
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity le) {
            le.addEffect(new MobEffectInstance(ModEffects.HAUNTING, 200));
        }
        return hit;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && level() instanceof ServerLevel sl) serverTick(sl);
    }

    protected void serverTick(ServerLevel sl) {
        watched = frozenByGaze() && isGazedAt();
        if (watched) getNavigation().stop();

        if (fearsDaylight() && tickCount % 20 == 0 && sl.isDay() && sl.canSeeSky(blockPosition()) && random.nextInt(3) == 0) {
            sl.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1, getZ(), 12, 0.3, 0.6, 0.3, 0.02);
            discard();
            return;
        }

        LivingEntity t = getTarget();
        if (!watched && t != null && tickCount % 40 == 0 && random.nextInt(6) == 0) {
            float d = distanceTo(t);
            if (d > 6 && d < 28) {
                Vec3 look = t.getLookAngle().multiply(1, 0, 1).normalize();
                if (randomTeleport(t.getX() - look.x * 2.5, t.getY(), t.getZ() - look.z * 2.5, true)) {
                    sl.sendParticles(ParticleTypes.SOUL, getX(), getY() + 1, getZ(), 10, 0.3, 0.6, 0.3, 0.03);
                }
            }
        }
        if (tickCount % 10 == 0) {
            sl.sendParticles(ParticleTypes.SOUL, getX(), getY() + 1.2, getZ(), 1, 0.3, 0.5, 0.3, 0.0);
        }
    }

    private boolean isGazedAt() {
        for (Player p : level().players()) {
            if (p.isSpectator() || distanceToSqr(p) > 48 * 48) continue;
            Vec3 look = p.getViewVector(1.0F).normalize();
            Vec3 toMe = new Vec3(getX() - p.getX(), getEyeY() - p.getEyeY(), getZ() - p.getZ());
            double len = toMe.length();
            if (len < 1.0E-4) continue;
            if (look.dot(toMe.scale(1.0 / len)) > 0.92 && p.hasLineOfSight(this)) return true;
        }
        return false;
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.ENDERMAN_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource src) { return SoundEvents.ENDERMAN_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.ENDERMAN_DEATH; }
}
