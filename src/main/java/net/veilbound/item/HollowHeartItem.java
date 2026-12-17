package net.veilbound.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class HollowHeartItem extends Item {
    public HollowHeartItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        AttributeInstance hp = player.getAttribute(Attributes.MAX_HEALTH);
        if (hp == null || hp.getBaseValue() >= 40.0) {
            if (!level.isClientSide) player.displayClientMessage(Component.translatable("msg.veilbound.heart_full"), true);
            return InteractionResultHolder.fail(stack);
        }
        if (!level.isClientSide && level instanceof ServerLevel sl) {
            hp.setBaseValue(hp.getBaseValue() + 2.0);
            player.heal(2.0f);
            if (!player.getAbilities().instabuild) stack.shrink(1);
            sl.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, player.getX(), player.getY() + 1, player.getZ(), 25, 0.4, 0.6, 0.4, 0.2);
            level.playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.6f, 0.7f);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
