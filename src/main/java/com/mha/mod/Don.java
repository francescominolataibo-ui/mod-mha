package com.mha.mod;

public record Don(String nombre, Tipo tipo, int bajas, int segundos) {
    public enum Tipo { GOLPE, PATADA, EXPLOSION, FUEGO, HIELO, RAYO, TIRON, EMPUJE, FUERZA, VELOCIDAD,
        VUELO, SALTO, ESCUDO, CURAR, HUMO, INVISIBLE, DETECTAR, FRENAR, VENENO, PORTAL, TRANSFERIR }
}
