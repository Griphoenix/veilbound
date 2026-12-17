package net.veilbound.block;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.veilbound.Veilbound;

public class ModBlocks {
    public static final Block ALTAR = reg("altar", new AltarBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_BLACK).strength(8f, 1200f).requiresCorrectToolForDrops()
            .sound(SoundType.DEEPSLATE_BRICKS).lightLevel(s -> s.getValue(AltarBlock.CHARGE) * 4)));
    public static final Block ECHO_ORE = reg("echo_ore", new DropExperienceBlock(UniformInt.of(2, 5),
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(3.5f, 3f)
                    .requiresCorrectToolForDrops().sound(SoundType.AMETHYST).lightLevel(s -> 4)));
    public static final Block WORN_TILE = reg("worn_tile", new WornTileBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.DEEPSLATE).strength(1.5f, 4f).sound(SoundType.DEEPSLATE_TILES)));

    private static Block reg(String name, Block block) {
        return Registry.register(BuiltInRegistries.BLOCK, Veilbound.id(name), block);
    }

    public static void init() {}
}
