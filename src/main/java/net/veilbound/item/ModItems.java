package net.veilbound.item;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.veilbound.Veilbound;
import net.veilbound.block.ModBlocks;
import net.veilbound.entity.ModEntities;

public class ModItems {
    public static final Item SHARD = reg("shard", new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final Item HOLLOW_HEART = reg("hollow_heart", new HollowHeartItem(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));
    public static final Item WHISPER_BLADE = reg("whisper_blade", new WhisperBladeItem(new Item.Properties().rarity(Rarity.RARE)));
    public static final Item CLOSED_EYE = reg("closed_eye", new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final Item MUTE_BELL = reg("mute_bell", new MuteBellItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final Item GLOW_FRUIT = reg("glow_fruit", new GlowFruitItem(new Item.Properties()));

    public static final Item ALTAR = reg("altar", new BlockItem(ModBlocks.ALTAR, new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final Item ECHO_ORE = reg("echo_ore", new BlockItem(ModBlocks.ECHO_ORE, new Item.Properties()));
    public static final Item WORN_TILE = reg("worn_tile", new BlockItem(ModBlocks.WORN_TILE, new Item.Properties()));

    public static final Item HOLLOW_EGG = reg("hollow_spawn_egg", new SpawnEggItem(ModEntities.HOLLOW, 0x1C1B24, 0xBFE9FF, new Item.Properties()));
    public static final Item VEILER_EGG = reg("veiler_spawn_egg", new SpawnEggItem(ModEntities.VEILER, 0x2A1245, 0xFFD36B, new Item.Properties()));
    public static final Item GLIMMER_EGG = reg("glimmer_spawn_egg", new SpawnEggItem(ModEntities.GLIMMER, 0x9FFFEA, 0xFFFFFF, new Item.Properties()));

    public static final CreativeModeTab TAB = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Veilbound.id("main"),
            FabricItemGroup.builder()
                    .title(Component.translatable("itemGroup.veilbound.main"))
                    .icon(() -> new ItemStack(SHARD))
                    .displayItems((params, out) -> {
                        out.accept(SHARD); out.accept(ECHO_ORE); out.accept(ALTAR); out.accept(WORN_TILE);
                        out.accept(WHISPER_BLADE); out.accept(CLOSED_EYE); out.accept(MUTE_BELL);
                        out.accept(GLOW_FRUIT); out.accept(HOLLOW_HEART);
                        out.accept(HOLLOW_EGG); out.accept(VEILER_EGG); out.accept(GLIMMER_EGG);
                    }).build());

    private static Item reg(String name, Item item) {
        return Registry.register(BuiltInRegistries.ITEM, Veilbound.id(name), item);
    }

    public static void init() {}
}
