package com.glitchplague;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** Semilla Glitch: usala sobre un bloque para iniciar la plaga. */
public class GlitchSeedItem extends Item {

    public GlitchSeedItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.sidedSuccess(true);
        }
        PlagueManager.start(serverLevel, ctx.getClickedPos());

        Player player = ctx.getPlayer();
        if (player != null) {
            player.displayClientMessage(Component.translatable("message.glitchplague.started"), true);
            if (!player.getAbilities().instabuild) {
                ctx.getItemInHand().shrink(1);
            }
        }
        return InteractionResult.CONSUME;
    }
}
