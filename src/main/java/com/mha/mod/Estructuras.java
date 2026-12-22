package com.mha.mod;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.SpawnReason;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class Estructuras {
    public static void construir(ServerWorld w, BlockPos o, String tipo) {
        switch (tipo) {
            case "ua" -> {
                // Cuatro torres unidas, con la forma de H de la U.A.
                edificio(w, o, 11, 24, 11, Blocks.LIGHT_BLUE_STAINED_GLASS, Blocks.WHITE_CONCRETE);
                edificio(w, o.add(20, 0, 0), 11, 24, 11, Blocks.LIGHT_BLUE_STAINED_GLASS, Blocks.WHITE_CONCRETE);
                edificio(w, o.add(10, 0, 2), 11, 12, 7, Blocks.LIGHT_BLUE_STAINED_GLASS, Blocks.WHITE_CONCRETE);
                llenar(w, o, 10, 1, 4, 10, 3, 6, Blocks.AIR);
                llenar(w, o, 20, 1, 4, 20, 3, 6, Blocks.AIR);
                llenar(w, o, 0, 0, 14, 30, 0, 36, Blocks.SMOOTH_STONE);
            }
            case "ciudad" -> {
                llenar(w, o, 0, 0, 0, 44, 0, 28, Blocks.GRAY_CONCRETE);
                Block[] muros = {Blocks.BRICKS, Blocks.WHITE_CONCRETE, Blocks.YELLOW_CONCRETE, Blocks.RED_CONCRETE};
                for (int i = 0; i < 4; i++) {
                    edificio(w, o.add(1 + i * 11, 0, 1), 9, 10 + i * 4, 9, Blocks.GLASS, muros[i]);
                    edificio(w, o.add(1 + i * 11, 0, 19), 9, 22 - i * 4, 9, Blocks.GLASS, muros[3 - i]);
                }
            }
            case "guarida" -> {
                edificio(w, o, 21, 7, 17, Blocks.IRON_BARS, Blocks.POLISHED_BLACKSTONE_BRICKS);
                llenar(w, o, 8, 1, 12, 14, 1, 12, Blocks.DARK_OAK_PLANKS);
                villanos(w, o.add(10, 1, 8), 6);
            }
            case "usj" -> {
                llenar(w, o, 0, 0, 0, 32, 0, 32, Blocks.STONE);
                llenar(w, o, 0, 1, 0, 32, 12, 32, Blocks.AIR);
                llenar(w, o, 19, 0, 4, 28, 0, 14, Blocks.WATER);
                for (int i = 0; i < 6; i++) llenar(w, o, 4 + i, 1, 20 + i, 9 + i, 6 - i, 20 + i, Blocks.COBBLESTONE);
                villanos(w, o.add(12, 1, 12), 8);
            }
        }
    }

    private static void edificio(ServerWorld w, BlockPos o, int x, int alto, int z, Block ventana, Block muro) {
        llenar(w, o, 0, 0, 0, x - 1, alto, z - 1, muro);
        llenar(w, o, 1, 1, 1, x - 2, alto - 1, z - 2, Blocks.AIR);
        for (int y = 2; y < alto - 1; y += 4) {
            llenar(w, o, 2, y, 0, x - 3, y + 1, 0, ventana);
            llenar(w, o, 2, y, z - 1, x - 3, y + 1, z - 1, ventana);
        }
        for (int y = 4; y < alto - 2; y += 4) llenar(w, o, 1, y, 1, x - 2, y, z - 2, Blocks.SMOOTH_STONE);
        llenar(w, o, 1, 0, 1, x - 2, 0, z - 2, Blocks.SMOOTH_STONE);
        // Escalera de mano para subir a los pisos.
        for (int y = 1; y < alto; y++) {
            w.setBlockState(o.add(1, y, 1), Blocks.SCAFFOLDING.getDefaultState(), Block.NOTIFY_LISTENERS);
        }
        w.setBlockState(o.add(x / 2, 1, z / 2), Blocks.LANTERN.getDefaultState(), Block.NOTIFY_LISTENERS);
        llenar(w, o, x / 2 - 1, 1, 0, x / 2 + 1, 3, 0, Blocks.AIR);
    }

    private static void llenar(ServerWorld w, BlockPos o, int x1, int y1, int z1, int x2, int y2, int z2, Block b) {
        for (BlockPos p : BlockPos.iterate(o.add(x1, y1, z1), o.add(x2, y2, z2))) {
            w.setBlockState(p, b.getDefaultState(), Block.NOTIFY_LISTENERS);
        }
    }

    private static void villanos(ServerWorld w, BlockPos centro, int n) {
        for (int i = 0; i < n; i++) {
            Villano v = MhaMod.VILLANOS.get(1 + w.random.nextInt(MhaMod.VILLANOS.size() - 1)).spawn(w, centro.add(i % 3 * 2, 0, i / 3 * 2), SpawnReason.COMMAND);
            if (v != null) v.setPersistent();
        }
    }
}
