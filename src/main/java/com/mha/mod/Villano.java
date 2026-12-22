package com.mha.mod;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.world.World;

public class Villano extends ZombieEntity {
    public Villano(EntityType<? extends ZombieEntity> type, World world) { super(type, world); }

    @Override
    protected boolean burnsInDaylight() { return false; }
}
