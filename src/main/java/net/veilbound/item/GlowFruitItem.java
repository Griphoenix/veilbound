package net.veilbound.item;

import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.veilbound.effect.ModEffects;

public class GlowFruitItem extends Item {
    private static final List<Holder<MobEffect>> POOL = List.of(
            MobEffects.NIGHT_VISION, MobEffects.MOVEMENT_SPEED, MobEffects.JUMP, MobEffects.REGENERATION,
            MobEffects.SLOW_FALLING, MobEffects.LUCK, MobEffects.GLOWING, MobEffects.LEVITATION);

    public GlowFruitItem(Properties props) {
        super(props.food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3f).alwaysEdible().build()));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide) {
            if (entity.getRandom().nextInt(6) == 0) {
                entity.addEffect(new MobEffectInstance(ModEffects.HAUNTING, 400));
            } else {
                Holder<MobEffect> e = POOL.get(entity.getRandom().nextInt(POOL.size()));
                int dur = e == MobEffects.LEVITATION ? 100 : 600 + entity.getRandom().nextInt(900);
                entity.addEffect(new MobEffectInstance(e, dur, 0));
            }
        }
        return super.finishUsingItem(stack, level, entity);
    }
}
