package com.glitchplague;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Guarda el bloque que existia antes de ser corrompido, para poder curarlo. */
public class GlitchBlockEntity extends BlockEntity {
    private BlockState original = Blocks.AIR.defaultBlockState();

    public GlitchBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.GLITCH_BE.get(), pos, state);
    }

    public BlockState getOriginal() {
        return original;
    }

    public void setOriginal(BlockState state) {
        this.original = state;
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Original", NbtUtils.writeBlockState(original));
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("Original")) {
            original = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), tag.getCompound("Original"));
        }
    }
}
