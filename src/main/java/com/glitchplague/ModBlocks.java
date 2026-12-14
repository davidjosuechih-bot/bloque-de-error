package com.glitchplague;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    private ModBlocks() {}

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, GlitchPlagueMod.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, GlitchPlagueMod.MODID);

    /** Bloque de textura corrupta: se propaga y recuerda el bloque original. */
    public static final RegistryObject<Block> GLITCH = BLOCKS.register("glitch",
            () -> new GlitchBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_MAGENTA)
                    .strength(1.5f, 6.0f)
                    .sound(SoundType.AMETHYST)
                    .lightLevel(state -> 8)
                    .emissiveRendering((state, getter, pos) -> true)));

    /** Nucleo brillante: se usa para los ojos de la arana. */
    public static final RegistryObject<Block> GLITCH_CORE = BLOCKS.register("glitch_core",
            () -> new GlitchCoreBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW)
                    .strength(4.0f, 9.0f)
                    .sound(SoundType.AMETHYST)
                    .lightLevel(state -> 14)
                    .emissiveRendering((state, getter, pos) -> true)));

    public static final RegistryObject<BlockEntityType<GlitchBlockEntity>> GLITCH_BE =
            BLOCK_ENTITIES.register("glitch",
                    () -> BlockEntityType.Builder.of(GlitchBlockEntity::new, GLITCH.get()).build(null));
}
