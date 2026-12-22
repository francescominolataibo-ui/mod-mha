package com.mha.mod;

/** Dones de One For All, ordenados por nivel de desbloqueo. */
public enum Don {
    SMASH("Delaware Smash (All Might / Deku)", 3, 40),
    COWLING("Full Cowling (Deku)", 6, 300),
    PELIGRO("Sentido del Peligro (4º, Hikage)", 10, 200),
    LATIGO("Látigo Negro (5º, Daigoro)", 15, 80),
    HUMO("Cortina de Humo (6º, En)", 20, 300),
    FLOTAR("Float (7ª, Nana)", 25, 160),
    FAJIN("Fa Jin (3º, Bruce)", 30, 300),
    GEARSHIFT("Gearshift (2º, Kudo)", 40, 500),
    TRANSFERIR("Pasar One For All", 70, 20);

    public final String nombre;
    public final int bajas;
    public final int recarga;

    Don(String nombre, int bajas, int recarga) {
        this.nombre = nombre;
        this.bajas = bajas;
        this.recarga = recarga;
    }
}
