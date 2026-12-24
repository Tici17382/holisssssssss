package cl.bernimod;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Tercer jefe: muy alta, rubia, con delantal azul y pura fuerza bruta. */
public class Alejandra extends Jefe {
    private static final String[] FRASES = {"¡A correr se ha dicho!", "¡Nadie me gana en fuerza!",
            "¡Arriba esos brazos!", "¡Al piso, veinte flexiones!", "¡Eso fue apenas el calentamiento!"};
    private int t;
    private int onda = -1;
    private Vec3 centroOnda = Vec3.ZERO;

    public Alejandra(EntityType<? extends Alejandra> tipo, Level nivel) {
        super(tipo, nivel, "§6§lAlejandra", BossEvent.BossBarColor.YELLOW);
        setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.NETHERITE_SWORD));
        setDropChance(EquipmentSlot.MAINHAND, 0f);
    }

    @Override public int etapa() { return 2; }
    @Override protected String nombre() { return "Alejandra"; }
    @Override protected String[] frases() { return FRASES; }
    @Override protected String ultimasPalabras() { return "Buena pelea... me ganaron."; }
    @Override protected double radio() { return 18; }

    @Override
    protected void pelear() {
        LivingEntity objetivo = getTarget();
        t++;
        // Golpea el suelo con los brazos
        if (t % 140 == 0) {
            swing(InteractionHand.MAIN_HAND);
            avisar("§c¡GOLPE AL SUELO! Salta");
            onda = 0;
            centroOnda = position();
            playSound(SoundEvents.GENERIC_EXPLODE.value(), 2f, 0.6f);
        }
        if (onda >= 0) {
            anillo(ParticleTypes.CAMPFIRE_COSY_SMOKE, centroOnda, 1 + onda * 0.7, 11f);
            if (++onda > 16) onda = -1;
        }
        // Agarra y lanza 10 bloques
        if (t % 110 == 0) {
            List<ServerPlayer> alcance = cercanos(5);
            if (!alcance.isEmpty()) {
                ServerPlayer p = alcance.get(random.nextInt(alcance.size()));
                swing(InteractionHand.MAIN_HAND);
                Vec3 dir = p.position().subtract(position()).multiply(1, 0, 1).normalize();
                p.hurt(damageSources().mobAttack(this), 6f);
                empujar(p, dir.x * 1.25, 0.65, dir.z * 1.25);
                p.displayClientMessage(net.minecraft.network.chat.Component.literal("§c¡Te lanzó por los aires!"), true);
                playSound(SoundEvents.IRON_GOLEM_ATTACK, 2f, 0.8f);
            } else {
                // Si estás lejos, salta sobre ti
                Vec3 dir = objetivo.position().subtract(position()).multiply(1, 0, 1).normalize();
                setDeltaMovement(dir.x * 1.2, 0.7, dir.z * 1.2);
                hasImpulse = true;
            }
        }
        // Barrido de espada
        if (t % 65 == 0) {
            swing(InteractionHand.MAIN_HAND);
            for (ServerPlayer p : cercanos(4.5)) {
                particula(ParticleTypes.SWEEP_ATTACK, p.position().add(0, 1, 0));
                p.hurt(damageSources().mobAttack(this), 9f);
            }
            playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 2f, 0.7f);
        }
    }
}
