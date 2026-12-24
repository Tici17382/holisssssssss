package cl.bernimod;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** Segundo jefe: "Claudia y Fernanda", siempre juntas y con una sola barra de vida. */
public class Duo extends Jefe {
    private static final EntityDataAccessor<Boolean> GIRANDO =
            SynchedEntityData.defineId(Duo.class, EntityDataSerializers.BOOLEAN);
    private static final String[] FRASES = {"¡Hola po! ¿Trajiste el cuaderno?", "¡Al tiro la anotación!",
            "¡Somos un equipo!", "¡Ya pues, a sus puestos!", "¡Sin chicle en clases!", "¡Sonríe para la foto!"};
    private int t;
    private int trompo;
    private int bandera = -1;
    private Vec3 origen = Vec3.ZERO;
    private Vec3 direccion = Vec3.ZERO;

    public Duo(EntityType<? extends Duo> tipo, Level nivel) {
        super(tipo, nivel, "§b§lClaudia y Fernanda", BossEvent.BossBarColor.BLUE);
    }

    @Override public int etapa() { return 1; }
    @Override protected String nombre() { return "Claudia y Fernanda"; }
    @Override protected String[] frases() { return FRASES; }
    @Override protected String ultimasPalabras() { return "Ya po... nos ganaron."; }
    @Override protected double radio() { return 11; }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(GIRANDO, false);
    }

    public boolean girando() {
        return entityData.get(GIRANDO);
    }

    @Override
    protected void calmarse() {
        trompo = 0;
        entityData.set(GIRANDO, false);
    }

    @Override
    protected void pelear() {
        LivingEntity objetivo = getTarget();
        t++;
        // 1) Corazones que funcionan como los ataques del wither
        if (t % 70 == 0 || (getHealth() < getMaxHealth() / 2 && t % 70 == 35)) {
            Vec3 desde = position().add(0, 1.8, 0);
            Vec3 dir = objetivo.position().add(0, 1, 0).subtract(desde).normalize();
            Palabra.crear(mundo(), this, desde.add(dir), "§c§l♥", dir.scale(0.7), 0, 8f, Palabra.Efecto.CORAZON);
            playSound(SoundEvents.WITHER_SHOOT, 1f, 1.4f);
        }
        // 2) Se toman de la mano y giran como un trompo
        if (t % 260 == 0) {
            trompo = 80;
            entityData.set(GIRANDO, true);
            avisar("§e¡TROMPO! ¡Aléjate!");
        }
        if (trompo > 0) {
            trompo--;
            getNavigation().moveTo(objetivo, 1.35);
            particula(ParticleTypes.SWEEP_ATTACK, position().add(random.nextGaussian(), 1, random.nextGaussian()));
            if (trompo % 10 == 0) {
                for (ServerPlayer p : cercanos(2.6)) {
                    p.hurt(damageSources().mobAttack(this), 7f);
                    empujar(p, (p.getX() - getX()) * 0.5, 0.45, (p.getZ() - getZ()) * 0.5);
                }
            }
            if (trompo == 0) entityData.set(GIRANDO, false);
        }
        // 3) Bandera en llamas
        if (t % 190 == 0) {
            bandera = 0;
            origen = position();
            direccion = objetivo.position().subtract(origen).multiply(1, 0, 1).normalize();
            avisar("§6¡BANDERA EN LLAMAS!");
            playSound(SoundEvents.BLAZE_SHOOT, 2f, 0.7f);
        }
        if (bandera >= 0) {
            Vec3 lado = new Vec3(-direccion.z, 0, direccion.x);
            Vec3 base = origen.add(direccion.scale(1 + bandera * 0.45));
            var tela = new DustParticleOptions(new Vector3f(0.1f, 0.3f, 0.9f), 1.6f);
            for (int i = -6; i <= 6; i++) {
                Vec3 punto = base.add(lado.scale(i * 0.3));
                particula(ParticleTypes.FLAME, punto.add(0, 0.4, 0));
                particula(tela, punto.add(0, 1.0 + Math.sin(bandera * 0.5 + i * 0.6) * 0.25, 0));
                particula(ParticleTypes.FLAME, punto.add(0, 1.6, 0));
            }
            for (ServerPlayer p : cercanos(30)) {
                double adelante = p.position().subtract(base).dot(direccion);
                double costado = p.position().subtract(base).dot(lado);
                if (Math.abs(adelante) < 0.6 && Math.abs(costado) < 2.0) {
                    p.hurt(damageSources().mobAttack(this), 5f);
                    p.igniteForSeconds(5);
                }
            }
            if (++bandera > 45) bandera = -1;
        }
    }
}
