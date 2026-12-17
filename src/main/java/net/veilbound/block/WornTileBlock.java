package net.veilbound.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.veilbound.effect.ModEffects;
import net.veilbound.entity.ModEntities;
import net.veilbound.event.NightEvents;
import net.veilbound.item.ModItems;

public class WornTileBlock extends Block {
    public WornTileBlock(Properties props) {
        super(props);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (!(level instanceof ServerLevel sl) || !(entity instanceof ServerPlayer p)) return;
        if (p.isCreative() || p.isSpectator()) return;
        RandomSource r = level.getRandom();
        if (r.nextInt(70) != 0) return;

        level.destroyBlock(pos, false);
        int roll = r.nextInt(6);
        if (roll <= 1) {
            int n = 2 + r.nextInt(3);
            for (int i = 0; i < n; i++) {
                NightEvents.spawnNear(sl, ModEntities.HOLLOW, p.position(), 5, 10);
            }
            p.addEffect(new MobEffectInstance(ModEffects.HAUNTING, 600));
        } else if (roll == 2) {
            ItemEntity drop = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                    new ItemStack(ModItems.SHARD, 1 + r.nextInt(2)));
            level.addFreshEntity(drop);
        }
    }
}
