package com.example.magicmod;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public enum Spell {
    FIREBALL("Feuerball", 15, Spell::castFireball),
    HEAL("Heilung", 20, Spell::castHeal),
    BLINK("Blinzeln", 25, Spell::castBlink),
    LIGHTNING("Blitz", 40, Spell::castLightning);

    @FunctionalInterface
    public interface Effect {
        void cast(ServerLevel level, ServerPlayer player);
    }

    public final String displayName;
    public final int cost;
    private final Effect effect;

    Spell(String displayName, int cost, Effect effect) {
        this.displayName = displayName;
        this.cost = cost;
        this.effect = effect;
    }

    public void cast(ServerLevel level, ServerPlayer player) {
        effect.cast(level, player);
    }

    public static Spell byIndex(int index) {
        Spell[] all = values();
        return all[Math.floorMod(index, all.length)];
    }

    // ---------- Zauber ----------

    private static void castFireball(ServerLevel level, ServerPlayer player) {
        Vec3 look = player.getLookAngle();
        LargeFireball fireball = new LargeFireball(level, player, look, 1);
        fireball.setPos(player.getX() + look.x * 1.5, player.getEyeY() + look.y * 1.5, player.getZ() + look.z * 1.5);
        level.addFreshEntity(fireball);
    }

    private static void castHeal(ServerLevel level, ServerPlayer player) {
        player.heal(6.0F);
        level.sendParticles(ParticleTypes.HEART, player.getX(), player.getY() + 1.0, player.getZ(),
                6, 0.4, 0.5, 0.4, 0.1);
    }

    private static void castBlink(ServerLevel level, ServerPlayer player) {
        double range = 12.0;
        Vec3 start = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 end = start.add(look.scale(range));

        BlockHitResult hit = level.clip(new ClipContext(start, end,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));

        Vec3 target = hit.getType() == HitResult.Type.MISS
                ? end
                : hit.getLocation().subtract(look.scale(0.5)); // kurz vor der Wand stoppen

        level.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 1, player.getZ(),
                30, 0.3, 0.6, 0.3, 0.5);
        player.teleportTo(target.x, target.y - player.getEyeHeight(), target.z);
        level.sendParticles(ParticleTypes.PORTAL, target.x, target.y, target.z,
                30, 0.3, 0.6, 0.3, 0.5);
    }

    private static void castLightning(ServerLevel level, ServerPlayer player) {
        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(player.getLookAngle().scale(30.0));

        BlockHitResult hit = level.clip(new ClipContext(start, end,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));

        if (hit.getType() == HitResult.Type.MISS) return;

        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.moveTo(hit.getLocation());
            bolt.setCause(player);
            level.addFreshEntity(bolt);
        }
    }
}
