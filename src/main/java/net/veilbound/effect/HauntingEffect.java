package net.veilbound.effect;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.veilbound.entity.ModEntities;
import net.veilbound.event.NightEvents;

public class HauntingEffect extends MobEffect {
    public HauntingEffect() {
        super(MobEffectCategory.HARMFUL, 0x4A3B6B);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (!(entity.level() instanceof ServerLevel sl)) return true;
        RandomSource r = entity.getRandom();
        if (r.nextInt(8) == 0) {
            sl.sendParticles(ParticleTypes.SOUL, entity.getX(), entity.getY() + 1.0, entity.getZ(), 1, 0.4, 0.6, 0.4, 0.01);
        }
        if (entity instanceof ServerPlayer p && !p.isCreative() && !p.isSpectator()) {
            if (r.nextInt(500) == 0) {
                p.playNotifySound(SoundEvents.ENDERMAN_STARE, SoundSource.AMBIENT, 0.7f, 0.4f + r.nextFloat() * 0.4f);
            }
            if (r.nextInt(1400) == 0) {
                NightEvents.spawnNear(sl, ModEntities.HOLLOW, p.position(), 7, 12);
            }
        }
        return true;
    }
}
