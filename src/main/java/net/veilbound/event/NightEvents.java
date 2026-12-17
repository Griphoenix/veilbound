package net.veilbound.event;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.veilbound.effect.ModEffects;
import net.veilbound.entity.ModEntities;
import net.veilbound.item.ModItems;

public final class NightEvents {
    private NightEvents() {}

    public static void init() {
        ServerTickEvents.END_WORLD_TICK.register(NightEvents::onWorldTick);
    }

    private static void onWorldTick(ServerLevel level) {
        if (level.dimension() != Level.OVERWORLD) return;
        if (level.getDayTime() % 24000L != 13200L) return;
        if (level.players().isEmpty()) return;

        int roll = level.getRandom().nextInt(100);
        if (roll < 35) return;                 // a night like any other
        else if (roll < 55) starFall(level, true);
        else if (roll < 75) whispers(level, true);
        else if (roll < 88) glimmers(level);
        else if (roll < 96) silence(level);
        else {                                  // rare
            for (ServerPlayer p : level.players()) p.displayClientMessage(Component.translatable("event.veilbound.converge"), true);
            starFall(level, false);
            whispers(level, false);
        }
    }

    private static void tell(ServerLevel level, String key) {
        for (ServerPlayer p : level.players()) p.displayClientMessage(Component.translatable(key), true);
    }

    private static void starFall(ServerLevel level, boolean message) {
        if (message) tell(level, "event.veilbound.stars");
        RandomSource r = level.getRandom();
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator()) continue;
            int count = 3 + r.nextInt(4);
            for (int i = 0; i < count; i++) {
                double a = r.nextDouble() * Math.PI * 2;
                double d = 10 + r.nextInt(38);
                int x = Mth.floor(p.getX() + Math.cos(a) * d);
                int z = Mth.floor(p.getZ() + Math.sin(a) * d);
                int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) + 40 + r.nextInt(30);
                ItemEntity item = new ItemEntity(level, x + 0.5, y, z + 0.5, new ItemStack(ModItems.SHARD));
                item.setGlowingTag(true);
                item.setDeltaMovement(0, -0.2, 0);
                level.addFreshEntity(item);
            }
            level.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.AMBIENT, 2.0f, 0.6f);
        }
    }

    private static void whispers(ServerLevel level, boolean message) {
        if (message) tell(level, "event.veilbound.whispers");
        RandomSource r = level.getRandom();
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator()) continue;
            p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 200, 0));
            p.playNotifySound(SoundEvents.ENDERMAN_STARE, SoundSource.AMBIENT, 1.0f, 0.5f);
            int n = 2 + r.nextInt(3);
            for (int i = 0; i < n; i++) spawnNear(level, ModEntities.HOLLOW, p.position(), 14, 24);
        }
    }

    private static void glimmers(ServerLevel level) {
        tell(level, "event.veilbound.glimmers");
        RandomSource r = level.getRandom();
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator()) continue;
            int n = 3 + r.nextInt(3);
            for (int i = 0; i < n; i++) spawnNear(level, ModEntities.GLIMMER, p.position(), 6, 16);
        }
    }

    private static void silence(ServerLevel level) {
        tell(level, "event.veilbound.silence");
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator()) continue;
            p.addEffect(new MobEffectInstance(ModEffects.HAUNTING, 1200));
            spawnNear(level, ModEntities.HOLLOW, p.position(), 24, 34);
        }
    }

    /** Tries to spawn a mob near a point, on any solid floor (surface or cave). */
    public static Mob spawnNear(ServerLevel level, EntityType<? extends Mob> type, Vec3 center, int min, int max) {
        RandomSource r = level.getRandom();
        for (int i = 0; i < 12; i++) {
            double a = r.nextDouble() * Math.PI * 2;
            double d = min + r.nextInt(Math.max(1, max - min + 1));
            int x = Mth.floor(center.x + Math.cos(a) * d);
            int z = Mth.floor(center.z + Math.sin(a) * d);
            for (int dy : new int[]{0, 1, -1, 2, -2, 3}) {
                BlockPos pos = new BlockPos(x, Mth.floor(center.y) + dy, z);
                if (level.getBlockState(pos).isAir() && level.getBlockState(pos.above()).isAir()
                        && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)) {
                    Mob m = type.spawn(level, pos, MobSpawnType.EVENT);
                    if (m != null) return m;
                }
            }
        }
        return null;
    }
}
