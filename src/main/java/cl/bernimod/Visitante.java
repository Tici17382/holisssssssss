package cl.bernimod;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;

/** La visita de Yuki: saluda, regala un corazón y se va volando. */
public class Visitante extends PathfinderMob {
    public Visitante(EntityType<? extends Visitante> tipo, Level nivel) {
        super(tipo, nivel);
        setNoGravity(true);
    }

    public static AttributeSupplier.Builder atributos() {
        return Mob.createMobAttributes();
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel mundo)) return;
        if (tickCount == 1) {
            playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 2f, 1f);
        }
        if (tickCount == 25) {
            for (ServerPlayer p : mundo.getServer().getPlayerList().getPlayers()) {
                p.sendSystemMessage(Component.literal("§b<Yuki> §f¡Suerte NYAAAAAAAAAAAA!"));
                p.sendSystemMessage(Component.literal("§c+1 corazón permanente ♥"));
            }
            playSound(SoundEvents.PLAYER_LEVELUP, 2f, 1.4f);
            Aventura.regalarCorazon(mundo.getServer());
        }
        if (tickCount > 60) {
            setPos(getX(), getY() + 0.35, getZ());
            mundo.sendParticles(ParticleTypes.END_ROD, getX(), getY(), getZ(), 4, 0.3, 0.3, 0.3, 0.02);
        }
        if (tickCount > 140) discard();
    }

    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        return false;
    }
}
