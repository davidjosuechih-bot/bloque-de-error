package com.glitchplague;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    private ModItems() {}

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, GlitchPlagueMod.MODID);

    public static final RegistryObject<Item> GLITCH_SEED = ITEMS.register("glitch_seed",
            () -> new GlitchSeedItem(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> TEXTURE_PATCH = ITEMS.register("texture_patch",
            () -> new TexturePatchItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> GLITCH_SPIDER_SPAWN_EGG = ITEMS.register("glitch_spider_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.GLITCH_SPIDER, 0xFF00FF, 0x12001A, new Item.Properties()));

    public static final RegistryObject<Item> GLITCH_ITEM = ITEMS.register("glitch",
            () -> new BlockItem(ModBlocks.GLITCH.get(), new Item.Properties()));

    public static final RegistryObject<Item> GLITCH_CORE_ITEM = ITEMS.register("glitch_core",
            () -> new BlockItem(ModBlocks.GLITCH_CORE.get(), new Item.Properties()));
}
