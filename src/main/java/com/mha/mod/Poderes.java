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
import net.minecraft.util.math.Vec3d;

public class Poderes {
    public static void usar(ServerPlayerEntity p, Don don) {
        Vec3d mira = p.getRotationVector();
        switch (don) {
            case TRANSFERIR -> transferir(p, mira);
            case SMASH -> {
                for (Entity e : p.getWorld().getOtherEntities(p, p.getBoundingBox().stretch(mira.multiply(6)).expand(1))) {
                    if (e instanceof LivingEntity v) {
                        v.damage(p.getDamageSources().playerAttack(p), 10f);
                        v.takeKnockback(2.0, -mira.x, -mira.z);
                    }
                }
                Vec3d f = p.getEyePos().add(mira.multiply(3));
                p.getServerWorld().spawnParticles(ParticleTypes.EXPLOSION, f.x, f.y, f.z, 5, 1, 0.5, 1, 0);
            }
            case COWLING -> {
                dar(p, StatusEffects.SPEED, 200, 1);
                dar(p, StatusEffects.JUMP_BOOST, 200, 1);
                dar(p, StatusEffects.STRENGTH, 200, 0);
                chispas(p);
            }
            case PELIGRO -> {
                for (HostileEntity m : p.getWorld().getEntitiesByClass(HostileEntity.class, p.getBoundingBox().expand(24), m -> true)) {
                    dar(m, StatusEffects.GLOWING, 160, 0);
                }
            }
            case LATIGO -> {
                for (HostileEntity m : p.getWorld().getEntitiesByClass(HostileEntity.class, p.getBoundingBox().expand(12), p::canSee)) {
                    m.setVelocity(p.getPos().subtract(m.getPos()).normalize().multiply(1.4).add(0, 0.3, 0));
                    m.velocityModified = true;
                    dar(m, StatusEffects.SLOWNESS, 60, 3);
                    p.getServerWorld().spawnParticles(ParticleTypes.SQUID_INK, m.getX(), m.getBodyY(0.5), m.getZ(), 15, 0.3, 0.5, 0.3, 0);
                }
            }
            case HUMO -> {
                p.getServerWorld().spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, p.getX(), p.getY() + 1, p.getZ(), 200, 3, 1, 3, 0.01);
                dar(p, StatusEffects.INVISIBILITY, 120, 0);
                for (HostileEntity m : p.getWorld().getEntitiesByClass(HostileEntity.class, p.getBoundingBox().expand(8), m -> true)) {
                    dar(m, StatusEffects.BLINDNESS, 120, 0);
                    m.setTarget(null);
                }
            }
            case FLOTAR -> {
                dar(p, StatusEffects.LEVITATION, 40, 1);
                dar(p, StatusEffects.SLOW_FALLING, 200, 0);
            }
            case FAJIN -> {
                dar(p, StatusEffects.STRENGTH, 120, 3);
                chispas(p);
            }
            case GEARSHIFT -> {
                dar(p, StatusEffects.SPEED, 160, 4);
                dar(p, StatusEffects.HASTE, 160, 3);
                chispas(p);
            }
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
                d.setDon(p.getUuid(), 0);
                chispas(otro);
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

    private static void chispas(ServerPlayerEntity p) {
        p.getServerWorld().spawnParticles(ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getY() + 1, p.getZ(), 60, 0.5, 1, 0.5, 0.1);
    }
}
