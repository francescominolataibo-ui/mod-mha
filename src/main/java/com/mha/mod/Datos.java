package com.mha.mod;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;
import java.util.UUID;

public class Datos extends PersistentState {
    private NbtCompound jugadores = new NbtCompound();

    public static Datos de(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(nbt -> {
            Datos d = new Datos();
            d.jugadores = nbt.getCompound("jugadores");
            return d;
        }, Datos::new, "mha_datos");
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        nbt.put("jugadores", jugadores);
        return nbt;
    }

    private NbtCompound jugador(UUID id) {
        String k = id.toString();
        if (!jugadores.contains(k)) jugadores.put(k, new NbtCompound());
        return jugadores.getCompound(k);
    }

    public int bajas(UUID id) { return jugador(id).getInt("bajas"); }
    public int personaje(UUID id) { return Math.floorMod(jugador(id).getInt("personaje"), Personaje.TODOS.size()); }
    public boolean tieneLibro(UUID id) { return jugador(id).getBoolean("libro"); }
    public int modo(UUID id) { return jugador(id).getInt("modo"); }
    public int don(UUID id) { return jugador(id).getInt("don"); }
    public void setModo(UUID id, int n) { jugador(id).putInt("modo", n); jugador(id).putInt("don", 0); markDirty(); }
    public void setDon(UUID id, int n) { jugador(id).putInt("don", n); markDirty(); }
    public void setBajas(UUID id, int n) { jugador(id).putInt("bajas", n); markDirty(); }
    public void setPersonaje(UUID id, int n) { jugador(id).putInt("personaje", n); markDirty(); }
    public void marcarLibro(UUID id) { jugador(id).putBoolean("libro", true); markDirty(); }
}
