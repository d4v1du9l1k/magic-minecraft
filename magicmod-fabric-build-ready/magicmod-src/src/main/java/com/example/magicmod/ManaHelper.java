package com.example.magicmod;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * Speichert Mana und den gewählten Zauber über die Fabric Data Attachment API
 * (wird automatisch mit dem Spieler gespeichert und beim Tod übernommen).
 * Die Anzeige läuft über die Action Bar, dadurch braucht es kein Netzwerk-Code.
 */
public class ManaHelper {
    public static final int MAX_MANA = 100;
    private static final int REGEN_AMOUNT = 2; // Mana pro Sekunde

    public static final AttachmentType<Integer> MANA = AttachmentRegistry.<Integer>builder()
            .persistent(Codec.INT)
            .copyOnDeath()
            .initializer(() -> MAX_MANA)
            .buildAndRegister(ResourceLocation.fromNamespaceAndPath(MagicMod.MOD_ID, "mana"));

    public static final AttachmentType<Integer> SPELL = AttachmentRegistry.<Integer>builder()
            .persistent(Codec.INT)
            .copyOnDeath()
            .initializer(() -> 0)
            .buildAndRegister(ResourceLocation.fromNamespaceAndPath(MagicMod.MOD_ID, "spell"));

    /** Erzwingt das Laden der Klasse, damit die Attachments beim Start registriert werden. */
    public static void init() {}

    public static int getMana(Player player) {
        return player.getAttachedOrCreate(MANA);
    }

    public static void setMana(Player player, int value) {
        player.setAttached(MANA, Math.max(0, Math.min(MAX_MANA, value)));
    }

    public static boolean consume(Player player, int amount) {
        int mana = getMana(player);
        if (mana < amount) return false;
        setMana(player, mana - amount);
        return true;
    }

    public static int getSpellIndex(Player player) {
        return player.getAttachedOrCreate(SPELL);
    }

    public static void setSpellIndex(Player player, int index) {
        player.setAttached(SPELL, index);
    }

    public static void tick(ServerPlayer player) {
        if (player.tickCount % 20 == 0 && getMana(player) < MAX_MANA) {
            setMana(player, getMana(player) + REGEN_AMOUNT);
        }
        if (player.tickCount % 5 == 0 && isHoldingWand(player)) {
            showStatus(player);
        }
    }

    private static boolean isHoldingWand(Player player) {
        return player.getMainHandItem().getItem() instanceof MagicWandItem
                || player.getOffhandItem().getItem() instanceof MagicWandItem;
    }

    public static void showStatus(ServerPlayer player) {
        Spell spell = Spell.byIndex(getSpellIndex(player));
        player.displayClientMessage(Component.literal(
                "\u2726 " + spell.displayName + " (" + spell.cost + ")   Mana: "
                        + getMana(player) + "/" + MAX_MANA), true);
    }
}
