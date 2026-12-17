package net.veilbound.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.veilbound.effect.ModEffects;

public class WhisperBladeItem extends SwordItem {
    public WhisperBladeItem(Properties props) {
        super(Tiers.DIAMOND, props.attributes(SwordItem.createAttributes(Tiers.DIAMOND, 4, -2.2f)));
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean r = super.hurtEnemy(stack, target, attacker);
        if (target.level() instanceof ServerLevel sl && attacker.getRandom().nextFloat() < 0.2f) {
            target.addEffect(new MobEffectInstance(ModEffects.HAUNTING, 120));
            target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 120));
            sl.sendParticles(ParticleTypes.SOUL, target.getX(), target.getY() + 1, target.getZ(), 8, 0.3, 0.5, 0.3, 0.03);
        }
        return r;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.pass(stack);
        Vec3 look = player.getLookAngle();
        player.setDeltaMovement(look.x * 1.4, Math.max(look.y, 0.15) + 0.1, look.z * 1.4);
        player.hurtMarked = true;
        player.fallDistance = 0;
        player.getCooldowns().addCooldown(this, 80);
        if (!level.isClientSide && level instanceof ServerLevel sl) {
            stack.hurtAndBreak(3, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
            sl.sendParticles(ParticleTypes.SOUL, player.getX(), player.getY() + 1, player.getZ(), 14, 0.3, 0.5, 0.3, 0.04);
            level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8f, 1.4f);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
