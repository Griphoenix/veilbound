package net.veilbound.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.veilbound.entity.Glimmer;
import net.veilbound.entity.Hollow;

public class MuteBellItem extends Item {
    public MuteBellItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.pass(stack);
        player.getCooldowns().addCooldown(this, 600);
        if (!level.isClientSide) {
            AABB box = player.getBoundingBox().inflate(28);
            for (Hollow h : level.getEntitiesOfClass(Hollow.class, box)) h.setTarget(player);
            for (Glimmer g : level.getEntitiesOfClass(Glimmer.class, box)) {
                g.addEffect(new MobEffectInstance(MobEffects.GLOWING, 300, 0));
            }
            level.playSound(null, player.blockPosition(), SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 2.0f, 0.5f);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
