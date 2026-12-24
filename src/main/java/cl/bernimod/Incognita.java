package cl.bernimod;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Primer jefe: "???" */
public class Incognita extends Jefe {
    private static final String[] FRASES = {"¿...?", "¿Cuál es la respuesta?", "¿Estudiaste?",
            "Adivina quién soy...", "X = ???", "¿Seguro de tu resultado?"};
    private static final String[] NUMEROS = {"π", "3,14", "√2", "7", "∞", "42", "-1"};
    private int t;
    private int aire = -1;
    private int onda = -1;
    private Vec3 centroOnda = Vec3.ZERO;

    public Incognita(EntityType<? extends Incognita> tipo, Level nivel) {
        super(tipo, nivel, "§e§l??? §7- Súbdito del Departamento de MAT", BossEvent.BossBarColor.PURPLE);
    }

    @Override public int etapa() { return 0; }
    @Override protected String nombre() { return "???"; }
    @Override protected String[] frases() { return FRASES; }
    @Override protected String ultimasPalabras() { return "La respuesta... era... tú."; }
    @Override protected double radio() { return 14; }

    @Override
    protected void pelear() {
        LivingEntity objetivo = getTarget();
        t++;
        // 1) Ráfagas de fuego como un blaze (el golpe cuerpo a cuerpo es el ataque 2)
        if (t % 80 < 18 && t % 6 == 0) {
            var bola = EntityType.SMALL_FIREBALL.create(level());
            if (bola != null) {
                Vec3 desde = position().add(0, 1.6, 0);
                Vec3 dir = objetivo.position().add(0, 1, 0).subtract(desde).normalize();
                bola.setOwner(this);
                bola.moveTo(desde.x + dir.x, desde.y, desde.z + dir.z, 0, 0);
                bola.setDeltaMovement(dir.scale(0.8));
                level().addFreshEntity(bola);
                playSound(SoundEvents.BLAZE_SHOOT, 2f, 1f);
            }
        }
        // 3) Números que lanzan 5 bloques hacia arriba
        if (t % 170 == 0) {
            avisar("§5¡NÚMEROS VOLADORES!");
            for (int i = -1; i <= 1; i++) {
                Vec3 desde = position().add(0, 1, 0);
                Vec3 dir = objetivo.position().add(0, 0.8, 0).subtract(desde).normalize().yRot(i * 0.3f);
                Palabra.crear(mundo(), this, desde.add(dir), "§d§l" + NUMEROS[random.nextInt(NUMEROS.length)],
                        dir.scale(0.55), 0, 4f, Palabra.Efecto.ELEVAR);
            }
        }
        // 4) Salto con onda expansiva
        if (t % 250 == 0 && onGround()) {
            avisar("§c¡Va a saltar! Salta cuando llegue la onda");
            setDeltaMovement(0, 1.1, 0);
            hasImpulse = true;
            aire = 0;
        }
        if (aire >= 0 && ++aire > 8 && onGround()) {
            aire = -1;
            onda = 0;
            centroOnda = position();
            playSound(SoundEvents.GENERIC_EXPLODE.value(), 2f, 0.8f);
        }
        if (onda >= 0) {
            anillo(ParticleTypes.FLAME, centroOnda, 1 + onda * 0.6, 10f);
            if (++onda > 18) onda = -1;
        }
    }
}
