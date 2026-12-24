package cl.bernimod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Base común de los cuatro jefes: barra, música, frases y que no se escapen. */
public abstract class Jefe extends Monster {
    private static final EntityDataAccessor<Boolean> COMBATE =
            SynchedEntityData.defineId(Jefe.class, EntityDataSerializers.BOOLEAN);
    private final ServerBossEvent barra;
    private BlockPos casa;
    private int frase = 100;

    protected Jefe(EntityType<? extends Jefe> tipo, Level nivel, String titulo, BossEvent.BossBarColor color) {
        super(tipo, nivel);
        barra = new ServerBossEvent(Component.literal(titulo), color, BossEvent.BossBarOverlay.NOTCHED_20);
        xpReward = 300;
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder base(double vida, double velocidad, double dano) {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, vida)
                .add(Attributes.MOVEMENT_SPEED, velocidad)
                .add(Attributes.ATTACK_DAMAGE, dano)
                .add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9);
    }

    public abstract int etapa();
    protected abstract String nombre();
    protected abstract String[] frases();
    protected abstract String ultimasPalabras();
    protected abstract double radio();
    protected abstract void pelear();

    /** Devuelve false mientras el jefe todavía está haciendo su entrada. */
    protected boolean entrada() {
        return true;
    }

    protected void calmarse() {
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(COMBATE, false);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 16f));
        targetSelector.addGoal(1, new HurtByTargetGoal(this, Aliada.class));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public void setCasa(BlockPos pos) {
        casa = pos;
    }

    public boolean enBatalla() {
        return entityData.get(COMBATE);
    }

    public boolean enCombate() {
        return getTarget() != null && getTarget().isAlive();
    }

    public void retirar() {
        barra.removeAllPlayers();
        discard();
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        barra.setProgress(getHealth() / getMaxHealth());
        if (casa != null && blockPosition().distSqr(casa) > radio() * radio()) {
            teleportTo(casa.getX() + 0.5, casa.getY(), casa.getZ() + 0.5);
        }
        if (!enCombate()) {
            entityData.set(COMBATE, false);
            calmarse();
            return;
        }
        if (!entrada()) return;
        entityData.set(COMBATE, true);
        if (--frase <= 0) {
            decir(frases()[random.nextInt(frases().length)]);
            frase = 160 + random.nextInt(140);
        }
        pelear();
    }

    protected ServerLevel mundo() {
        return (ServerLevel) level();
    }

    protected List<ServerPlayer> cercanos(double distancia) {
        return mundo().players().stream()
                .filter(p -> p.isAlive() && !p.isSpectator() && !p.isCreative() && distanceTo(p) <= distancia)
                .toList();
    }

    protected void decir(String texto) {
        for (ServerPlayer p : mundo().players()) {
            if (distanceTo(p) <= 64) p.sendSystemMessage(Component.literal("§d<" + nombre() + "> §f" + texto));
        }
    }

    protected void avisar(String texto) {
        for (ServerPlayer p : cercanos(40)) p.displayClientMessage(Component.literal(texto), true);
    }

    protected void particula(ParticleOptions tipo, Vec3 p) {
        mundo().sendParticles(tipo, p.x, p.y, p.z, 1, 0, 0, 0, 0);
    }

    protected void empujar(ServerPlayer p, double x, double y, double z) {
        p.setDeltaMovement(x, y, z);
        p.hurtMarked = true;
    }

    /** Onda expansiva a un radio dado: se esquiva saltando. */
    protected void anillo(ParticleOptions tipo, Vec3 centro, double r, float dano) {
        for (int i = 0; i < 64; i++) {
            double a = i * Math.PI * 2 / 64;
            particula(tipo, centro.add(Math.cos(a) * r, 0.2, Math.sin(a) * r));
        }
        for (ServerPlayer p : cercanos(24)) {
            double d = Math.hypot(p.getX() - centro.x, p.getZ() - centro.z);
            if (Math.abs(d - r) < 0.7 && p.onGround()) {
                p.hurt(damageSources().mobAttack(this), dano);
                empujar(p, (p.getX() - centro.x) / Math.max(d, 1) * 0.8, 0.5, (p.getZ() - centro.z) / Math.max(d, 1) * 0.8);
            }
        }
    }

    @Override
    public void die(DamageSource fuente) {
        super.die(fuente);
        if (level() instanceof ServerLevel m) {
            decir(ultimasPalabras());
            barra.removeAllPlayers();
            m.playSound(null, blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 3f, 1f);
            Aventura.jefeCaido(m, this);
        }
    }

    @Override
    public void startSeenByPlayer(ServerPlayer p) {
        super.startSeenByPlayer(p);
        barra.addPlayer(p);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer p) {
        super.stopSeenByPlayer(p);
        barra.removePlayer(p);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        if (casa != null) t.putLong("casa", casa.asLong());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        if (t.contains("casa")) casa = BlockPos.of(t.getLong("casa"));
    }

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return false;
    }

    @Override
    public boolean causeFallDamage(float distancia, float factor, DamageSource fuente) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distancia) {
        return false;
    }
}
