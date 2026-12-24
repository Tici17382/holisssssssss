package cl.bernimod;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;

/** Luis Dinamarca: como un invocador, pero con palabras y hojas del libro de clases. */
public class Luis extends Monster {
    private static final String[] PALABRAS = {"¡ANOTACIÓN!", "¡CITACIÓN!", "¡ATRASO!", "¡SILENCIO!",
            "¡APODERADO!", "¡INSPECTORÍA!", "¡AL LIBRO!"};
    private int espera = 60;
    private boolean turnoHojas;

    public Luis(EntityType<? extends Luis> tipo, Level nivel) {
        super(tipo, nivel);
        setPersistenceRequired();
        xpReward = 20;
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 40.0)   // 20 corazones (el invocador tiene 12)
                .add(Attributes.MOVEMENT_SPEED, 0.4)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Player.class, 6f, 0.6, 0.8));
        goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 0.6));
        goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 12f));
        targetSelector.addGoal(0, new HurtByTargetGoal(this));
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Aliada.class, true));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        LivingEntity objetivo = getTarget();
        if (objetivo == null || !objetivo.isAlive()) return;
        getLookControl().setLookAt(objetivo);
        if (--espera > 0) return;
        espera = 90;
        ServerLevel mundo = (ServerLevel) level();
        turnoHojas = !turnoHojas;
        if (turnoHojas && mundo.getEntitiesOfClass(Hoja.class, getBoundingBox().inflate(24)).size() < 4) {
            playSound(SoundEvents.EVOKER_PREPARE_SUMMON, 1.5f, 1f);
            for (int i = 0; i < 3; i++) {
                Hoja h = BerniMod.HOJA_VOLADORA.create(mundo);
                if (h == null) continue;
                BlockPos pos = blockPosition().offset(random.nextInt(5) - 2, 2, random.nextInt(5) - 2);
                h.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
                h.setOwner(this);
                h.setLimitedLife(20 * 25);
                mundo.addFreshEntity(h);
            }
        } else {
            playSound(SoundEvents.EVOKER_PREPARE_ATTACK, 1.5f, 1f);
            String palabra = PALABRAS[random.nextInt(PALABRAS.length)];
            Vec3 dir = objetivo.position().subtract(position()).multiply(1, 0, 1).normalize();
            double altura = Math.min(getY(), objetivo.getY()) + 0.3;
            for (int i = 1; i <= 10; i++) {
                Vec3 punto = new Vec3(getX() + dir.x * i * 1.3, altura, getZ() + dir.z * i * 1.3);
                Palabra.crear(mundo, this, punto, "§c§l" + palabra, Vec3.ZERO, i * 2, 6f, Palabra.Efecto.GOLPE);
            }
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.EVOKER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource fuente) {
        return SoundEvents.EVOKER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.EVOKER_DEATH;
    }
}
