package cl.bernimod;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Un texto flotante que hace daño: palabras de Luis, números de ??? y corazones. */
public class Palabra extends Entity {
    public enum Efecto { GOLPE, ELEVAR, CORAZON }

    private LivingEntity autor;
    private Vec3 velocidad = Vec3.ZERO;
    private Efecto efecto = Efecto.GOLPE;
    private int retraso, vida = 50;
    private float dano;

    public Palabra(EntityType<? extends Palabra> tipo, Level nivel) {
        super(tipo, nivel);
        noPhysics = true;
        setNoGravity(true);
    }

    public static void crear(ServerLevel mundo, LivingEntity autor, Vec3 pos, String texto, Vec3 velocidad,
                             int retraso, float dano, Efecto efecto) {
        Palabra p = BerniMod.PALABRA.create(mundo);
        if (p == null) return;
        p.autor = autor;
        p.velocidad = velocidad;
        p.retraso = retraso;
        p.dano = dano;
        p.efecto = efecto;
        p.vida = velocidad.lengthSqr() > 0 ? 50 : 14;
        p.moveTo(pos.x, pos.y, pos.z, 0, 0);
        p.setCustomName(Component.literal(texto));
        p.setCustomNameVisible(retraso == 0);
        mundo.addFreshEntity(p);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) return;
        if (autor == null || !autor.isAlive()) {
            discard();
            return;
        }
        if (retraso > 0) {
            if (--retraso == 0) setCustomNameVisible(true);
            return;
        }
        if (--vida <= 0) {
            discard();
            return;
        }
        setPos(position().add(velocidad));
        if (efecto == Efecto.CORAZON) {
            ((ServerLevel) level()).sendParticles(ParticleTypes.HEART, getX(), getY(), getZ(), 1, 0.1, 0.1, 0.1, 0);
        } else {
            ((ServerLevel) level()).sendParticles(ParticleTypes.ENCHANT, getX(), getY() + 0.5, getZ(), 3, 0.2, 0.2, 0.2, 0);
        }
        for (LivingEntity v : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.5), x -> x.isAlive())) {
            boolean jugador = v instanceof Player j && !j.isCreative() && !j.isSpectator();
            boolean aliada = v instanceof Aliada && autor instanceof Luis;
            if (!jugador && !aliada) continue;
            if (v.hurt(damageSources().mobAttack(autor), dano)) {
                if (efecto == Efecto.ELEVAR) {
                    v.setDeltaMovement(0, 0.95, 0);   // unos 5 bloques
                    v.hurtMarked = true;
                } else if (efecto == Efecto.CORAZON) {
                    v.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 1), autor);
                }
            }
            discard();
            return;
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag t) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag t) {
    }
}
