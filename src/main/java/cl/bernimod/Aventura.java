package cl.bernimod;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.List;

public final class Aventura {
    private static ServerBossEvent barra;
    private static int campanadas;
    private static int reloj;
    private static int fuegos;
    private static BlockPos lugarFuegos;

    public static void limpiar() {
        if (barra != null) barra.removeAllPlayers();
        barra = null;
        campanadas = 0;
        fuegos = 0;
        Escolta.limpiar();
    }

    public static void tick(MinecraftServer server) {
        List<ServerPlayer> jugadores = server.getPlayerList().getPlayers();
        if (jugadores.isEmpty()) return;
        ServerLevel mundo = server.overworld();
        Datos d = Datos.de(mundo);
        reloj++;

        if (!d.elegida) {
            d.angulo = mundo.random.nextDouble() * Math.PI * 2;
            d.elegida = true;
        }
        if (d.perdido) return;
        Escolta.tick(server, d, jugadores);

        d.tiempo++;
        d.setDirty();

        if (d.tiempo % Config.CADA_HUEVO == 0) {
            for (ServerPlayer p : jugadores) {
                ItemStack huevo = new ItemStack(BerniMod.HUEVO);
                if (!p.getInventory().add(huevo)) p.drop(huevo, false);
            }
        }
        if (d.tiempo % 20 == 0) aplicarCorazones(jugadores, d);
        if (d.tiempo % Config.CADA_YUKI == 0) visitaYuki(server);

        campana(jugadores);
        fuegosArtificiales(mundo);

        if (d.tiempo < Config.PREPARACION) {
            int quedan = Config.PREPARACION - d.tiempo;
            if (barra == null) {
                barra = new ServerBossEvent(Component.empty(), BossEvent.BossBarColor.YELLOW,
                        BossEvent.BossBarOverlay.NOTCHED_10);
            }
            barra.setName(Component.literal("§e§l¡PREPÁRATE! §f" + reloj(quedan)));
            barra.setProgress(quedan / (float) Config.PREPARACION);
            jugadores.forEach(barra::addPlayer);
            return;
        }
        if (barra != null) {
            barra.removeAllPlayers();
            barra = null;
        }
        if (d.tiempo == Config.PREPARACION) titulo(jugadores, "§c§l¡SE ACABÓ EL TIEMPO!");

        boolean peleando = hayCombate(mundo);
        if (!peleando && mundo.getDifficulty() != Difficulty.PEACEFUL) {
            if (--d.tiempoBerni <= 0) {
                d.tiempoBerni = Config.CADA_BERNI;
                ServerPlayer p = elegir(mundo, jugadores);
                if (p != null) aparecerBerni(p);
            }
            if (--d.tiempoLuis <= 0) {
                d.tiempoLuis = Config.CADA_LUIS;
                ServerPlayer p = elegir(mundo, jugadores);
                if (p != null) aparecerLuis(p);
            }
        }
        if (!peleando) for (ServerPlayer p : jugadores) indicador(p, d);
        jefes(mundo, d, jugadores);
    }

    private static ServerPlayer elegir(ServerLevel mundo, List<ServerPlayer> jugadores) {
        List<ServerPlayer> validos = new ArrayList<>();
        for (ServerPlayer p : jugadores) {
            if (p.level().dimension() == Level.OVERWORLD && !p.isSpectator() && !p.isCreative()) validos.add(p);
        }
        return validos.isEmpty() ? null : validos.get(mundo.random.nextInt(validos.size()));
    }

    /** Lugar donde está el jefe de cada etapa: cuatro direcciones distintas. */
    public static BlockPos sitio(ServerLevel mundo, Datos d, int etapa) {
        BlockPos inicio = mundo.getSharedSpawnPos();
        double a = d.angulo + etapa * Math.PI / 2;
        int x = inicio.getX() + (int) (Math.cos(a) * Config.DISTANCIAS[etapa]);
        int z = inicio.getZ() + (int) (Math.sin(a) * Config.DISTANCIAS[etapa]);
        return new BlockPos(x, d.my, z);
    }

    private static void indicador(ServerPlayer p, Datos d) {
        if (p.level().dimension() != Level.OVERWORLD) return;
        String texto = "§cBERNI " + reloj(d.tiempoBerni) + " §7| §fLuis " + reloj(d.tiempoLuis);
        if (d.etapa < 4) {
            BlockPos s = sitio(p.serverLevel(), d, d.etapa);
            double dx = s.getX() - p.getX();
            double dz = s.getZ() - p.getZ();
            int distancia = (int) Math.sqrt(dx * dx + dz * dz);
            float objetivo = (float) (Mth.atan2(dz, dx) * 180 / Math.PI) - 90f;
            float giro = Mth.wrapDegrees(objetivo - p.getYRot());
            String[] flechas = {"↑", "↗", "→", "↘", "↓", "↙", "←", "↖"};
            String flecha = flechas[Math.floorMod(Math.round(giro / 45f), 8)];
            texto += " §7| §6" + Config.JEFES[d.etapa] + ": " + distancia + " m " + flecha;
        }
        p.displayClientMessage(Component.literal(texto), true);
    }

    private static boolean hayCombate(ServerLevel mundo) {
        for (Jefe j : mundo.getEntities(EntityTypeTest.forClass(Jefe.class), e -> e.isAlive())) {
            if (j.enCombate()) return true;
        }
        return false;
    }

    private static BlockPos lugarCerca(ServerPlayer p, int radio) {
        ServerLevel mundo = p.serverLevel();
        for (int i = 0; i < 20; i++) {
            double a = mundo.random.nextDouble() * Math.PI * 2;
            int x = Mth.floor(p.getX() + Math.cos(a) * radio);
            int z = Mth.floor(p.getZ() + Math.sin(a) * radio);
            for (int y = p.getBlockY() + 6; y >= p.getBlockY() - 8; y--) {
                BlockPos pos = new BlockPos(x, y, z);
                if (mundo.getBlockState(pos.below()).isSolid()
                        && mundo.getBlockState(pos).isAir()
                        && mundo.getBlockState(pos.above()).isAir()) {
                    return pos;
                }
            }
        }
        return p.blockPosition();
    }

    public static void aparecerBerni(ServerPlayer p) {
        ServerLevel mundo = p.serverLevel();
        if (hayCombate(mundo)) return;
        BlockPos sitio = lugarCerca(p, 16);
        Berni b = BerniMod.BERNI.create(mundo);
        if (b == null) return;
        b.moveTo(sitio.getX() + 0.5, sitio.getY(), sitio.getZ() + 0.5, mundo.random.nextFloat() * 360, 0);
        b.finalizeSpawn(mundo, mundo.getCurrentDifficultyAt(sitio), MobSpawnType.COMMAND, null);
        b.setPersistenceRequired();

        Datos d = Datos.de(mundo);
        d.bernis.add(b.getUUID());
        // Si aparece un cuarto, desaparece el segundo más antiguo
        while (d.bernis.size() > Config.MAX_BERNIS) d.bernis.remove(1);
        d.setDirty();

        mundo.addFreshEntity(b);
        b.increaseAngerAt(p, 40, false);
        campanadas = 3;
        reloj = 0;
    }

    public static void aparecerLuis(ServerPlayer p) {
        ServerLevel mundo = p.serverLevel();
        if (hayCombate(mundo)) return;
        if (mundo.getEntities(BerniMod.LUIS, e -> e.isAlive()).size() >= Config.MAX_LUIS) return;
        BlockPos sitio = lugarCerca(p, 12);
        Luis luis = BerniMod.LUIS.create(mundo);
        if (luis == null) return;
        luis.moveTo(sitio.getX() + 0.5, sitio.getY(), sitio.getZ() + 0.5, mundo.random.nextFloat() * 360, 0);
        mundo.addFreshEntity(luis);
        p.sendSystemMessage(Component.literal("§8§lLuis Dinamarca ha llegado..."));
    }

    public static void visitaYuki(MinecraftServer server) {
        List<ServerPlayer> jugadores = server.getPlayerList().getPlayers();
        if (jugadores.isEmpty()) return;
        ServerPlayer p = jugadores.get(server.overworld().random.nextInt(jugadores.size()));
        ServerLevel mundo = p.serverLevel();
        Visitante yuki = BerniMod.YUKI.create(mundo);
        if (yuki == null) return;
        double rad = p.getYRot() * Math.PI / 180;
        double x = p.getX() - Math.sin(rad) * 2.5;
        double z = p.getZ() + Math.cos(rad) * 2.5;
        yuki.moveTo(x, p.getY(), z, p.getYRot() + 180, 0);
        yuki.setYHeadRot(p.getYRot() + 180);
        yuki.setYBodyRot(p.getYRot() + 180);
        mundo.addFreshEntity(yuki);
    }

    public static void regalarCorazon(MinecraftServer server) {
        Datos d = Datos.de(server.overworld());
        d.corazones++;
        d.setDirty();
        List<ServerPlayer> jugadores = server.getPlayerList().getPlayers();
        aplicarCorazones(jugadores, d);
        for (ServerPlayer p : jugadores) p.heal(2);
    }

    private static void aplicarCorazones(List<ServerPlayer> jugadores, Datos d) {
        if (d.corazones <= 0) return;
        double extra = 2.0 * d.corazones;
        for (ServerPlayer p : jugadores) {
            AttributeInstance vida = p.getAttribute(Attributes.MAX_HEALTH);
            if (vida == null) continue;
            AttributeModifier actual = vida.getModifier(BerniMod.id("corazones_yuki"));
            if (actual == null || actual.amount() != extra) {
                vida.removeModifier(BerniMod.id("corazones_yuki"));
                vida.addPermanentModifier(new AttributeModifier(BerniMod.id("corazones_yuki"), extra,
                        AttributeModifier.Operation.ADD_VALUE));
            }
        }
    }

    private static void campana(List<ServerPlayer> jugadores) {
        if (campanadas > 0 && reloj % 20 == 0) {
            campanadas--;
            for (ServerPlayer p : jugadores) {
                p.playNotifySound(SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 2f, 1f);
            }
        }
    }

    private static void jefes(ServerLevel mundo, Datos d, List<ServerPlayer> jugadores) {
        if (d.etapa >= 4 || (d.construida && d.jefeCreado)) return;
        BlockPos s = sitio(mundo, d, d.etapa);
        for (ServerPlayer p : jugadores) {
            if (p.level() != mundo) continue;
            double dx = s.getX() - p.getX(), dz = s.getZ() - p.getZ();
            if (dx * dx + dz * dz > 96 * 96) continue;
            if (!d.construida) construir(mundo, d);
            BlockPos centro = sitio(mundo, d, d.etapa).above();
            if (!d.jefeCreado && mundo.getDifficulty() != Difficulty.PEACEFUL
                    && mundo.isPositionEntityTicking(centro)) {
                Jefe j = switch (d.etapa) {
                    case 0 -> BerniMod.INCOGNITA.create(mundo);
                    case 1 -> BerniMod.DUO.create(mundo);
                    case 2 -> BerniMod.ALEJANDRA.create(mundo);
                    default -> BerniMod.SOFIDEB.create(mundo);
                };
                if (j == null) return;
                j.moveTo(centro.getX() + 0.5, centro.getY(), centro.getZ() + 0.5, 0, 0);
                j.setCasa(centro);
                mundo.addFreshEntity(j);
                d.jefeCreado = true;
                d.setDirty();
            }
            return;
        }
    }

    private static void construir(ServerLevel mundo, Datos d) {
        BlockPos s = sitio(mundo, d, d.etapa);
        mundo.getChunk(s.getX() >> 4, s.getZ() >> 4);
        int altura = mundo.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, s.getX(), s.getZ());
        d.my = Math.max(altura, mundo.getSeaLevel() + 1) - 1;
        Mansion.construir(mundo, sitio(mundo, d, d.etapa), d.etapa);
        d.construida = true;
        d.setDirty();
    }

    public static void jefeCaido(ServerLevel mundo, Jefe jefe) {
        Datos d = Datos.de(mundo);
        if (jefe.etapa() != d.etapa) return;
        avanzar(mundo, d, jefe.blockPosition());
    }

    private static void avanzar(ServerLevel mundo, Datos d, BlockPos donde) {
        d.etapa++;
        d.construida = false;
        d.jefeCreado = false;
        d.setDirty();
        List<ServerPlayer> jugadores = mundo.getServer().getPlayerList().getPlayers();
        if (d.etapa >= 4) {
            d.derrotado = true;
            lugarFuegos = donde;
            fuegos = 20 * 20;
            titulo(jugadores, "§6§l¡HAS APROBADO MATEMÁTICA!");
            Escolta.comentar(mundo.getServer(), "Todo lo puedo en Cristo que me fortalece. (Filipenses 4:13) ¡Lo logramos! ♥");
        } else {
            titulo(jugadores, "§a§l¡Jefe derrotado! §fSigue la flecha");
            Escolta.comentar(mundo.getServer(), "Este es el día que hizo Jehová: nos gozaremos y alegraremos en él. (Salmos 118:24)");
        }
    }

    public static void saltarJefe(MinecraftServer server) {
        ServerLevel mundo = server.overworld();
        Datos d = Datos.de(mundo);
        if (d.etapa >= 4) return;
        for (Jefe j : mundo.getEntities(EntityTypeTest.forClass(Jefe.class), e -> e.etapa() == d.etapa)) j.retirar();
        avanzar(mundo, d, mundo.getSharedSpawnPos());
    }

    public static void saltarPreparacion(MinecraftServer server) {
        Datos d = Datos.de(server.overworld());
        d.tiempo = Math.max(d.tiempo, Config.PREPARACION - 1);
        d.setDirty();
    }

    public static void irAlJefe(ServerPlayer p) {
        ServerLevel mundo = p.server.overworld();
        Datos d = Datos.de(mundo);
        if (!d.elegida || d.etapa >= 4) return;
        if (!d.construida) construir(mundo, d);
        BlockPos s = sitio(mundo, d, d.etapa);
        p.teleportTo(mundo, s.getX() + 0.5, s.getY() + 1, s.getZ() + 24.5, 180, 0);
    }

    private static void fuegosArtificiales(ServerLevel mundo) {
        if (fuegos <= 0) return;
        if (fuegos-- % 8 == 0) Fuegos.lanzar(mundo, lugarFuegos);
    }

    public static void titulo(List<ServerPlayer> jugadores, String texto) {
        for (ServerPlayer p : jugadores) {
            p.connection.send(new ClientboundSetTitleTextPacket(Component.literal(texto)));
        }
    }

    private static String reloj(int ticks) {
        int s = Math.max(0, ticks) / 20;
        return String.format("%02d:%02d", s / 60, s % 60);
    }
}
