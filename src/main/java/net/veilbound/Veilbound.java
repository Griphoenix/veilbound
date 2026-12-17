package net.veilbound;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.veilbound.effect.ModEffects;
import net.veilbound.entity.ModEntities;
import net.veilbound.event.NightEvents;
import net.veilbound.item.ModItems;
import net.veilbound.block.ModBlocks;

public class Veilbound implements ModInitializer {
    public static final String MOD_ID = "veilbound";

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ModEffects.init();
        ModBlocks.init();
        ModEntities.init();
        ModItems.init();

        // Natural spawns
        SpawnPlacements.register(ModEntities.HOLLOW, SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
        SpawnPlacements.register(ModEntities.GLIMMER, SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> level.getRawBrightness(pos, 0) < 8
                        && Mob.checkMobSpawnRules(type, level, reason, pos, random));
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(), MobCategory.MONSTER, ModEntities.HOLLOW, 6, 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(), MobCategory.AMBIENT, ModEntities.GLIMMER, 4, 1, 2);

        // World generation
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_ORES,
                ResourceKey.create(Registries.PLACED_FEATURE, id("echo_ore")));
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_ORES,
                ResourceKey.create(Registries.PLACED_FEATURE, id("worn_tiles")));

        NightEvents.init();

        // Relic tick: held in the off hand
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % 20 != 0) return;
            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                if (p.getOffhandItem().is(ModItems.CLOSED_EYE)) {
                    p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false, false));
                    p.removeEffect(ModEffects.HAUNTING);
                    p.causeFoodExhaustion(0.06f);
                }
            }
        });

        // Keep permanent max-health changes after death
        ServerPlayerEvents.COPY_FROM.register((oldP, newP, alive) -> {
            AttributeInstance o = oldP.getAttribute(Attributes.MAX_HEALTH);
            AttributeInstance n = newP.getAttribute(Attributes.MAX_HEALTH);
            if (o != null && n != null) n.setBaseValue(o.getBaseValue());
        });
    }
}
