package com.example.magicmod;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class MagicWandItem extends Item {

    public MagicWandItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        // Auf dem Client nur die Animation zeigen, die Logik läuft auf dem Server
        if (level.isClientSide()) {
            return InteractionResultHolder.success(stack);
        }

        ServerPlayer serverPlayer = (ServerPlayer) player;
        ServerLevel serverLevel = (ServerLevel) level;

        // Shift + Rechtsklick: nächsten Zauber auswählen
        if (player.isShiftKeyDown()) {
            int next = (ManaHelper.getSpellIndex(player) + 1) % Spell.values().length;
            ManaHelper.setSpellIndex(player, next);
            ManaHelper.showStatus(serverPlayer);
            return InteractionResultHolder.success(stack);
        }

        // Rechtsklick: Zauber wirken
        Spell spell = Spell.byIndex(ManaHelper.getSpellIndex(player));

        if (!player.isCreative() && !ManaHelper.consume(player, spell.cost)) {
            serverPlayer.displayClientMessage(Component.literal("Nicht genug Mana!"), true);
            return InteractionResultHolder.fail(stack);
        }

        spell.cast(serverLevel, serverPlayer);
        player.getCooldowns().addCooldown(this, 10);
        ManaHelper.showStatus(serverPlayer);
        return InteractionResultHolder.success(stack);
    }
}
