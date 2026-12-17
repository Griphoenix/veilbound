package net.veilbound.effect;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.veilbound.Veilbound;

public class ModEffects {
    public static final Holder<MobEffect> HAUNTING = Registry.registerForHolder(
            BuiltInRegistries.MOB_EFFECT, Veilbound.id("haunting"), new HauntingEffect());

    public static void init() {}
}
