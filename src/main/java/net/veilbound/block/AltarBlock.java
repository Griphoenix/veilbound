package net.veilbound.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.veilbound.entity.ModEntities;
import net.veilbound.entity.Veiler;
import net.veilbound.item.ModItems;

public class AltarBlock extends Block {
    public static final IntegerProperty CHARGE = IntegerProperty.create("charge", 0, 3);

    public AltarBlock(Properties props) {
        super(props);
        registerDefaultState(stateDefinition.any().setValue(CHARGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CHARGE);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            player.displayClientMessage(Component.translatable("msg.veilbound.altar_idle"), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(ModItems.SHARD)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide || !(level instanceof ServerLevel sl)) return ItemInteractionResult.SUCCESS;

        int charge = state.getValue(CHARGE);
        if (charge < 3) {
            if (!player.getAbilities().instabuild) stack.shrink(1);
            level.setBlock(pos, state.setValue(CHARGE, charge + 1), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1.0f, 0.6f + 0.25f * charge);
            sl.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 10, 0.2, 0.2, 0.2, 0.02);
            return ItemInteractionResult.CONSUME;
        }

        long t = level.getDayTime() % 24000L;
        boolean night = t >= 13000L && t < 23000L;
        if (!night) {
            player.displayClientMessage(Component.translatable("msg.veilbound.altar_day"), true);
            level.playSound(null, pos, SoundEvents.SCULK_CLICKING, SoundSource.BLOCKS, 1.0f, 0.5f);
            return ItemInteractionResult.CONSUME;
        }
        if (!sl.getEntitiesOfClass(Veiler.class, new AABB(pos).inflate(64)).isEmpty()) {
            player.displayClientMessage(Component.translatable("msg.veilbound.altar_busy"), true);
            return ItemInteractionResult.CONSUME;
        }

        if (!player.getAbilities().instabuild) stack.shrink(1);
        level.setBlock(pos, state.setValue(CHARGE, 0), Block.UPDATE_ALL);
        RandomSource r = level.getRandom();
        for (int i = 0; i < 4; i++) {
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(sl);
            if (bolt != null) {
                double a = i * Math.PI / 2;
                bolt.moveTo(pos.getX() + 0.5 + Math.cos(a) * 5, pos.getY(), pos.getZ() + 0.5 + Math.sin(a) * 5);
                bolt.setVisualOnly(true);
                sl.addFreshEntity(bolt);
            }
        }
        level.playSound(null, pos, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 0.9f, 0.6f);
        ModEntities.VEILER.spawn(sl, pos.above(2), MobSpawnType.EVENT);
        for (ServerPlayer p : sl.players()) {
            if (p.distanceToSqr(pos.getX(), pos.getY(), pos.getZ()) < 40 * 40) {
                p.displayClientMessage(Component.translatable("msg.veilbound.altar_wake"), true);
                p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 120, 0));
            }
        }
        return ItemInteractionResult.CONSUME;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        int c = state.getValue(CHARGE);
        if (c > 0 && random.nextInt(6 - c) == 0) {
            level.addParticle(ParticleTypes.END_ROD, pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.6,
                    pos.getY() + 1.05, pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.6, 0, 0.03, 0);
        }
    }
}
