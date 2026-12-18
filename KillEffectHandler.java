package com.salo.visuals;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class KillEffectHandler {
    private record Pref(boolean enabled, int effect) {}

    private static final Map<UUID, Pref> prefs = new HashMap<>();
    private static final List<AngelAnim> angels = new ArrayList<>();
    private static final List<SteveAnim> steves = new ArrayList<>();

    public static void init() {
        ServerLivingEntityEvents.AFTER_DEATH.register(KillEffectHandler::onDeath);
        ServerTickEvents.END_SERVER_TICK.register(server -> tick());
    }

    public static void setPref(UUID uuid, boolean enabled, int effect) {
        prefs.put(uuid, new Pref(enabled, effect));
    }

    private static void onDeath(LivingEntity entity, DamageSource source) {
        if (!(entity.getWorld() instanceof ServerWorld world)) return;
        if (!(source.getAttacker() instanceof ServerPlayerEntity killer)) return;
        Pref pref = prefs.get(killer.getUuid());
        if (pref == null || !pref.enabled()) return;
        Vec3d pos = entity.getPos();
        if (pref.effect() == 0) angels.add(new AngelAnim(world, pos.x, pos.y, pos.z));
        else steves.add(new SteveAnim(world, pos.x, pos.y, pos.z));
    }

    private static void tick() {
        angels.forEach(AngelAnim::tick);
        steves.forEach(SteveAnim::tick);
        angels.removeIf(a -> a.done);
        steves.removeIf(s -> s.done);
    }

    // Эффект "Синий ангел": столб света, крылья из частиц, подъём вверх и растворение
    private static class AngelAnim {
        final ServerWorld world;
        final double x, y, z;
        int t = 0;
        boolean done = false;

        AngelAnim(ServerWorld world, double x, double y, double z) {
            this.world = world;
            this.x = x; this.y = y; this.z = z;
            world.playSound(null, x, y, z, SoundEvents.BLOCK_NOTE_BLOCK_CHIME.value(), SoundCategory.PLAYERS, 1.0F, 1.6F);
        }

        void tick() {
            t++;
            double h = t * 0.13;
            if (t <= 60) {
                world.spawnParticles(ParticleTypes.CLOUD, x, y + h, z, 3, 0.35, 0.15, 0.35, 0.01);
                world.spawnParticles(ParticleTypes.GLOW, x, y + h, z, 1, 0.2, 0.3, 0.2, 0);
            }
            if (t >= 10 && t <= 70) {
                double wingY = y + Math.min(h, 7.5) + 1.2;
                double flap = Math.sin(t * 0.5) * 0.35;
                for (int i = 0; i < 4; i++) {
                    double s = 0.8 + i * 0.3;
                    world.spawnParticles(ParticleTypes.END_ROD, x - s, wingY + flap * i * 0.3, z + flap, 1, 0.05, 0.05, 0.05, 0);
                    world.spawnParticles(ParticleTypes.END_ROD, x + s, wingY + flap * i * 0.3, z + flap, 1, 0.05, 0.05, 0.05, 0);
                }
            }
            if (t == 75) world.playSound(null, x, y, z, SoundEvents.BLOCK_NOTE_BLOCK_HARP.value(), SoundCategory.PLAYERS, 1.0F, 1.8F);
            if (t > 85) done = true;
        }
    }

    // Эффект "Salo": танцующий Стив (стойка брони) 7 секунд, потом растворяется
    private static class SteveAnim {
        final ServerWorld world;
        final double x, y, z;
        final ArmorStandEntity stand;
        int t = 0;
        boolean done = false;

        SteveAnim(ServerWorld world, double x, double y, double z) {
            this.world = world;
            this.x = x; this.y = y; this.z = z;
            stand = new ArmorStandEntity(EntityType.ARMOR_STAND, world);
            stand.setPosition(x, y, z);
            stand.setNoGravity(true);
            stand.setShowArms(true);
            stand.setBasePlate(false);
            stand.setInvulnerable(true);
            stand.setCustomName(Text.literal("Salo!"));
            stand.setCustomNameVisible(true);
            world.spawnEntity(stand);
        }

        void tick() {
            t++;
            if (stand.isRemoved()) { done = true; return; }
            stand.setYaw(stand.getYaw() + 18);
            double hop = Math.abs(Math.sin(t * 0.25)) * 0.25;
            stand.setPosition(x, y + hop, z);
            if (t % 12 == 0) {
                world.playSound(null, x, y, z, SoundEvents.BLOCK_NOTE_BLOCK_HARP.value(), SoundCategory.RECORDS, 0.9F, 0.7F + (t % 24) / 24.0F);
            }
            if (t >= 140) {
                world.spawnParticles(ParticleTypes.CLOUD, x, y + 1, z, 30, 0.5, 0.8, 0.5, 0.05);
                world.spawnParticles(ParticleTypes.POOF, x, y + 1, z, 15, 0.4, 0.6, 0.4, 0.05);
                stand.discard();
                done = true;
            }
        }
    }
}
