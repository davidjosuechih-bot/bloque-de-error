package com.glitchplague;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModTabs {
    private ModTabs() {}

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, GlitchPlagueMod.MODID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.glitchplague"))
                    .icon(() -> new ItemStack(ModItems.GLITCH_SEED.get()))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.GLITCH_SEED.get());
                        output.accept(ModItems.TEXTURE_PATCH.get());
                        output.accept(ModItems.GLITCH_SPIDER_SPAWN_EGG.get());
                        output.accept(ModItems.GLITCH_ITEM.get());
                        output.accept(ModItems.GLITCH_CORE_ITEM.get());
                    })
                    .build());
}
