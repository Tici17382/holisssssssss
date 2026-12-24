package cl.bernimod;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** Construye los cuatro lugares de batalla. */
public final class Mansion {
    private static ServerLevel mundo;
    private static BlockPos o;

    private static void poner(int x, int y, int z, BlockState estado) {
        mundo.setBlock(o.offset(x, y, z), estado, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    private static void caja(int x1, int y1, int z1, int x2, int y2, int z2, Block bloque) {
        BlockState estado = bloque.defaultBlockState();
        for (int x = x1; x <= x2; x++)
            for (int y = y1; y <= y2; y++)
                for (int z = z1; z <= z2; z++)
                    poner(x, y, z, estado);
    }

    private static void terreno(int r, int alto, Block suelo) {
        caja(-r, -4, -r, r, -1, r + 6, Blocks.DIRT);
        caja(-r, 0, -r, r, 0, r + 6, suelo);
        caja(-r, 1, -r, r, alto, r + 6, Blocks.AIR);
    }

    public static void construir(ServerLevel nivel, BlockPos centro, int etapa) {
        mundo = nivel;
        o = centro;
        switch (etapa) {
            case 0 -> cuadradoNegro();
            case 1 -> casaFamiliar();
            case 2 -> pista();
            default -> torreEiffel();
        }
    }

    private static void cuadradoNegro() {
        terreno(20, 14, Blocks.GRASS_BLOCK);
        caja(-17, 0, -17, 17, 0, 17, Blocks.BLACK_CONCRETE);
        caja(-17, 1, -17, 17, 8, 17, Blocks.BLACK_CONCRETE);
        caja(-16, 1, -16, 16, 8, 16, Blocks.AIR);
        // Puerta doble
        caja(0, 1, 17, 1, 2, 17, Blocks.AIR);
        for (int x = 0; x <= 1; x++) {
            BlockState puerta = Blocks.DARK_OAK_DOOR.defaultBlockState();
            poner(x, 1, 17, puerta);
            poner(x, 2, 17, puerta.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        }
        for (int x = -12; x <= 12; x += 12)
            for (int z = -12; z <= 12; z += 12)
                poner(x, 0, z, Blocks.SEA_LANTERN.defaultBlockState());
    }

    private static void casaFamiliar() {
        terreno(22, 20, Blocks.GRASS_BLOCK);
        caja(-13, 0, -11, 13, 0, 11, Blocks.OAK_PLANKS);
        caja(-13, 1, -11, 13, 7, 11, Blocks.BRICKS);
        caja(-12, 1, -10, 12, 7, 10, Blocks.AIR);
        for (int x = -13; x <= 13; x += 26)
            for (int z = -11; z <= 11; z += 22)
                caja(x, 1, z, x, 7, z, Blocks.OAK_LOG);
        for (int x = -10; x <= 8; x += 6) {
            caja(x, 2, -11, x + 2, 4, -11, Blocks.GLASS);
            if (x != -4 && x != 2) caja(x, 2, 11, x + 2, 4, 11, Blocks.GLASS);
        }
        caja(-13, 2, -4, -13, 4, 4, Blocks.GLASS);
        caja(13, 2, -4, 13, 4, 4, Blocks.GLASS);
        caja(-1, 1, 11, 1, 4, 11, Blocks.AIR);
        // Techo a dos aguas
        for (int i = 0; i <= 12; i++) {
            int z = 12 - i;
            caja(-14, 8 + i / 2, -z, 14, 8 + i / 2, -z, Blocks.RED_TERRACOTTA);
            caja(-14, 8 + i / 2, z, 14, 8 + i / 2, z, Blocks.RED_TERRACOTTA);
        }
        for (int i = 0; i <= 6; i++) {
            caja(-13, 8 + i, -(11 - 2 * i), -13, 8 + i, 11 - 2 * i, Blocks.BRICKS);
            caja(13, 8 + i, -(11 - 2 * i), 13, 8 + i, 11 - 2 * i, Blocks.BRICKS);
        }
        caja(8, 8, -7, 9, 16, -6, Blocks.STONE_BRICKS);   // chimenea
        // Muebles
        caja(-4, 0, -4, 4, 0, 4, Blocks.RED_WOOL);
        caja(-11, 1, -10, -6, 1, -10, Blocks.WHITE_WOOL);  // sillón
        caja(6, 1, -10, 11, 3, -10, Blocks.BOOKSHELF);
        caja(12, 1, 8, 12, 1, 9, Blocks.CRAFTING_TABLE);
        poner(-12, 1, 10, Blocks.SEA_LANTERN.defaultBlockState());
        poner(12, 1, 10, Blocks.SEA_LANTERN.defaultBlockState());
        poner(0, 7, 0, Blocks.SEA_LANTERN.defaultBlockState());
        // Camino y jardín con flores
        caja(-1, 0, 12, 1, 0, 28, Blocks.SMOOTH_STONE);
        Block[] flores = {Blocks.POPPY, Blocks.DANDELION, Blocks.CORNFLOWER};
        for (int x = -12; x <= 12; x++)
            if (Math.abs(x) > 2)
                for (int z = 14; z <= 18; z += 2)
                    poner(x, 1, z, flores[Math.floorMod(x + z, 3)].defaultBlockState());
    }

    private static void pista() {
        terreno(24, 20, Blocks.SMOOTH_STONE);
        for (int x = -20; x <= 20; x++) {
            for (int z = -20; z <= 20; z++) {
                int r = (int) Math.sqrt(x * x + z * z);
                if (r > 20) continue;
                Block b = r >= 19 ? Blocks.RED_CONCRETE : r == 10 || r == 2 ? Blocks.WHITE_CONCRETE : Blocks.STONE_BRICKS;
                poner(x, 0, z, b.defaultBlockState());
            }
        }
    }

    private static void torreEiffel() {
        terreno(26, 75, Blocks.SMOOTH_STONE);
        Block hierro = Blocks.BROWN_TERRACOTTA;
        // Cuatro patas curvas que se juntan arriba
        for (int y = 1; y <= 60; y++) {
            double f = 1 - y / 60.0;
            int w = 1 + (int) Math.round(17 * f * f);
            int g = y < 30 ? 1 : 0;
            for (int sx = -1; sx <= 1; sx += 2)
                for (int sz = -1; sz <= 1; sz += 2)
                    caja(Math.min(sx * w, sx * (w - g)), y, Math.min(sz * w, sz * (w - g)),
                            Math.max(sx * w, sx * (w - g)), y, Math.max(sz * w, sz * (w - g)), hierro);
            // Anillos horizontales
            if (y % 8 == 0 || y == 14 || y == 28) {
                caja(-w, y, -w, w, y, -w, hierro);
                caja(-w, y, w, w, y, w, hierro);
                caja(-w, y, -w, -w, y, w, hierro);
                caja(w, y, -w, w, y, w, hierro);
            }
        }
        // Arcos de la base
        for (int x = -10; x <= 10; x++) {
            int y = 12 - (x * x) / 14;
            poner(x, y, -12, hierro.defaultBlockState());
            poner(x, y, 12, hierro.defaultBlockState());
            poner(-12, y, x, hierro.defaultBlockState());
            poner(12, y, x, hierro.defaultBlockState());
        }
        caja(0, 61, 0, 0, 72, 0, Blocks.IRON_BLOCK);
        poner(0, 73, 0, Blocks.SEA_LANTERN.defaultBlockState());
        for (int x = -20; x <= 20; x += 40)
            for (int z = -20; z <= 20; z += 40)
                poner(x, 1, z, Blocks.SEA_LANTERN.defaultBlockState());
    }
}
