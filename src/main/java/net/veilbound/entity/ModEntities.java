package net.veilbound.entity;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.veilbound.Veilbound;

public class ModEntities {
    public static final EntityType<Hollow> HOLLOW = reg("hollow",
            EntityType.Builder.of(Hollow::new, MobCategory.MONSTER).sized(0.6f, 1.95f).clientTrackingRange(10));
    public static final EntityType<Veiler> VEILER = reg("veiler",
            EntityType.Builder.of(Veiler::new, MobCategory.MONSTER).sized(0.9f, 2.9f).fireImmune().clientTrackingRange(12));
    public static final EntityType<Glimmer> GLIMMER = reg("glimmer",
            EntityType.Builder.of(Glimmer::new, MobCategory.AMBIENT).sized(0.4f, 0.7f).clientTrackingRange(8));

    private static <T extends Entity> EntityType<T> reg(String name, EntityType.Builder<T> builder) {
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, Veilbound.id(name), builder.build(name));
    }

    public static void init() {
        FabricDefaultAttributeRegistry.register(HOLLOW, Hollow.createAttributes());
        FabricDefaultAttributeRegistry.register(VEILER, Veiler.createBossAttributes());
        FabricDefaultAttributeRegistry.register(GLIMMER, Glimmer.createAttributes());
    }
}
