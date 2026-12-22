package com.mha.mod;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.world.World;

public class Villano extends ZombieEntity {
    public Villano(EntityType<? extends ZombieEntity> type, World world) {
        super(type, world);
        setCustomName(type.getName());
        setCustomNameVisible(true);
    }

    @Override
    protected boolean burnsInDaylight() { return false; }

    @Override
    protected boolean canConvertInWater() { return false; }

    @Override
    public boolean isBaby() { return false; }
}
