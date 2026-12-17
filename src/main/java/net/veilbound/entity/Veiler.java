package net.veilbound.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.veilbound.event.NightEvents;

public class Veiler extends Hollow {
    private final ServerBossEvent bossEvent = new ServerBossEvent(getDisplayName(),
            BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_6);
    private Vec3 strikePos = null;
    private int strikeTimer = 0;

    public Veiler(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 250;
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createBossAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 220.0)
                .add(Attributes.MOVEMENT_SPEED, 0.30)
                .add(Attributes.ATTACK_DAMAGE, 11.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
                .add(Attributes.FOLLOW_RANGE, 48.0);
    }

    @Override protected boolean frozenByGaze() { return false; }
    @Override protected boolean fearsDaylight() { return false; }
    @Override public boolean removeWhenFarAway(double d) { return false; }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bossEvent.removePlayer(player);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        bossEvent.setProgress(getHealth() / getMaxHealth());
    }

    @Override
    protected void serverTick(ServerLevel sl) {
        super.serverTick(sl);

        // Telegraphed strike
        if (strikeTimer > 0 && strikePos != null) {
            strikeTimer--;
            for (int i = 0; i < 10; i++) {
                double a = i * Math.PI / 5 + tickCount * 0.2;
                sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, strikePos.x + Math.cos(a) * 3, strikePos.y + 0.2,
                        strikePos.z + Math.sin(a) * 3, 1, 0, 0, 0, 0);
            }
            if (strikeTimer == 0) {
                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(sl);
                if (bolt != null) {
                    bolt.moveTo(strikePos.x, strikePos.y, strikePos.z);
                    bolt.setVisualOnly(true);
                    sl.addFreshEntity(bolt);
                }
                for (Player p : sl.players()) {
                    if (p.distanceToSqr(strikePos) < 3.6 * 3.6) {
                        p.hurt(damageSources().magic(), 9.0f);
                        p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 140, 0));
                    }
                }
                strikePos = null;
            }
        }

        LivingEntity t = getTarget();
        if (t == null) return;
        boolean enraged = getHealth() < getMaxHealth() * 0.5f;
        int period = enraged ? 90 : 150;

        if (tickCount % period == 0
                && sl.getEntitiesOfClass(Hollow.class, getBoundingBox().inflate(24)).size() < 7) {
            for (int i = 0; i < 2; i++) NightEvents.spawnNear(sl, ModEntities.HOLLOW, position(), 3, 6);
            sl.sendParticles(ParticleTypes.SOUL, getX(), getY() + 1.5, getZ(), 30, 1.0, 1.0, 1.0, 0.05);
        }
        if (tickCount % (period + 37) == 0 && strikeTimer == 0) {
            strikePos = t.position();
            strikeTimer = 30;
        }
        if (enraged && tickCount % 200 == 0) {
            for (Player p : sl.players()) {
                if (p.distanceToSqr(this) < 20 * 20) p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 160, 0));
            }
        }
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.WITHER_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource src) { return SoundEvents.WITHER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.WITHER_DEATH; }
}
