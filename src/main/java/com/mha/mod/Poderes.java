package com.mha.mod;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;
import java.util.function.Consumer;
import net.minecraft.util.math.Vec3d;

public class Poderes {
    public static float fuerza = 1f;

    public static void usar(ServerPlayerEntity p, Don don) {
        Vec3d mira = p.getRotationVector();
        ServerWorld w = p.getServerWorld();
        switch (don.tipo()) {
            case GOLPE -> linea(p, 5, v -> { pegar(p, v, 10f); v.takeKnockback(1.5, -mira.x, -mira.z); });
            case PATADA -> {
                p.setVelocity(mira.x * 1.3, 0.35, mira.z * 1.3);
                p.velocityModified = true;
                cerca(p, 4, v -> { pegar(p, v, 9f); v.takeKnockback(2.0, -mira.x, -mira.z); });
                part(p, ParticleTypes.SWEEP_ATTACK, 8, 1.0);
            }
            case EXPLOSION -> {
                Vec3d f = p.getEyePos().add(mira.multiply(5));
                w.createExplosion(p, f.x, f.y, f.z, 3f * fuerza, World.ExplosionSourceType.NONE);
            }
            case FUEGO -> {
                linea(p, 10, v -> { v.setOnFireFor(6); pegar(p, v, 6f); });
                rastro(p, ParticleTypes.FLAME, 10);
            }
            case HIELO -> {
                linea(p, 10, v -> { pegar(p, v, 4f); v.setFrozenTicks(300); dar(v, StatusEffects.SLOWNESS, 100, 5); });
                rastro(p, ParticleTypes.SNOWFLAKE, 10);
            }
            case RAYO -> {
                linea(p, 18, v -> pegar(p, v, 8f));
                rastro(p, ParticleTypes.END_ROD, 18);
            }
            case TIRON -> {
                cerca(p, 12, v -> {
                    v.setVelocity(p.getPos().subtract(v.getPos()).normalize().multiply(1.4).add(0, 0.3, 0));
                    v.velocityModified = true;
                    dar(v, StatusEffects.SLOWNESS, 60, 3);
                });
                part(p, ParticleTypes.SQUID_INK, 60, 2.0);
            }
            case EMPUJE -> {
                cerca(p, 7, v -> { pegar(p, v, 6f); v.takeKnockback(2.5, p.getX() - v.getX(), p.getZ() - v.getZ()); });
                part(p, ParticleTypes.CLOUD, 80, 2.0);
            }
            case FUERZA -> {
                dar(p, StatusEffects.STRENGTH, 200, 2);
                dar(p, StatusEffects.JUMP_BOOST, 200, 1);
                part(p, ParticleTypes.ELECTRIC_SPARK, 60, 0.5);
            }
            case VELOCIDAD -> {
                dar(p, StatusEffects.SPEED, 200, 3);
                dar(p, StatusEffects.HASTE, 200, 2);
                part(p, ParticleTypes.ELECTRIC_SPARK, 40, 0.5);
            }
            case VUELO -> {
                dar(p, StatusEffects.LEVITATION, 30, 3);
                dar(p, StatusEffects.SLOW_FALLING, 300, 0);
            }
            case SALTO -> {
                p.setVelocity(mira.x * 1.6, Math.max(0.8, mira.y * 1.6), mira.z * 1.6);
                p.velocityModified = true;
                dar(p, StatusEffects.SLOW_FALLING, 100, 0);
            }
            case ESCUDO -> {
                dar(p, StatusEffects.RESISTANCE, 200, 2);
                dar(p, StatusEffects.ABSORPTION, 200, 1);
            }
            case CURAR -> {
                p.heal(8f);
                dar(p, StatusEffects.REGENERATION, 100, 1);
                part(p, ParticleTypes.HEART, 8, 0.6);
            }
            case HUMO -> {
                part(p, ParticleTypes.CAMPFIRE_COSY_SMOKE, 200, 3.0);
                dar(p, StatusEffects.INVISIBILITY, 120, 0);
                cerca(p, 8, v -> dar(v, StatusEffects.BLINDNESS, 120, 0));
            }
            case INVISIBLE -> dar(p, StatusEffects.INVISIBILITY, 200, 0);
            case DETECTAR -> cerca(p, 24, v -> dar(v, StatusEffects.GLOWING, 160, 0));
            case FRENAR -> cerca(p, 8, v -> {
                dar(v, StatusEffects.SLOWNESS, 100, 6);
                dar(v, StatusEffects.WEAKNESS, 100, 2);
            });
            case VENENO -> linea(p, 8, v -> { pegar(p, v, 4f); dar(v, StatusEffects.WITHER, 100, 1); });
            case PORTAL -> {
                HitResult h = p.raycast(24, 0, false);
                Vec3d f = h.getPos().subtract(mira.multiply(1.0));
                part(p, ParticleTypes.PORTAL, 60, 0.5);
                p.requestTeleport(f.x, f.y, f.z);
            }
            case TRANSFERIR -> transferir(p, mira);
        }
    }

    private static void linea(ServerPlayerEntity p, double largo, Consumer<LivingEntity> accion) {
        Vec3d inicio = p.getEyePos(), mira = p.getRotationVector();
        for (LivingEntity v : p.getWorld().getEntitiesByClass(LivingEntity.class,
                p.getBoundingBox().stretch(mira.multiply(largo)).expand(1), e -> e != p && e.isAlive())) {
            Vec3d hacia = v.getBoundingBox().getCenter().subtract(inicio);
            double avance = hacia.dotProduct(mira);
            if (avance > 0 && avance <= largo && hacia.subtract(mira.multiply(avance)).length() < 2 && p.canSee(v)) accion.accept(v);
        }
    }

    private static void cerca(ServerPlayerEntity p, double radio, Consumer<LivingEntity> accion) {
        for (HostileEntity m : p.getWorld().getEntitiesByClass(HostileEntity.class, p.getBoundingBox().expand(radio), e -> e.isAlive())) {
            accion.accept(m);
        }
    }

    private static void pegar(ServerPlayerEntity p, LivingEntity v, float dano) {
        v.damage(p.getDamageSources().playerAttack(p), dano * fuerza);
    }

    private static <T extends ParticleEffect> void part(ServerPlayerEntity p, T tipo, int n, double radio) {
        p.getServerWorld().spawnParticles(tipo, p.getX(), p.getY() + 1, p.getZ(), n, radio, 0.5, radio, 0.02);
    }

    private static <T extends ParticleEffect> void rastro(ServerPlayerEntity p, T tipo, int largo) {
        for (int i = 1; i <= largo; i++) {
            Vec3d f = p.getEyePos().add(p.getRotationVector().multiply(i));
            p.getServerWorld().spawnParticles(tipo, f.x, f.y, f.z, 6, 0.2, 0.2, 0.2, 0.01);
        }
    }

    private static void transferir(ServerPlayerEntity p, Vec3d mira) {
        if (!p.isSneaking()) {
            p.sendMessage(Text.literal("Mirá a un jugador y usá Shift + R. Vas a perder tu progreso."), true);
            return;
        }
        for (Entity e : p.getWorld().getOtherEntities(p, p.getBoundingBox().stretch(mira.multiply(4)).expand(0.5))) {
            if (e instanceof ServerPlayerEntity otro && otro.isAlive() && !otro.isSpectator() && p.canSee(otro)) {
                Datos d = Datos.de(p.getServer());
                int total = Math.max(d.bajas(p.getUuid()), d.bajas(otro.getUuid()));
                MhaMod.sumar(otro, total);
                d.setBajas(p.getUuid(), 0);
                part(otro, ParticleTypes.ELECTRIC_SPARK, 60, 0.5);
                otro.sendMessage(Text.literal("§a¡Recibiste One For All!"), false);
                p.sendMessage(Text.literal("Entregaste One For All."), false);
                return;
            }
        }
        p.sendMessage(Text.literal("No hay ningún jugador enfrente."), true);
    }

    private static void dar(LivingEntity e, StatusEffect efecto, int ticks, int nivel) {
        e.addStatusEffect(new StatusEffectInstance(efecto, ticks, nivel));
    }
}
